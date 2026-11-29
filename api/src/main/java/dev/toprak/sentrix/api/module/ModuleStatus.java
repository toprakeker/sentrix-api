package dev.toprak.sentrix.api.module;

/** Lifecycle state of a module as reported by {@link ModuleInfo#status()}. */
public enum ModuleStatus {
    /** The jar was read and {@code module.yml} is valid, nothing instantiated yet. */
    DISCOVERED,
    /** {@link SentrixModule#onLoad} finished. */
    LOADED,
    /** {@link SentrixModule#onEnable()} finished, the module is running. */
    ENABLED,
    /** The module was shut down by the core. */
    DISABLED,
    /** The module could not be loaded or enabled; see {@link ModuleInfo#failureReason()}. */
    FAILED
}
