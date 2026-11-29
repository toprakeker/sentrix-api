# Class loading

Each module jar gets its own class loader. It looks for a class in this order:

1. **Parent**: the Sentrix API (`dev.toprak.sentrix.api.*`), Paper and Bukkit (including Adventure, which Paper
   ships), the JDK, and the classes the Sentrix plugin's own class loader can reach.
2. **Your jar**.
3. **The jars of the modules in your `depends` list**, in the order you listed them.

## What a module cannot see

- **Sentrix internals.** Every class under `dev.toprak.sentrix.` that is not in `dev.toprak.sentrix.api.` is hidden
  from modules on purpose. Use the API; if you need something it does not offer, open an issue.
- **Modules you do not depend on.** Only direct `depends` are searched, not their dependencies. Two modules without
  `depends` between them cannot use each other's classes; let them talk through Bukkit events, the suspicion bus,
  or `ctx.sentrix().module(name)` to check that the other one runs.

## Parent first: why shaded libraries must be relocated

The parent is asked first. If your jar contains a class that the parent also has (a library that Paper already
ships, like Gson, Guava, SnakeYAML or Adventure), the parent's copy is used and yours is ignored. If you shade a
different version of such a library without relocating it, your code runs against the server's version. See
[12 Packaging](12-packaging.md): never shade what Paper provides, and relocate everything you do shade.

## Resources

`getClass().getResourceAsStream("config.yml")` asks the parent first too, so it can return the Sentrix plugin's own
`config.yml` instead of yours. Use `ctx.resource(path)` and `ctx.saveDefaultResource(path)`: they read only your jar.
`ctx.config()` and `ctx.messages()` already do this for `config.yml` and `messages.yml`.

## Using another plugin's API

The parent of a module is the Sentrix plugin's class loader, so a module can use the classes of another plugin the
same way the Sentrix plugin could (the grim module uses GrimAC's API this way). Compile against that plugin's API with
`compileOnly` and never shade it.

The important rule: **only load those classes when the plugin is installed.** Keep every import of the other plugin's
API in one class and touch that class only after you checked the plugin is there. Otherwise a server without the
plugin fails with `NoClassDefFoundError`, which marks your module `FAILED`.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/OptionalPluginModule.java#optional-plugin -->
```java
@Override
public void onEnable() {
    Plugin other = ctx.plugin().getServer().getPluginManager().getPlugin("SomeAntiCheat");
    if (other == null) {
        ctx.logger().info("SomeAntiCheat is not installed: bridge stays off.");
        return;
    }
    // Wait one tick: then every plugin is enabled, whatever the load order.
    ctx.runTask(() -> {
        try {
            // OtherPluginBridge is the only class that imports the other plugin's API. It is loaded here,
            // after the check, so a server without that plugin never hits NoClassDefFoundError.
            OtherPluginBridge.attach(ctx);
        } catch (Throwable t) {
            ctx.logger().warning("SomeAntiCheat API not usable (" + t + "): bridge stays off.");
        }
    });
}
```

The real version of this pattern is `GrimModule` and `GrimBridge` in
[`examples/grim-module`](../examples/grim-module/src/main/java/dev/toprak/sentrix/grim/GrimModule.java): `GrimBridge`
is the only class that imports `ac.grim.grimac.api`, and it is created inside a `try` one tick after startup.

## No Paper rewriting

Modules are loaded by Sentrix, not by Paper's plugin loader. Paper does not rewrite module jars (no legacy material
conversion, no remapping of server internals). Use only the Paper API; code that reaches into server internals
(`net.minecraft`, `org.bukkit.craftbukkit`) is not supported.
