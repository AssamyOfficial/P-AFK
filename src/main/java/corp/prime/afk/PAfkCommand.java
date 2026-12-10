package corp.prime.afk;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Locale;

final class PAfkCommand implements CommandExecutor, TabCompleter {
    private static final List<String> ADMIN_ACTIONS = List.of("help", "list", "history", "reload", "version");

    private final PAfk plugin;
    private final AfkManager manager;

    PAfkCommand(PAfk plugin, AfkManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("pafk.admin")) {
            sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("messages.no-permission", "<red>Недостаточно прав.</red>")));
            return true;
        }
        String action = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (action) {
            case "reload" -> {
                plugin.reloadSettings();
                sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                        + plugin.getConfig().getString("messages.reload", "<green>Готово.</green>")));
            }
            case "version" -> {
                sender.sendMessage(MiniMessageUtil.render(plugin.getConfig().getString("settings.prefix", "") + " "
                        + plugin.getConfig().getString("messages.version", "<gray>Версия <white>%version%</white>.</gray>")
                        .replace("%version%", plugin.getDescription().getVersion())));
                sender.sendMessage(MiniMessageUtil.render("<dark_gray>Поддержка и контакты PrimeDev</dark_gray>"));
                sender.sendMessage(MiniMessageUtil.render("<gray>VK: <click:open_url:'https://vk.ru/pro100_3abei'><#75DFFF><underlined>vk.ru/pro100_3abei</underlined></#75DFFF></click></gray>"));
                sender.sendMessage(MiniMessageUtil.render("<gray>Telegram: <click:open_url:'https://t.me/pro100_3abei'><#75DFFF><underlined>t.me/pro100_3abei</underlined></#75DFFF></click></gray>"));
                sender.sendMessage(MiniMessageUtil.render("<gray>Discord: <click:open_url:'https://discord.gg/hy5MCU4pa'><#75DFFF><underlined>PrimeDev</underlined></#75DFFF></click> <dark_gray>|</dark_gray> <white>assamy_</white></gray>"));
            }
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

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("pafk.admin") || args.length != 1) return List.of();
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return ADMIN_ACTIONS.stream()
                .filter(action -> action.startsWith(prefix))
                .toList();
    }
}
