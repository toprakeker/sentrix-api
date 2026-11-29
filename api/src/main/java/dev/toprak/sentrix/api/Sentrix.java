package dev.toprak.sentrix.api;

import dev.toprak.sentrix.api.alert.AlertService;
import dev.toprak.sentrix.api.command.CommandRegistry;
import dev.toprak.sentrix.api.data.PlayerDataStore;
import dev.toprak.sentrix.api.gui.MenuService;
import dev.toprak.sentrix.api.message.Messages;
import dev.toprak.sentrix.api.module.ModuleInfo;
import dev.toprak.sentrix.api.suspicion.SuspicionService;

import java.util.List;
import java.util.Optional;

/**
 * Entry point of the Sentrix API. Modules receive an instance through
 * {@link dev.toprak.sentrix.api.module.ModuleContext#sentrix()}; other plugins can fetch it from the
 * Bukkit {@code ServicesManager} ({@code getServicesManager().load(Sentrix.class)}).
 *
 * <p>All methods are safe to call from the main server thread. Services that document
 * thread-safety (alerts, suspicion) may also be used from async threads, for example from
 * an anti-cheat flag callback.</p>
 */
public interface Sentrix {

    /**
     * Version of the module API. A module declares the version it was built against with
     * {@code api-version} in its {@code module.yml}; a module that asks for a newer API than
     * the running core provides is not loaded.
     */
    int API_VERSION = 1;

    /** @return the API version of the running core, always {@link #API_VERSION} */
    default int apiVersion() {
        return API_VERSION;
    }

    /** @return every module the loader found, including failed ones, in load order */
    List<ModuleInfo> modules();

    /**
     * Looks up a module by its {@code module.yml} name (case-insensitive).
     *
     * @param name module name
     * @return the module, or empty if no jar with that name was found
     */
    Optional<ModuleInfo> module(String name);

    /** @return the registry used to add staff commands */
    CommandRegistry commands();

    /** @return the staff alert and case system */
    AlertService alerts();

    /** @return the per-player key/value store backed by the Sentrix SQLite database */
    PlayerDataStore data();

    /** @return chest-menu helpers */
    MenuService menus();

    /** @return the shared suspicion score bus */
    SuspicionService suspicion();

    /** @return the core message bundle ({@code messages.yml} of the Sentrix plugin) */
    Messages messages();
}
