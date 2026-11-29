package dev.toprak.sentrix.grim;

import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.SentrixModule;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * GrimAC bridge. Every Grim flag becomes a weighted, throttled suspicion report; when the shared score reaches the
 * core threshold, staff get an alert with Watch / Freeze / Modcheck / Invsee buttons. Without the GrimAC plugin the
 * module logs one line and does nothing.
 */
public final class GrimModule implements SentrixModule {

    private static final String GRIM_PLUGIN = "GrimAC";

    private ModuleContext ctx;
    private AutoCloseable bridge;

    @Override
    public void onLoad(ModuleContext context) {
        this.ctx = context;
    }

    @Override
    public void onEnable() {
        Plugin grimPlugin = ctx.plugin().getServer().getPluginManager().getPlugin(GRIM_PLUGIN);
        if (grimPlugin == null) {
            ctx.logger().info("GrimAC is not installed: Grim bridge stays disabled.");
            return;
        }
        GrimSettings settings = GrimSettings.parse(ctx.config(), line -> ctx.logger().warning(line));
        FlagProcessor processor = new FlagProcessor(settings, System::currentTimeMillis,
                ctx.sentrix().suspicion()::report);
        GrimAlertFactory factory = new GrimAlertFactory(
                (key, ph) -> PlainTextComponentSerializer.plainText().serialize(ctx.messages().render(key, ph)),
                label -> Bukkit.getCommandMap().getCommand(label) != null);
        ctx.registerListener(new ThresholdListener(settings, processor, factory, ctx.sentrix().alerts(),
                label -> Bukkit.getCommandMap().getCommand(label) != null,
                id -> Bukkit.getPlayer(id) != null,
                command -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command),
                ctx.logger()));
        ctx.runTaskTimer(processor::prune, 20L * 60 * 5, 20L * 60 * 5);
        // Attach one tick later: by then every plugin is enabled, so Grim's API is initialised whatever the load order.
        ctx.runTask(() -> attach(grimPlugin, settings, processor));
    }

    private void attach(Plugin grimPlugin, GrimSettings settings, FlagProcessor processor) {
        if (!grimPlugin.isEnabled()) {
            ctx.logger().info("GrimAC is installed but not enabled: Grim bridge stays disabled.");
            return;
        }
        try {
            GrimBridge b = new GrimBridge(ctx.plugin(), processor, settings.exemptPermission(), ctx.logger());
            bridge = b;
            ctx.logger().info("Grim bridge active (GrimAC " + b.grimVersion() + "): flags -> suspicion score, alerts at the "
                    + "core threshold.");
        } catch (Throwable t) {
            ctx.logger().warning("GrimAC is installed but its API could not be used (" + t + "): Grim bridge stays disabled.");
        }
    }

    @Override
    public void onDisable() {
        if (bridge != null) {
            try {
                bridge.close();
            } catch (Exception ignored) {
                // nothing left to clean up
            }
            bridge = null;
        }
    }
}
