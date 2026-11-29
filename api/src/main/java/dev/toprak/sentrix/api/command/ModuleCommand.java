package dev.toprak.sentrix.api.command;

import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * A staff command contributed by a module. Implement this and pass it to
 * {@link CommandRegistry#register(String, ModuleCommand)}.
 */
public interface ModuleCommand {

    /** @return the command label without a slash, lower case */
    String name();

    /** @return short help text */
    default String description() {
        return "";
    }

    /** @return usage line, for example {@code "/modcheck <player>"} */
    default String usage() {
        return "/" + name();
    }

    /** @return alternative labels */
    default List<String> aliases() {
        return List.of();
    }

    /**
     * @return the permission needed to run the command. It is registered with default {@code op} if no
     *         plugin declared it. Return {@code null} for a command everyone may use.
     */
    default String permission() {
        return null;
    }

    /**
     * Runs the command. The permission was already checked by the core.
     *
     * @param sender who ran it
     * @param label  the label that was typed
     * @param args   arguments after the label
     * @return {@code false} to show {@link #usage()}
     */
    boolean execute(CommandSender sender, String label, String[] args);

    /**
     * Tab completion.
     *
     * @param sender who is typing
     * @param label  the label that was typed
     * @param args   arguments so far, the last one is the partial word
     * @return suggestions, never {@code null}
     */
    default List<String> tabComplete(CommandSender sender, String label, String[] args) {
        return List.of();
    }
}
