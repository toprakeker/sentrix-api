# ModuleContext

Your module gets a `ModuleContext` in `onLoad`. Keep it in a field; it is your handle to the core.

| Method | Returns |
|---|---|
| `name()`, `version()` | `name` and `version` from `module.yml` |
| `logger()` | a `java.util.logging.Logger` named after your module, child of the Sentrix logger |
| `dataFolder()` | `plugins/Sentrix/modules/<name>/`, created on first call |
| `plugin()` | the Sentrix `Plugin`, for Bukkit APIs that need a plugin owner |
| `sentrix()` | the API: alerts, suspicion, data, menus, commands, modules, core messages |
| `resource(path)` | a file from your jar, or `null` |
| `saveDefaultResource(path)` | copies a file from your jar to the data folder unless it exists |
| `config()`, `reloadConfig()` | your `config.yml` |
| `messages()` | your `messages.yml` |
| `registerListener(listener)` | registers a Bukkit listener owned by your module |
| `registerCommand(command)` | registers a command owned by your module ([06 Commands](06-commands.md)) |
| `runTask`, `runTaskLater`, `runTaskTimer` | main thread tasks owned by your module |

## Config

`config()` copies the `config.yml` from your jar to `plugins/Sentrix/modules/<name>/config.yml` on first use and
loads it. The bundled file is set as defaults, so a key that a server owner's (older) file does not have returns the
value from your jar. Nothing is written back: new keys are not added to the owner's file. The result is cached until
`reloadConfig()`.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ContextExamples.java#config -->
```java
FileConfiguration cfg = ctx.config();          // plugins/Sentrix/modules/<name>/config.yml
int radius = cfg.getInt("scan.radius", 16);    // missing keys fall back to the bundled config.yml
List<String> worlds = cfg.getStringList("worlds");
ctx.logger().info("radius " + radius + ", worlds " + worlds);

ctx.reloadConfig();                            // re-read from disk, for your own reload command
```

Sentrix does not reload modules on `/sentrix reload`. If you want a reload, add a sub command that calls
`reloadConfig()` and re-reads your values.

## Messages

`messages()` works like the core messages: `plugins/Sentrix/modules/<name>/messages.yml`, copied from your jar on
first use, with the bundled file as fallback for missing keys. Texts are [MiniMessage](https://docs.advntr.dev/minimessage/format.html).

- `<name>` tags are placeholders. Their values are inserted as plain text, so a player name can never add colours or
  click events.
- A key that is a list is joined with new lines.
- An unknown key renders as a red `Missing message: <key>`.
- `send(...)` skips a message that is an empty string, so server owners can turn a message off with `""`.
- The file is read once. There is no reload for module messages; changes need a restart.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ContextExamples.java#messages -->
```java
Messages messages = ctx.messages();            // plugins/Sentrix/modules/<name>/messages.yml
messages.send(player, "welcome", Messages.placeholders("player", player.getName()));
player.sendActionBar(messages.render("actionbar"));
String raw = messages.raw("welcome");          // unparsed MiniMessage text, null if unknown
```

`Messages.placeholders("a", "1", "b", "2")` builds the placeholder map from name/value pairs.
`ctx.sentrix().messages()` is the core bundle (`plugins/Sentrix/messages.yml`); use your own for your own texts.

## Files in the data folder

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ContextExamples.java#files -->
```java
ctx.saveDefaultResource("rules/default.yml");  // copies the bundled file once, keeps user edits
File rules = new File(ctx.dataFolder(), "rules/default.yml");
YamlConfiguration yaml = YamlConfiguration.loadConfiguration(rules);

try (InputStream in = ctx.resource("rules/default.yml")) {   // read straight from the module jar
    if (in != null) {
        yaml.setDefaults(YamlConfiguration.loadConfiguration(
                new InputStreamReader(in, StandardCharsets.UTF_8)));
    }
}
```

## Listeners

`registerListener` registers a normal Bukkit listener (the owner is the Sentrix plugin). The core unregisters it when
your module stops or fails.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ContextExamples.java#listener -->
```java
static final class QuitListener implements Listener {
    private final ModuleContext ctx;

    QuitListener(ModuleContext ctx) {
        this.ctx = ctx;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        ctx.logger().info(event.getPlayer().getName() + " left");
    }
}

static void listeners(ModuleContext ctx) {
    ctx.registerListener(new QuitListener(ctx));   // unregistered when the module is disabled
}
```

## Tasks

The three `run*` methods use the Bukkit scheduler on the main thread, with delays and periods in ticks (20 ticks =
1 second). The core cancels them when your module stops or fails.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ContextExamples.java#tasks -->
```java
ctx.runTask(() -> ctx.logger().info("next tick"));
ctx.runTaskLater(() -> ctx.logger().info("5 seconds later"), 20L * 5);
BukkitTask timer = ctx.runTaskTimer(() -> ctx.logger().info("every minute"), 20L * 60, 20L * 60);
timer.cancel();                                // you may cancel early; the core cancels the rest

// Async work: the context has no async helper, use the Bukkit scheduler with the Sentrix plugin as owner
// and cancel it yourself in onDisable().
BukkitTask async = Bukkit.getScheduler().runTaskAsynchronously(ctx.plugin(), () -> { /* slow I/O */ });
```

## Threads

| Safe from any thread | Main thread only |
|---|---|
| `alerts()` (delivery is moved to the main thread), `suspicion()` (events are fired on the main thread), `data()` (calls block until the database answers) | menus, Bukkit world, entity and inventory calls, `run*` methods |
