package dev.example.snippets;

// region:minimal
import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.SentrixModule;

public final class MinimalModule implements SentrixModule {

    private ModuleContext ctx;

    @Override
    public void onLoad(ModuleContext context) {
        this.ctx = context;
    }

    @Override
    public void onEnable() {
        ctx.logger().info("Hello from " + ctx.name() + " " + ctx.version());
    }
}
// endregion:minimal
