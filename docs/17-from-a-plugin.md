# Using the API from a plugin

A normal Bukkit plugin can use the Sentrix services too, for example to raise staff alerts or report suspicion
points. It does not get a `ModuleContext` (no module config, data folder or automatic cleanup), but everything under
`Sentrix` works.

Sentrix registers its API in the Bukkit `ServicesManager` when it enables:

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/plugin/MyPlugin.java#plugin -->
```java
import dev.toprak.sentrix.api.Sentrix;
import dev.toprak.sentrix.api.alert.Alert;
import org.bukkit.plugin.java.JavaPlugin;

public final class MyPlugin extends JavaPlugin {

    private Sentrix sentrix;

    @Override
    public void onEnable() {
        sentrix = getServer().getServicesManager().load(Sentrix.class);
        if (sentrix == null) {
            getLogger().warning("Sentrix is not installed, staff alerts are off.");
            return;
        }
        sentrix.alerts().raise(Alert.builder(getName().toLowerCase(), "MyPlugin started").build());
    }
}
```

In your `plugin.yml`, make Sentrix load first and give your plugin access to its classes:

```yaml
depend: [Sentrix]        # or softdepend: [Sentrix] if your plugin also works without it
```

With `softdepend`, keep every Sentrix import in a class that you only touch after `load(Sentrix.class)` returned an
object, the same rule as in [04 Class loading](04-class-loading.md).

Dependency setup is the same as for a module ([01 Getting started](01-getting-started.md)): `compileOnly`, never shade
the API.

Listeners for `SuspicionFlagEvent` and `SuspicionThresholdEvent` work in a plugin the same way as in a module
([08 Suspicion score](08-suspicion.md)). Commands should be normal plugin commands; `ctx.sentrix().commands()` is
meant for modules, it unregisters commands by module name.
