package dev.toprak.sentrix.api.module;

import java.util.List;
import java.util.Optional;

/** Read-only description of a module jar found in {@code plugins/Sentrix/modules}. */
public interface ModuleInfo {

    /** @return module name from {@code module.yml} (or the jar file name if the descriptor was unreadable) */
    String name();

    /** @return module version from {@code module.yml}, {@code "unknown"} if the descriptor was unreadable */
    String version();

    /** @return optional one-line description */
    String description();

    /** @return names of modules this module needs (hard dependencies) */
    List<String> depends();

    /** @return current lifecycle state */
    ModuleStatus status();

    /** @return why the module failed, empty unless {@link #status()} is {@link ModuleStatus#FAILED} */
    Optional<String> failureReason();

    /** @return convenience for {@code status() == ENABLED} */
    default boolean enabled() {
        return status() == ModuleStatus.ENABLED;
    }
}
