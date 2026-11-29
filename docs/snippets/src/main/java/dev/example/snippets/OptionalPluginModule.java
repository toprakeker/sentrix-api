package dev.example.snippets;

import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.SentrixModule;
import org.bukkit.plugin.Plugin;

/** Talks to another plugin's API only when that plugin is installed (the pattern of the grim module). */
public final class OptionalPluginModule implements SentrixModule {

    private ModuleContext ctx;

    @Override
    public void onLoad(ModuleContext context) {
        this.ctx = context;
    }

    // region:optional-plugin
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
    // endregion:optional-plugin

    /** Stand-in for the class that would import the other plugin's API. */
    static final class OtherPluginBridge {
        private OtherPluginBridge() {
        }

        static void attach(ModuleContext ctx) {
            ctx.logger().info("attached");
        }
    }
}
