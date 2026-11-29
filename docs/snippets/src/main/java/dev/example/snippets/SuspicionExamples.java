package dev.example.snippets;

import dev.toprak.sentrix.api.suspicion.FlagRecord;
import dev.toprak.sentrix.api.suspicion.SuspicionFlagEvent;
import dev.toprak.sentrix.api.suspicion.SuspicionService;
import dev.toprak.sentrix.api.suspicion.SuspicionThresholdEvent;
import dev.toprak.sentrix.api.module.ModuleContext;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;

final class SuspicionExamples {

    private SuspicionExamples() {
    }

    static void report(ModuleContext ctx, Player player) {
        // region:report
        SuspicionService suspicion = ctx.sentrix().suspicion();
        double score = suspicion.report(player.getUniqueId(), player.getName(),
                "xray",                        // source: your module name
                "12 diamond ore in 5 minutes", // reason, shown to staff
                3.0);                          // weight, must be > 0
        // endregion:report
        ctx.logger().info("score " + score);
    }

    static void read(ModuleContext ctx, Player player) {
        // region:read
        SuspicionService suspicion = ctx.sentrix().suspicion();
        double now = suspicion.score(player.getUniqueId());      // after decay, 0 if unknown
        double threshold = suspicion.threshold();                // suspicion.threshold of the core config
        List<FlagRecord> last = suspicion.recent(player.getUniqueId(), 5);   // newest first
        for (FlagRecord f : last) {
            ctx.logger().info(f.time() + " " + f.source() + ": " + f.reason() + " +" + f.weight());
        }
        // endregion:read
        ctx.logger().info(now + "/" + threshold);
    }

    // region:events
    static final class SuspicionListener implements Listener {
        private final ModuleContext ctx;

        SuspicionListener(ModuleContext ctx) {
            this.ctx = ctx;
        }

        @EventHandler
        public void onFlag(SuspicionFlagEvent event) {
            // every report from every source, on the main thread
            FlagRecord flag = event.getFlag();
            ctx.logger().fine(event.getPlayerName() + " +" + flag.weight() + " (" + flag.source() + "), score "
                    + event.getScore());
        }

        @EventHandler
        public void onThreshold(SuspicionThresholdEvent event) {
            // once per crossing; fires again only after the score fell below threshold * rearm-fraction
            List<FlagRecord> flags = event.getRecentFlags();     // newest first
            boolean mine = !flags.isEmpty() && flags.get(0).source().equals(ctx.name());
            if (mine) {
                ctx.logger().warning(event.getPlayerName() + " reached " + event.getScore() + " / "
                        + event.getThreshold() + " because of this module");
            }
        }
    }
    // endregion:events
}
