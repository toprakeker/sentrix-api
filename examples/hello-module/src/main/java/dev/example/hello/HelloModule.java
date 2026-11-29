package dev.example.hello;

import dev.toprak.sentrix.api.data.DataNamespace;
import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.SentrixModule;

/**
 * Example Sentrix module: {@code /hello} greets and counts greetings (player data store), {@code /hello report}
 * files a player report (suspicion report + staff alert with buttons), {@code /hello list} opens a paged menu of
 * online players with a confirm dialog.
 */
public final class HelloModule implements SentrixModule {

    private ModuleContext ctx;
    private HelloSettings settings;

    @Override
    public void onLoad(ModuleContext context) {
        this.ctx = context;
        // config() copies the bundled config.yml to plugins/Sentrix/modules/hello/ on first use.
        this.settings = HelloSettings.read(context.config(), line -> context.logger().warning(line));
    }

    @Override
    public void onEnable() {
        DataNamespace data = ctx.sentrix().data().namespace("hello");
        Reports reports = new Reports(ctx.sentrix().suspicion(), ctx.sentrix().alerts(), ctx.messages(), data,
                settings, System::currentTimeMillis);
        PlayerListMenu menu = new PlayerListMenu(ctx.sentrix().menus(), ctx.sentrix().suspicion(), ctx.messages(),
                reports, settings.menuRows());
        HelloCommand command = new HelloCommand(ctx.messages(), data, reports, menu);
        // register(...) tells us when the label is taken; ctx.registerCommand(command) is the short form.
        if (!ctx.sentrix().commands().register(ctx.name(), command)) {
            ctx.logger().warning("The label /hello is taken by another command. If another plugin owns it, "
                    + "this module's command is still reachable as /sentrix:hello.");
        }
        if (settings.logFlags()) {
            ctx.registerListener(new FlagLogger(ctx.logger()));
        }
        ctx.logger().info("Hello module ready (report weight " + settings.reportWeight() + ").");
    }

    @Override
    public void onDisable() {
        // Nothing to do: the command, the listener and tasks registered through the context are removed by the core.
    }
}
