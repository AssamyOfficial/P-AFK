package corp.prime.afk;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

final class PAfkExpansion extends PlaceholderExpansion {
    private final PAfk plugin;
    private final AfkManager manager;

    PAfkExpansion(PAfk plugin, AfkManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override public @NotNull String getIdentifier() { return "pafk"; }
    @Override public @NotNull String getAuthor() { return "PrimeDev"; }
    @Override public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";
        return switch (params.toLowerCase()) {
            case "is_afk" -> String.valueOf(manager.isAfk(player));
            case "status" -> manager.isAfk(player) ? "AFK" : "ACTIVE";
            case "afk_time" -> String.valueOf(manager.getAfkSeconds(player));
            case "combat_time" -> String.valueOf(manager.getCombatSecondsLeft(player));
            default -> null;
        };
    }
}
