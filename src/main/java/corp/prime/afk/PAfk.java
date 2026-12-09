package corp.prime.afk;

import corp.prime.afk.api.AfkService;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class PAfk extends JavaPlugin {
    private PrimeScheduler scheduler;
    private AfkManager afkManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        scheduler = new PrimeScheduler(this);
        afkManager = new AfkManager(this);

        getServer().getPluginManager().registerEvents(afkManager, this);
        PluginCommand afk = Objects.requireNonNull(getCommand("afk"), "Missing /afk command");
        afk.setExecutor(new AfkCommand(this, afkManager));

        PluginCommand admin = Objects.requireNonNull(getCommand("pafk"), "Missing /pafk command");
        admin.setExecutor(new PAfkCommand(this));

        getServer().getServicesManager().register(AfkService.class, afkManager, this, ServicePriority.Highest);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new PAfkExpansion(this, afkManager).register();
            getLogger().info("PlaceholderAPI integration enabled.");
        }
        getLogger().info("P-AFK " + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (afkManager != null) afkManager.clearAll();
        getLogger().info("P-AFK disabled.");
    }

    void reloadSettings() {
        reloadConfig();
    }

    PrimeScheduler scheduler() { return scheduler; }
}
