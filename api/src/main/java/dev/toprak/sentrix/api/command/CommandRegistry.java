package dev.toprak.sentrix.api.command;

/** Registers module commands in the server command map. Commands are removed when their module is disabled. */
public interface CommandRegistry {

    /**
     * Registers a command.
     *
     * @param owner   the owning module name; commands are unregistered together when that module is disabled
     * @param command the command
     * @return {@code false} if the plain label is already taken (by another Sentrix command nothing is registered; by a
     *         foreign plugin the command stays reachable as {@code /sentrix:<label>})
     */
    boolean register(String owner, ModuleCommand command);

    /**
     * Removes every command registered under an owner.
     *
     * @param owner the owning module name
     */
    void unregisterAll(String owner);
}
