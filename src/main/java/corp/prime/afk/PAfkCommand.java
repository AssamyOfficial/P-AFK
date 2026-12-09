package corp.prime.afk;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

final class PAfkCommand implements CommandExecutor {
    private final PAfk plugin;

    PAfkCommand(PAfk plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("pafk.admin")) {
            sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.no-permission", "<red>Недостаточно прав.")));
            return true;
        }
        if (args.length == 0) {
            plugin.getConfig().getStringList("messages.help").forEach(line -> sender.sendMessage(MiniMessageUtil.render(line)));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadSettings();
                sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                        + plugin.getConfig().getString("messages.reload", "<green>Готово.")));
            }
            case "version" -> sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                    + plugin.getConfig().getString("messages.version", "<gray>%version%</gray>")
                    .replace("%version%", plugin.getDescription().getVersion())));
            default -> plugin.getConfig().getStringList("messages.help").forEach(line -> sender.sendMessage(MiniMessageUtil.render(line)));
        }
        return true;
    }
}
