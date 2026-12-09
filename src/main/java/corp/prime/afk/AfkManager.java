package corp.prime.afk;

import corp.prime.afk.api.AfkService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class AfkManager implements Listener, AfkService {
    private final PAfk plugin;
    private final Set<UUID> afk = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> afkSince = new ConcurrentHashMap<>();
    private final Map<UUID, Long> combatUntil = new ConcurrentHashMap<>();

    AfkManager(PAfk plugin) {
        this.plugin = plugin;
    }

    boolean toggle(Player player) {
        return setAfk(player, !isAfk(player));
    }

    @Override
    public boolean isAfk(Player player) {
        return player != null && afk.contains(player.getUniqueId());
    }

    @Override
    public boolean setAfk(Player player, boolean value) {
        if (player == null || !player.isOnline()) return false;
        UUID id = player.getUniqueId();
        if (value) {
            if (isAfk(player)) return false;
            if (getCombatSecondsLeft(player) > 0L && !hasCombatBypass(player)) return false;
            afk.add(id);
            afkSince.put(id, System.currentTimeMillis());
            send(player, "enabled");
            return true;
        }
        if (!afk.remove(id)) return false;
        afkSince.remove(id);
        send(player, "disabled");
        return true;
    }

    @Override
    public long getAfkSeconds(Player player) {
        if (player == null) return 0L;
        Long since = afkSince.get(player.getUniqueId());
        return since == null ? 0L : Math.max(0L, (System.currentTimeMillis() - since) / 1000L);
    }

    @Override
    public long getCombatSecondsLeft(Player player) {
        if (player == null) return 0L;
        UUID id = player.getUniqueId();
        Long until = combatUntil.get(id);
        if (until == null) return 0L;
        long remaining = until - System.currentTimeMillis();
        if (remaining <= 0L) {
            combatUntil.remove(id, until);
            return 0L;
        }
        return Math.max(1L, (remaining + 999L) / 1000L);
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
        if (isAfk(attacker)) plugin.scheduler().run(attacker, () -> setAfk(attacker, false));
        if (isAfk(victim)) plugin.scheduler().run(victim, () -> setAfk(victim, false));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAfkDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player
                && isAfk(player)
                && plugin.getConfig().getBoolean("settings.god-mode.enabled", false)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        if (event.getFrom().getX() == event.getTo().getX()
                && event.getFrom().getY() == event.getTo().getY()
                && event.getFrom().getZ() == event.getTo().getZ()) return;
        Player player = event.getPlayer();
        if (isAfk(player)) plugin.scheduler().run(player, () -> setAfk(player, false));
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (isAfk(player)) plugin.scheduler().run(player, () -> setAfk(player, false));
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (isAfk(player)) setAfk(player, false);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        afk.remove(id);
        afkSince.remove(id);
        combatUntil.remove(id);
    }

    void clearAll() {
        afk.clear();
        afkSince.clear();
        combatUntil.clear();
    }

    private void send(Player player, String key) {
        if (!plugin.getConfig().getBoolean("settings.messages.enabled", true)) return;
        String prefix = plugin.getConfig().getString("settings.prefix", "");
        String message = plugin.getConfig().getString("messages." + key, "<gray>Сообщение не найдено.</gray>");
        player.sendMessage(MiniMessageUtil.render(prefix + " " + message));
    }
}
