package corp.prime.afk;

import corp.prime.afk.api.AfkService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;

/**
 * Optional adapter between the historical P-AFK service and PrimeAPI.
 *
 * <p>This class is loaded reflectively only when PrimeAPI is enabled.
 * That isolation allows P-AFK to run without PrimeAPI installed.</p>
 */
public final class PrimeApiAfkBridge implements corp.prime.api.afk.AfkService {

    public PrimeApiAfkBridge(PAfk plugin, AfkService delegate) {
        Bukkit.getServicesManager().register(
                corp.prime.api.afk.AfkService.class,
                this,
                plugin,
                ServicePriority.Highest
        );
    }

    @Override
    public boolean isAfk(org.bukkit.entity.Player player) {
        return delegate.isAfk(player);
    }

    @Override
    public boolean setAfk(org.bukkit.entity.Player player, boolean afk) {
        return delegate.setAfk(player, afk);
    }

    @Override
    public long getAfkSeconds(org.bukkit.entity.Player player) {
        return delegate.getAfkSeconds(player);
    }

    @Override
    public long getCombatSecondsLeft(org.bukkit.entity.Player player) {
        return delegate.getCombatSecondsLeft(player);
    }

    private final AfkService delegate = null;
}
