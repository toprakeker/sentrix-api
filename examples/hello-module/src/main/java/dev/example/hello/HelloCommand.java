package dev.example.hello;

import dev.toprak.sentrix.api.command.ModuleCommand;
import dev.toprak.sentrix.api.data.DataNamespace;
import dev.toprak.sentrix.api.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** {@code /hello}, {@code /hello report <player> <reason>}, {@code /hello list}. */
final class HelloCommand implements ModuleCommand {

    static final String PERMISSION = "hello.use";
    static final String PERMISSION_REPORT = "hello.report";
    static final String PERMISSION_LIST = "hello.list";

    private final Messages messages;
    private final DataNamespace data;
    private final Reports reports;
    private final PlayerListMenu menu;

    HelloCommand(Messages messages, DataNamespace data, Reports reports, PlayerListMenu menu) {
        this.messages = messages;
        this.data = data;
        this.reports = reports;
        this.menu = menu;
    }

    @Override
    public String name() {
        return "hello";
    }

    @Override
    public String description() {
        return "Example module: greet, report a player, list players.";
    }

    @Override
    public String usage() {
        return "/hello [report <player> <reason> | list]";
    }

    @Override
    public List<String> aliases() {
        return List.of("hi");
    }

    @Override
    public String permission() {
        // Checked by the core before execute() runs; registered with default "op" if no plugin declares it.
        return PERMISSION;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (args.length == 0) {
            greet(sender);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "report" -> {
                if (!sender.hasPermission(PERMISSION_REPORT)) {
                    messages.send(sender, "no-permission");
                    return true;
                }
                if (args.length < 3) {
                    return false; // the core shows usage()
                }
                report(sender, args[1], String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
                return true;
            }
            case "list" -> {
                if (!(sender instanceof Player player)) {
                    messages.send(sender, "players-only");
                    return true;
                }
                if (!sender.hasPermission(PERMISSION_LIST)) {
                    messages.send(sender, "no-permission");
                    return true;
                }
                menu.open(player);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void greet(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "greet-console");
            return;
        }
        int count = parseInt(data.get(player.getUniqueId(), "greetings", "0")) + 1;
        data.set(player.getUniqueId(), "greetings", Integer.toString(count));
        messages.send(sender, "greet", Messages.placeholders("player", player.getName(), "count", Integer.toString(count)));
    }

    private void report(CommandSender sender, String targetName, String reason) {
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            messages.send(sender, "not-online", Messages.placeholders("player", targetName));
            return;
        }
        Player reporter = sender instanceof Player p ? p : null;
        Reports.Outcome outcome = reports.file(reporter == null ? null : reporter.getUniqueId(), sender.getName(),
                target.getUniqueId(), target.getName(), reason);
        tell(sender, target.getName(), outcome, messages);
    }

    /** Sends the reporter the result of a report. Shared with the menu. */
    static void tell(CommandSender sender, String targetName, Reports.Outcome outcome, Messages messages) {
        switch (outcome.result()) {
            case SELF -> messages.send(sender, "report-self");
            case COOLDOWN -> messages.send(sender, "report-cooldown",
                    Messages.placeholders("seconds", Long.toString(outcome.secondsLeft())));
            case FILED -> messages.send(sender, "report-done",
                    Messages.placeholders("player", targetName, "id", Long.toString(outcome.caseId())));
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String label, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String sub : List.of("report", "list")) {
                if (sub.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    out.add(sub);
                }
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("report")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))) {
                    out.add(p.getName());
                }
            }
        }
        return out;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
