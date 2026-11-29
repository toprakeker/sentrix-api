# Lifecycle and load order

## When modules run

Modules are loaded **once, at server startup**, while the Sentrix plugin enables. In this order Sentrix:

1. opens its database and creates the shared services (alerts, player data, menus, suspicion, commands),
2. registers the `Sentrix` API object in the Bukkit `ServicesManager`,
3. enables its built-in features,
4. calls `onLoad` on every module, then `onEnable` on every module.

When the server stops, Sentrix calls `onDisable` on every enabled module (in reverse order) before it disables its
own features.

There is **no hot reload**. `/sentrix reload` re-reads the core `config.yml` and `messages.yml` only; modules are
not touched. To update or add a module, replace the jar and restart the server.

Because Sentrix enables before plugins that load after it, other plugins may not be enabled yet in your
`onLoad`/`onEnable`. If you need another plugin, wait one tick with `ctx.runTask(...)` (the grim module does this,
see [04 Class loading](04-class-loading.md)).

## The three methods

All three have empty default implementations, so implement only what you need.

| Method | Called | Use it to |
|---|---|---|
| `onLoad(ModuleContext)` | once, after the class was created, in dependency order | keep the context, read and check config, prepare state |
| `onEnable()` | once, after every module's `onLoad`, same order | register commands, listeners and tasks |
| `onDisable()` | on shutdown, reverse order, only if `onEnable` succeeded | save state, close your own resources |

Everything you registered through the `ModuleContext` (commands, listeners, tasks) is removed by the core after
`onDisable`, so you do not have to unregister it yourself. Things you started outside the context (an async task
from the Bukkit scheduler, a thread, a socket) are yours to stop.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/LifecycleModule.java#lifecycle -->
```java
public final class LifecycleModule implements SentrixModule, Listener {

    private ModuleContext ctx;
    private int maxWarnings;
    private final Set<String> seen = new HashSet<>();

    @Override
    public void onLoad(ModuleContext context) {
        // Read and check config here. Other modules are loaded but not enabled yet.
        this.ctx = context;
        this.maxWarnings = context.config().getInt("max-warnings", 3);
        if (maxWarnings < 1) {
            // Any exception marks this module FAILED; the server and other modules keep running.
            throw new IllegalArgumentException("max-warnings must be 1 or higher");
        }
    }

    @Override
    public void onEnable() {
        // Register commands, listeners and tasks here. The core removes them after onDisable().
        ctx.registerListener(this);
        ctx.runTaskTimer(seen::clear, 20L * 60, 20L * 60);
    }

    @Override
    public void onDisable() {
        // Server shutdown only (there is no hot reload). Save state, do not throw.
        try {
            Files.write(Path.of(ctx.dataFolder().getPath(), "seen.txt"), seen);
        } catch (IOException e) {
            ctx.logger().warning("Could not save seen.txt: " + e.getMessage());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        seen.add(event.getPlayer().getName());
    }
}
```

## Order and depends

The loader sorts modules so that each module comes after the modules in its `depends` list. Modules without a
dependency between them are ordered by name. `onLoad` and `onEnable` run in that order, `onDisable` in reverse.

`depends` entries are hard dependencies. There is no soft dependency in `module.yml`: if you only want to use another
module when it is there, leave it out of `depends` and look it up at runtime with `ctx.sentrix().module("name")`
(you then cannot use its classes, see [04 Class loading](04-class-loading.md)).

## Failure behaviour

A broken module never stops the server, Sentrix or other modules. The module is marked `FAILED` with a reason, the
reason is logged and shown in `/sentrix modules`, and:

| What went wrong | Result |
|---|---|
| `module.yml` missing or invalid, duplicate name, API too new | the module is skipped before any class is loaded |
| a name in `depends` is not installed | `missing dependency 'x'`, module skipped |
| a dependency failed | `dependency 'x' failed to load`, module skipped |
| modules depend on each other in a circle | every module of the circle fails with `circular dependency involving [...]` |
| `onLoad` throws (any `Throwable`, also class loading errors) | `onLoad failed: <Exception>: <message>`, logged with stack trace |
| `onEnable` throws | `onEnable failed: <Exception>: <message>`, logged with stack trace |
| a dependency failed in `onEnable` | `dependency 'x' is not enabled`, module skipped |
| `onDisable` throws | logged as a warning, shutdown continues |

When a module fails in `onLoad` or `onEnable`, the core removes whatever it registered through the context so far
(commands, listeners, tasks) and closes its class loader. `onDisable` is not called for a failed module, so clean up
anything else before you throw.

To refuse to start on bad configuration, throw from `onLoad` with a clear message, as in the example above. The
message ends up in `/sentrix modules`.

## Status values

`ModuleInfo#status()` (from `ctx.sentrix().modules()` or `ctx.sentrix().module(name)`) is one of:

| Status | Meaning |
|---|---|
| `DISCOVERED` | jar and `module.yml` read, class not created yet |
| `LOADED` | `onLoad` finished |
| `ENABLED` | `onEnable` finished, the module is running |
| `DISABLED` | stopped by the core at shutdown |
| `FAILED` | see `failureReason()` |
