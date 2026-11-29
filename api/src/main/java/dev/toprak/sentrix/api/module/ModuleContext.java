package dev.toprak.sentrix.api.module;

import dev.toprak.sentrix.api.Sentrix;
import dev.toprak.sentrix.api.command.ModuleCommand;
import dev.toprak.sentrix.api.message.Messages;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.InputStream;
import java.util.logging.Logger;

/**
 * A module's handle to the core. Listeners, commands and tasks registered through it are owned by the
 * module and removed automatically when the module is disabled.
 */
public interface ModuleContext {

    /** @return module name from {@code module.yml} */
    String name();

    /** @return module version from {@code module.yml} */
    String version();

    /** @return a logger prefixed with the module name */
    Logger logger();

    /** @return {@code plugins/Sentrix/modules/<name>/}, created on first use */
    File dataFolder();

    /** @return the Sentrix plugin, for APIs that need a plugin owner. Prefer the helper methods of this interface. */
    Plugin plugin();

    /** @return the core API */
    Sentrix sentrix();

    /**
     * Opens a file bundled in the module jar. Unlike {@code getResourceAsStream} on the class, this never
     * falls back to resources of the core jar.
     *
     * @param path path inside the jar, for example {@code "config.yml"}
     * @return the stream, or {@code null} if the jar has no such file
     */
    InputStream resource(String path);

    /**
     * Copies a bundled file to the data folder unless a file with that name exists already.
     *
     * @param path path inside the jar, also the target path below {@link #dataFolder()}
     */
    void saveDefaultResource(String path);

    /**
     * @return {@code <dataFolder>/config.yml}; the bundled {@code config.yml} supplies defaults and is copied
     *         on first use. Cached until {@link #reloadConfig()}.
     */
    FileConfiguration config();

    /** Re-reads {@link #config()} from disk. */
    void reloadConfig();

    /**
     * @return the module's own message bundle: {@code <dataFolder>/messages.yml} with the bundled
     *         {@code messages.yml} as defaults (MiniMessage format)
     */
    Messages messages();

    /**
     * Registers a Bukkit listener owned by this module.
     *
     * @param listener the listener
     */
    void registerListener(Listener listener);

    /**
     * Registers a command owned by this module (shortcut for {@code sentrix().commands().register(...)}).
     *
     * @param command the command
     */
    void registerCommand(ModuleCommand command);

    /**
     * Runs a task on the next tick; cancelled automatically when the module is disabled.
     *
     * @param task the task
     * @return the scheduled task
     */
    BukkitTask runTask(Runnable task);

    /**
     * Runs a task after a delay; cancelled automatically when the module is disabled.
     *
     * @param task  the task
     * @param delay delay in ticks
     * @return the scheduled task
     */
    BukkitTask runTaskLater(Runnable task, long delay);

    /**
     * Runs a repeating task; cancelled automatically when the module is disabled.
     *
     * @param task   the task
     * @param delay  delay before the first run in ticks
     * @param period ticks between runs
     * @return the scheduled task
     */
    BukkitTask runTaskTimer(Runnable task, long delay, long period);
}
