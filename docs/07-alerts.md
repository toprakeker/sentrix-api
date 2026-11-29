# Alerts and cases

An alert is a message to staff. Raising one:

1. stores it as a **case** with an increasing number in the Sentrix database (table `sentrix_cases`),
2. shows it in chat to every online player with the permission `sentrix.alerts`, with clickable buttons,
3. writes it to the console too (core config `alerts.console`, default `true`).

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/AlertExamples.java#raise -->
```java
AlertService alerts = ctx.sentrix().alerts();
long caseId = alerts.raise(Alert.builder("xray", target.getName() + " mined a lot of diamonds")
        .player(target.getUniqueId(), target.getName())
        .severity(AlertSeverity.WARNING)                  // INFO, WARNING (default) or CRITICAL
        .detail(blocks + " diamond ore in 10 minutes")
        .detail("World: " + target.getWorld().getName())
        .action("Watch", "/spectate " + target.getName(), "Spectate " + target.getName())
        .action("Inventory", "/invsee " + target.getName())
        .build());
```

## The parts of an alert

| Builder call | Meaning |
|---|---|
| `Alert.builder(source, title)` | `source`: short id of the raiser, use your module name. `title`: one line. Both required (`source` not blank). |
| `.player(uuid, name)` | the player the alert is about. Optional; needed if staff should find the case with `/sentrix cases <player>`. |
| `.severity(...)` | `INFO` (audit entry, nothing to do), `WARNING` (worth a look, the default), `CRITICAL` (act now) |
| `.detail(line)` | extra lines, as many as you like |
| `.action(label, command)` | a button. `command` starts with a slash. The hover text is the command. |
| `.action(label, command, hover)` | a button with your own hover text |

All texts are plain text. They are inserted into the core's alert layout as unparsed placeholders, so MiniMessage
tags in your strings are shown as typed. If you want server owners to translate your alert texts, keep them in your
`messages.yml` and turn them into plain text first, as the hello and grim modules do:

<!-- snippet: examples/hello-module/src/main/java/dev/example/hello/Reports.java#plain -->
```java
/** Alert texts are plain text: render the MiniMessage text from messages.yml, then drop the formatting. */
private String plain(String key, Map<String, String> placeholders) {
    return PlainTextComponentSerializer.plainText().serialize(messages.render(key, placeholders));
}
```

How the alert looks is decided by the core `messages.yml` (`alerts.header`, `alerts.player`, `alerts.detail`,
`alerts.button`, `alerts.actions-prefix`). The default header is
`[Sentrix] Case #<id> (<source>) <title>`. The severity is stored with the case and available to server owners as the
`<severity>` placeholder of `alerts.header`; the default layout does not print it.

### Buttons

A button runs its command as the staff member who clicked it, exactly as if they had typed it. Useful commands of
the core: `/spectate <player>`, `/invsee <player>`, `/endersee <player>`, `/freeze <player>`, `/rollback <player>`,
`/modcheck <player>`, `/decoy <player>`. If a button points to a command that may not exist (another plugin's),
check first, for example with `Bukkit.getCommandMap().getCommand("label") != null` (the grim module does this for
`/spectate` and `/modcheck`).

The case number is only known after `raise` returns, so a button cannot contain it. Staff close cases with
`/sentrix case close <id>`.

## Cases

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/AlertExamples.java#cases -->
```java
AlertService alerts = ctx.sentrix().alerts();
Optional<AlertCase> found = alerts.find(caseId);
found.ifPresent(c -> ctx.logger().info("#" + c.id() + " " + c.title() + " is " + c.status()));

List<AlertCase> open = alerts.recent(target.getUniqueId(), 20).stream()
        .filter(c -> c.status() == CaseStatus.OPEN)
        .toList();

boolean closed = alerts.close(caseId, "console");         // false if unknown or already closed
```

`AlertCase` holds `id`, `created`, `source`, `playerId`, `playerName`, `severity`, `title`, `details`, `status`
(`OPEN` or `CLOSED`), `closedBy` and `closedAt`. Staff see the last 10 cases with `/sentrix cases [player]` (needs
`sentrix.alerts`).

## Threads

`raise` can be called from any thread. The case is written right away; the chat message is sent on the main thread.

## When to alert

The core already raises a `suspicion` alert when a player's suspicion score reaches the threshold
([08 Suspicion score](08-suspicion.md)). For things that only add evidence, report suspicion points instead of raising
an alert each time; raise your own alert for things staff should see at once.
