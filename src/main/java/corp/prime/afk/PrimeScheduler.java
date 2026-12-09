package corp.prime.afk;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

final class PrimeScheduler {
    private final JavaPlugin plugin;
    private final boolean folia;

    PrimeScheduler(JavaPlugin plugin) {
        this.plugin = plugin;
        this.folia = isFolia();
    }

    void run(Player player, Runnable task) {
        if (folia && player != null) {
            if (runEntity(player, task)) return;
            plugin.getLogger().severe("Unable to schedule player task on Folia.");
            return;
        }
        Bukkit.getScheduler().runTask(plugin, task);
    }

    void runGlobalRepeating(Runnable task, long initialDelay, long period) {
        if (!folia) {
            Bukkit.getScheduler().runTaskTimer(plugin, task, initialDelay, period);
            return;
        }
        try {
            Object scheduler = Bukkit.getServer().getClass().getMethod("getGlobalRegionScheduler").invoke(Bukkit.getServer());
            Method method = scheduler.getClass().getMethod("runAtFixedRate", Plugin.class, Consumer.class, long.class, long.class);
            method.setAccessible(true);
            method.invoke(scheduler, plugin, (Consumer<Object>) ignored -> task.run(), initialDelay, period);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            plugin.getLogger().severe("Unable to schedule global P-AFK task: " + exception.getMessage());
        }
    }

    private boolean runEntity(Player player, Runnable task) {
        try {
            Object scheduler = player.getClass().getMethod("getScheduler").invoke(player);
            Method method = scheduler.getClass().getMethod("run", Plugin.class, Consumer.class, Runnable.class);
            method.setAccessible(true);
            method.invoke(scheduler, plugin, (Consumer<Object>) ignored -> task.run(), null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return false;
        }
    }

    private boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }
}
