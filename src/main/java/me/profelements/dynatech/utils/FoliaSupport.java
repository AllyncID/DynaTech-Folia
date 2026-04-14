package me.profelements.dynatech.utils;

import java.util.function.Consumer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

public final class FoliaSupport {

    @FunctionalInterface
    public interface Task {
        Task NONE = () -> {
        };

        void cancel();
    }

    private FoliaSupport() {
    }

    public static void executeGlobal(@Nonnull Plugin plugin, @Nonnull Runnable runnable) {
        plugin.getServer().getGlobalRegionScheduler().execute(plugin, runnable);
    }

    public static void executeRegion(@Nonnull Plugin plugin, @Nonnull Location location, @Nonnull Runnable runnable) {
        plugin.getServer().getRegionScheduler().execute(plugin, location, runnable);
    }

    public static boolean executeEntity(@Nonnull Plugin plugin, @Nonnull Entity entity, @Nonnull Runnable runnable) {
        return entity.getScheduler().execute(plugin, runnable, null, 0L);
    }

    @Nonnull
    public static Task runGlobalTimer(@Nonnull Plugin plugin, long initialDelayTicks, long periodTicks, @Nonnull Runnable runnable) {
        return wrap(plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(
            plugin,
            task -> runnable.run(),
            Math.max(1L, initialDelayTicks),
            Math.max(1L, periodTicks)
        ));
    }

    public static void forEachOnlinePlayer(@Nonnull Plugin plugin, @Nonnull Consumer<Player> action) {
        Runnable dispatch = () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                executeEntity(plugin, player, () -> action.accept(player));
            }
        };

        if (plugin.getServer().isGlobalTickThread() || Bukkit.isPrimaryThread()) {
            dispatch.run();
            return;
        }

        plugin.getServer().getGlobalRegionScheduler().execute(plugin, dispatch);
    }

    @Nonnull
    private static Task wrap(@Nullable ScheduledTask task) {
        return task == null ? Task.NONE : task::cancel;
    }
}
