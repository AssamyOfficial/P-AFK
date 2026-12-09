package corp.prime.afk;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

final class AfkCommand implements CommandExecutor {
    private final PAfk plugin;
    private final AfkManager manager;

    AfkCommand(PAfk plugin, AfkManager manager) { this.plugin = plugin; this.manager = manager; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.player-only", "<red>Только игрок.</red>")));
            return true;
        }
        if (!plugin.getConfig().getBoolean("settings.enabled", true) && !manager.isAfk(player)) {
            player.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.feature-disabled", "<red>AFK отключён.</red>")));
            return true;
        }
        if (!player.hasPermission("pafk.use")) {
            player.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.no-permission", "<red>Недостаточно прав.</red>")));
            return true;
        }
        if (!manager.isAfk(player) && manager.getCombatSecondsLeft(player) > 0L) {
            String bypass = plugin.getConfig().getString("settings.combat.bypass-permission", "pafk.bypass.combat");
            if (bypass == null || bypass.isBlank() || !player.hasPermission(bypass)) {
                String message = plugin.getConfig().getString("messages.combat", "<red>Вы в бою: %seconds% сек.</red>");
                player.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                        + message.replace("%seconds%", String.valueOf(manager.getCombatSecondsLeft(player)))));
                return true;
            }
        }
        manager.toggle(player);
        return true;
    }
}
