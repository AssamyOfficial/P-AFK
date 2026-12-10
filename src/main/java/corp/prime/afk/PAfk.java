package corp.prime.afk;

import corp.prime.afk.api.AfkService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Constructor;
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
        Objects.requireNonNull(getCommand("afk"), "Missing /afk command").setExecutor(new AfkCommand(this, afkManager));
        PAfkCommand adminCommand = new PAfkCommand(this, afkManager);
        Objects.requireNonNull(getCommand("pafk"), "Missing /pafk command").setExecutor(adminCommand);
        Objects.requireNonNull(getCommand("pafk"), "Missing /pafk command").setTabCompleter(adminCommand);

        // Keep the original public service available for existing integrations.
        getServer().getServicesManager().register(AfkService.class, afkManager, this, ServicePriority.Highest);
        registerPrimeApiBridge();

        long interval = Math.max(1L, getConfig().getLong("settings.auto-afk.check-interval-ticks", 20L));
        scheduler.runGlobalRepeating(afkManager::tick, interval, interval);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new PAfkExpansion(this, afkManager).register();
            getLogger().info("PlaceholderAPI integration enabled.");
        }
        getLogger().info("P-AFK " + getDescription().getVersion() + " enabled.");
    }

    /**
     * Loads the optional PrimeAPI adapter only when PrimeAPI is present.
     * Keeping this reflective boundary prevents a missing optional API
     * from breaking P-AFK class loading on servers without PrimeAPI.
     */
    private void registerPrimeApiBridge() {
        if (!Bukkit.getPluginManager().isPluginEnabled("PrimeAPI")) {
            getLogger().info("PrimeAPI not found; legacy AFK service remains available.");
            return;
        }

        try {
            Class<?> bridgeClass = Class.forName("corp.prime.afk.PrimeApiAfkBridge");
            Constructor<?> constructor = bridgeClass.getConstructor(PAfk.class, AfkService.class);
            constructor.newInstance(this, afkManager);
            getLogger().info("PrimeAPI AFK integration enabled (legacy API remains registered).");
        } catch (ReflectiveOperationException exception) {
            getLogger().severe("PrimeAPI is enabled, but the AFK bridge could not be initialized: "
                    + exception.getClass().getSimpleName() + ": " + exception.getMessage());
            getLogger().severe("Check the PrimeAPI dependency in the P-AFK build and rebuild the plugin.");
            exception.printStackTrace();
        }
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (afkManager != null) afkManager.clearAll();
        getLogger().info("P-AFK disabled.");
    }

    void reloadSettings() { reloadConfig(); }
    PrimeScheduler scheduler() { return scheduler; }
}
