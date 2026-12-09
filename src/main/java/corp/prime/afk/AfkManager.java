package corp.prime.afk;

import corp.prime.afk.api.AfkService;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.block.Action;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

final class AfkManager implements Listener, AfkService {
    private final PAfk plugin;
    private final Set<UUID> afk = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> afkSince = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastActivity = new ConcurrentHashMap<>();
    private final Map<UUID, Long> combatUntil = new ConcurrentHashMap<>();
    private final Deque<String> history = new ArrayDeque<>();
    private final File dataFile;

    AfkManager(PAfk plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        loadHistory();
    }

    boolean toggle(Player player) { return setAfk(player, !isAfk(player)); }

    @Override public boolean isAfk(Player player) {
        return player != null && afk.contains(player.getUniqueId());
    }

    @Override public boolean setAfk(Player player, boolean value) {
        if (player == null || !player.isOnline()) return false;
        if (value && !plugin.getConfig().getBoolean("settings.enabled", true)) return false;
        UUID id = player.getUniqueId();
        if (value) {
            if (isAfk(player) || (getCombatSecondsLeft(player) > 0L && !hasCombatBypass(player))) return false;
            afk.add(id);
            afkSince.put(id, System.currentTimeMillis());
            record(player.getName() + " вошёл в AFK");
            send(player, "enabled");
            notifyAdmins(player, true);
            return true;
        }
        if (!afk.remove(id)) return false;
        long duration = getAfkSeconds(player);
        afkSince.remove(id);
        lastActivity.put(id, System.currentTimeMillis());
        record(player.getName() + " вышел из AFK (" + formatTime(duration) + ")");
        send(player, "disabled");
        notifyAdmins(player, false);
        return true;
    }

    @Override public long getAfkSeconds(Player player) {
        if (player == null) return 0L;
        Long since = afkSince.get(player.getUniqueId());
        return since == null ? 0L : Math.max(0L, (System.currentTimeMillis() - since) / 1000L);
    }

    @Override public long getCombatSecondsLeft(Player player) {
        if (player == null) return 0L;
        Long until = combatUntil.get(player.getUniqueId());
        if (until == null) return 0L;
        long remaining = until - System.currentTimeMillis();
        if (remaining <= 0L) { combatUntil.remove(player.getUniqueId(), until); return 0L; }
        return Math.max(1L, (remaining + 999L) / 1000L);
    }

    void tick() {
        if (!plugin.getConfig().getBoolean("settings.enabled", true)) return;
        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.scheduler().run(player, () -> processPlayer(player));
        }
    }

    private void processPlayer(Player player) {
        if (!player.isOnline()) return;
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (!isAfk(player)) {
            if (plugin.getConfig().getBoolean("settings.auto-afk.enabled", true)) {
                long idle = Math.max(1L, plugin.getConfig().getLong("settings.auto-afk.idle-seconds", 300L));
                long last = lastActivity.computeIfAbsent(id, ignored -> now);
                if (now - last >= idle * 1000L) setAfk(player, true);
            }
            return;
        }
        long duration = getAfkSeconds(player);
        long max = plugin.getConfig().getLong("settings.limits.max-duration-seconds", 0L);
        if (max > 0L && duration >= max) {
            setAfk(player, false);
            sendRaw(player, "max-duration");
            return;
        }
        if (plugin.getConfig().getBoolean("settings.limits.auto-kick.enabled", false)) {
            long kickAfter = Math.max(1L, plugin.getConfig().getLong("settings.limits.auto-kick.after-seconds", 1800L));
            String bypass = plugin.getConfig().getString("settings.limits.auto-kick.bypass-permission", "pafk.bypass.autokick");
            if (duration >= kickAfter && (bypass == null || bypass.isBlank() || !player.hasPermission(bypass))) {
                record(player.getName() + " отключён за длительный AFK");
                player.kick(MiniMessageUtil.render(plugin.getConfig().getString("messages.auto-kick", "<red>AFK timeout</red>")));
            }
        }
    }

    private void markActivity(Player player, boolean shouldExit) {
        if (player == null) return;
        lastActivity.put(player.getUniqueId(), System.currentTimeMillis());
        if (shouldExit && isAfk(player)) plugin.scheduler().run(player, () -> setAfk(player, false));
    }

    private boolean autoExit(String key) {
        return plugin.getConfig().getBoolean("settings.auto-exit." + key, true);
    }

    private boolean hasCombatBypass(Player player) {
        String permission = plugin.getConfig().getString("settings.combat.bypass-permission", "pafk.bypass.combat");
        return permission != null && !permission.isBlank() && player.hasPermission(permission);
    }

    private void tagCombat(Player player) {
        if (!plugin.getConfig().getBoolean("settings.combat.enabled", true)) return;
        long seconds = Math.max(0L, plugin.getConfig().getLong("settings.combat.tag-seconds", 15L));
        if (seconds > 0L) combatUntil.put(player.getUniqueId(), System.currentTimeMillis() + seconds * 1000L);
    }

    private Player playerDamager(Entity entity) {
        if (entity instanceof Player player) return player;
        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player player) return player;
        return null;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCombatDamage(EntityDamageByEntityEvent event) {
        Player attacker = playerDamager(event.getDamager());
        if (attacker == null || !(event.getEntity() instanceof Player victim)) return;
        tagCombat(attacker);
        tagCombat(victim);
        if (autoExit("combat")) {
            if (isAfk(attacker)) plugin.scheduler().run(attacker, () -> setAfk(attacker, false));
            if (isAfk(victim)) plugin.scheduler().run(victim, () -> setAfk(victim, false));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAfkDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && isAfk(player)
                && plugin.getConfig().getBoolean("settings.god-mode.enabled", false)) event.setCancelled(true);
    }

    @EventHandler public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        if (event.getFrom().getX() == event.getTo().getX()
                && event.getFrom().getY() == event.getTo().getY()
                && event.getFrom().getZ() == event.getTo().getZ()) return;
        markActivity(event.getPlayer(), autoExit("movement"));
    }

    @EventHandler public void onChat(AsyncPlayerChatEvent event) {
        markActivity(event.getPlayer(), autoExit("chat"));
    }

    @EventHandler public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL) return;
        markActivity(event.getPlayer(), autoExit("interaction"));
    }

    @EventHandler public void onAnimation(PlayerAnimationEvent event) {
        markActivity(event.getPlayer(), autoExit("interaction"));
    }

    @EventHandler public void onCommand(PlayerCommandPreprocessEvent event) {
        markActivity(event.getPlayer(), autoExit("command"));
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        lastActivity.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler public void onDeath(PlayerDeathEvent event) {
        if (autoExit("death") && isAfk(event.getEntity())) setAfk(event.getEntity(), false);
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        if (isAfk(event.getPlayer())) record(event.getPlayer().getName() + " вышел с сервера, находясь AFK");
        afk.remove(id); afkSince.remove(id); lastActivity.remove(id); combatUntil.remove(id);
    }

    List<String> getAfkEntries() {
        List<String> entries = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) if (isAfk(player)) {
            entries.add(plugin.getConfig().getString("messages.list-entry", "%player% — %time%")
                    .replace("%player%", player.getName()).replace("%time%", formatTime(getAfkSeconds(player))));
        }
        return entries;
    }

    List<String> getHistory() { synchronized (history) { return new ArrayList<>(history); } }

    void clearAll() {
        afk.clear(); afkSince.clear(); lastActivity.clear(); combatUntil.clear();
        saveHistory();
    }

    private void notifyAdmins(Player player, boolean enabled) {
        if (!plugin.getConfig().getBoolean("settings.administration.notifications.enabled", false)) return;
        String permission = plugin.getConfig().getString("settings.administration.notifications.permission", "pafk.notify");
        String key = enabled ? "notify-enabled" : "notify-disabled";
        String message = plugin.getConfig().getString("messages." + key, "<gray>%player% AFK status changed.</gray>").replace("%player%", player.getName());
        for (Player target : Bukkit.getOnlinePlayers()) {
            plugin.scheduler().run(target, () -> {
                if (target.isOnline() && target.hasPermission(permission)) {
                    target.sendMessage(MiniMessageUtil.render(message));
                }
            });
        }
    }

    private void send(Player player, String key) {
        if (!plugin.getConfig().getBoolean("settings.messages.enabled", true)) return;
        sendRaw(player, key);
    }

    private void sendRaw(Player player, String key) {
        String prefix = plugin.getConfig().getString("settings.prefix", "");
        String message = plugin.getConfig().getString("messages." + key, "<gray>Сообщение не найдено.</gray>");
        player.sendMessage(MiniMessageUtil.render(prefix + " " + message));
    }

    private void record(String value) {
        if (!plugin.getConfig().getBoolean("settings.administration.history.enabled", true)) return;
        String stamp = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date());
        synchronized (history) {
            history.addFirst(stamp + " • " + value);
            int max = Math.max(1, plugin.getConfig().getInt("settings.administration.history.max-entries", 100));
            while (history.size() > max) history.removeLast();
        }
        saveHistory();
    }

    private void loadHistory() {
        if (!dataFile.exists()) return;
        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        history.addAll(data.getStringList("history"));
    }

    private synchronized void saveHistory() {
        if (!plugin.getConfig().getBoolean("settings.administration.history.enabled", true)) return;
        YamlConfiguration data = new YamlConfiguration();
        synchronized (history) { data.set("history", new ArrayList<>(history)); }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            data.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("Не удалось сохранить историю AFK: " + exception.getMessage());
        }
    }

    private String formatTime(long seconds) {
        long h = seconds / 3600, m = (seconds % 3600) / 60, s = seconds % 60;
        return h > 0 ? h + "ч " + m + "м" : m > 0 ? m + "м " + s + "с" : s + "с";
    }
}
