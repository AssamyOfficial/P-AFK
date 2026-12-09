package corp.prime.afk;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

final class PAfkCommand implements CommandExecutor {
    private final PAfk plugin;
    private final AfkManager manager;

    PAfkCommand(PAfk plugin, AfkManager manager) { this.plugin = plugin; this.manager = manager; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("pafk.admin")) {
            sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.no-permission", "<red>Недостаточно прав.</red>")));
            return true;
        }
        String action = args.length == 0 ? "help" : args[0].toLowerCase();
        switch (action) {
            case "reload" -> {
                plugin.reloadSettings();
                sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                        + plugin.getConfig().getString("messages.reload", "<green>Готово.</green>")));
            }
            case "version" -> sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                    + plugin.getConfig().getString("messages.version", "<gray>%version%</gray>")
                    .replace("%version%", plugin.getDescription().getVersion())));
            case "list" -> {
                var entries = manager.getAfkEntries();
                if (entries.isEmpty()) sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.list-empty", "<gray>Нет AFK.</gray>")));
                else {
                    sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.list-header", "<aqua>AFK %count%</aqua>").replace("%count%", String.valueOf(entries.size()))));
                    entries.forEach(line -> sender.sendMessage(MiniMessageUtil.render(line)));
                }
            }
            case "history" -> {
                var entries = manager.getHistory();
                if (entries.isEmpty()) sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.history-empty", "<gray>История пуста.</gray>")));
                else {
                    sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.history-header", "<aqua>История AFK</aqua>")));
                    entries.forEach(entry -> sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.history-entry", "<gray>%entry%</gray>").replace("%entry%", entry))));
                }
            }
            default -> plugin.getConfig().getStringList("messages.help").forEach(line -> sender.sendMessage(MiniMessageUtil.render(line)));
        }
        return true;
    }
}
