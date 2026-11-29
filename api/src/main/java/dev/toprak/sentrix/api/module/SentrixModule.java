package dev.toprak.sentrix.api.module;

/**
 * Entry point of a Sentrix module. The class named in {@code module.yml} ({@code main}) must
 * implement this interface and have a public no-argument constructor.
 *
 * <p>Lifecycle, driven by the core at server startup only (no hot reload):
 * {@link #onLoad} for every module in dependency order, then {@link #onEnable} for every module in the
 * same order, and {@link #onDisable} in reverse order on shutdown. An exception thrown from
 * {@code onLoad} or {@code onEnable} marks the module as failed and skips it (and every module
 * that depends on it); it never stops the server or other modules.</p>
 */
public interface SentrixModule {

    /**
     * Called once after the module class was instantiated. Use it to read config and prepare state.
     * Other modules are not enabled yet.
     *
     * @param context the module's handle to the core
     * @throws Exception any exception marks this module as failed
     */
    default void onLoad(ModuleContext context) throws Exception {
    }

    /**
     * Called when the module should register commands, listeners and tasks. Everything registered
     * through the {@link ModuleContext} is removed automatically after {@link #onDisable()}.
     *
     * @throws Exception any exception marks this module as failed
     */
    default void onEnable() throws Exception {
    }

    /** Called on server shutdown, in reverse dependency order. Must not throw for normal cleanup. */
    default void onDisable() {
    }
}
