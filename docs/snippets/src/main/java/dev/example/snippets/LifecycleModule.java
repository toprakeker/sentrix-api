package dev.example.snippets;

import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.SentrixModule;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

// region:lifecycle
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
// endregion:lifecycle
