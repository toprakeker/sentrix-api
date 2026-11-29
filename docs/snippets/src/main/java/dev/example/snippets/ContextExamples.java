package dev.example.snippets;

import dev.toprak.sentrix.api.message.Messages;
import dev.toprak.sentrix.api.module.ModuleContext;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** ModuleContext usage shown in docs/05-module-context.md. */
final class ContextExamples {

    private ContextExamples() {
    }

    static void config(ModuleContext ctx) {
        // region:config
        FileConfiguration cfg = ctx.config();          // plugins/Sentrix/modules/<name>/config.yml
        int radius = cfg.getInt("scan.radius", 16);    // missing keys fall back to the bundled config.yml
        List<String> worlds = cfg.getStringList("worlds");
        ctx.logger().info("radius " + radius + ", worlds " + worlds);

        ctx.reloadConfig();                            // re-read from disk, for your own reload command
        // endregion:config
    }

    static void messages(ModuleContext ctx, Player player) {
        // region:messages
        Messages messages = ctx.messages();            // plugins/Sentrix/modules/<name>/messages.yml
        messages.send(player, "welcome", Messages.placeholders("player", player.getName()));
        player.sendActionBar(messages.render("actionbar"));
        String raw = messages.raw("welcome");          // unparsed MiniMessage text, null if unknown
        // endregion:messages
        ctx.logger().fine(raw);
    }

    static void files(ModuleContext ctx) throws IOException {
        // region:files
        ctx.saveDefaultResource("rules/default.yml");  // copies the bundled file once, keeps user edits
        File rules = new File(ctx.dataFolder(), "rules/default.yml");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(rules);

        try (InputStream in = ctx.resource("rules/default.yml")) {   // read straight from the module jar
            if (in != null) {
                yaml.setDefaults(YamlConfiguration.loadConfiguration(
                        new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        }
        // endregion:files
    }

    // region:listener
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
    // endregion:listener

    static void tasks(ModuleContext ctx) {
        // region:tasks
        ctx.runTask(() -> ctx.logger().info("next tick"));
        ctx.runTaskLater(() -> ctx.logger().info("5 seconds later"), 20L * 5);
        BukkitTask timer = ctx.runTaskTimer(() -> ctx.logger().info("every minute"), 20L * 60, 20L * 60);
        timer.cancel();                                // you may cancel early; the core cancels the rest

        // Async work: the context has no async helper, use the Bukkit scheduler with the Sentrix plugin as owner
        // and cancel it yourself in onDisable().
        BukkitTask async = Bukkit.getScheduler().runTaskAsynchronously(ctx.plugin(), () -> { /* slow I/O */ });
        // endregion:tasks
        async.cancel();
    }
}
