# Commands and permissions

Implement `ModuleCommand` and register it in `onEnable`. Only `name()` and `execute(...)` are required.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/CommandExamples.java#command -->
```java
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
```

| Method | Default | Notes |
|---|---|---|
| `name()` | required | the label, without slash. It is lower-cased when registered. |
| `description()` | `""` | shown by `/help` |
| `usage()` | `"/" + name()` | sent as `Usage: <usage>` (red) when `execute` returns `false` |
| `aliases()` | none | more labels for the same command |
| `permission()` | `null` | `null` = everyone may run it |
| `execute(sender, label, args)` | required | `label` is what was typed (the alias, if one was used); `args` are the words after it |
| `tabComplete(sender, label, args)` | none | the last entry of `args` is the word being typed; never return `null` |

## Registering

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/CommandExamples.java#register -->
```java
// Short form, ignores the result:
ctx.registerCommand(new NoteCommand());

// Long form, tells you when the label is taken:
boolean plain = ctx.sentrix().commands().register(ctx.name(), new NoteCommand());
if (!plain) {
    ctx.logger().warning("/note is taken. If another plugin owns it, use /sentrix:note.");
}
```

`ctx.sentrix().commands().register(owner, command)` returns:

- `true`: the plain label (`/note`) is yours.
- `false` because another Sentrix module already registered that label: nothing was registered.
- `false` because another plugin owns the label: your command is still registered, but reachable only as
  `/sentrix:note`.

Commands are registered with the fallback prefix `sentrix`, so `/sentrix:note` always reaches a registered module
command. Do not use labels of the Sentrix core (`sentrix`, `invsee`, `endersee`, `rollback`, `freeze`, `unfreeze`,
`spectate`, `decoy`, `modcheck`, `checkmods`). Use the module name as `owner` (the context does this for you):
the core unregisters all commands of an owner when that module stops.

## Permissions

- The core checks `permission()` before `execute` runs. A sender without it gets
  `You do not have permission to use this command.` and no tab completion.
- If no plugin declares that permission, the core registers it with default `op`. To give it to everyone by default,
  return `null` instead, or let a permission plugin grant it.
- Sub permissions (like `notes.delete` above, or `hello.report` in the hello module) are your job: check
  `sender.hasPermission(...)` yourself. Bukkit treats a permission that nobody declared as op-only.
- Alert buttons run commands as the staff member who clicks them, so the button only works for staff who have the
  permission of that command.

## Example

[`HelloCommand`](../examples/hello-module/src/main/java/dev/example/hello/HelloCommand.java) has a base permission
(`hello.use`), two sub commands with their own permissions (`hello.report`, `hello.list`), an alias (`/hi`) and tab
completion of sub commands and online players.
