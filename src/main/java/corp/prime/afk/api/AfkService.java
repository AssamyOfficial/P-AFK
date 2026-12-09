package corp.prime.afk.api;

import org.bukkit.entity.Player;

/** Public service contract for plugins integrating with P-AFK. */
public interface AfkService {
    boolean isAfk(Player player);
    boolean setAfk(Player player, boolean afk);
    long getAfkSeconds(Player player);
    long getCombatSecondsLeft(Player player);
}
