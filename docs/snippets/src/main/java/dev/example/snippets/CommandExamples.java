package dev.example.snippets;

import dev.toprak.sentrix.api.command.ModuleCommand;
import dev.toprak.sentrix.api.module.ModuleContext;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

final class CommandExamples {

    private CommandExamples() {
    }

    // region:command
    static final class NoteCommand implements ModuleCommand {

        @Override
        public String name() {
            return "note";                          // the label, lower case, no slash
        }

        @Override
        public String description() {
            return "Write a staff note about a player.";
        }

        @Override
        public String usage() {
            return "/note <player> <text>";         // shown when execute returns false
        }

        @Override
        public List<String> aliases() {
            return List.of("staffnote");
        }

        @Override
        public String permission() {
            return "notes.use";                     // checked by the core before execute()
        }

        @Override
        public boolean execute(CommandSender sender, String label, String[] args) {
            if (args.length < 2) {
                return false;                       // core sends "Usage: /note <player> <text>"
            }
            if (args[1].equalsIgnoreCase("--delete") && !sender.hasPermission("notes.delete")) {
                sender.sendMessage("You may not delete notes.");
                return true;                        // sub-permissions are your job
            }
            sender.sendMessage("Noted for " + args[0] + ".");
            return true;
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String label, String[] args) {
            if (args.length == 1) {
                return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                        .filter(n -> n.toLowerCase().startsWith(args[0].toLowerCase())).toList();
            }
            return List.of();                       // never null
        }
    }
    // endregion:command

    static void register(ModuleContext ctx) {
        // region:register
        // Short form, ignores the result:
        ctx.registerCommand(new NoteCommand());

        // Long form, tells you when the label is taken:
        boolean plain = ctx.sentrix().commands().register(ctx.name(), new NoteCommand());
        if (!plain) {
            ctx.logger().warning("/note is taken. If another plugin owns it, use /sentrix:note.");
        }
        // endregion:register
    }
}
