package dev.example.snippets.plugin;

// region:plugin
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
// endregion:plugin
