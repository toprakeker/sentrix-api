package dev.example.snippets;

import dev.toprak.sentrix.api.alert.Alert;
import dev.toprak.sentrix.api.alert.AlertCase;
import dev.toprak.sentrix.api.alert.AlertService;
import dev.toprak.sentrix.api.alert.AlertSeverity;
import dev.toprak.sentrix.api.alert.CaseStatus;
import dev.toprak.sentrix.api.module.ModuleContext;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

final class AlertExamples {

    private AlertExamples() {
    }

    static long raise(ModuleContext ctx, Player target, int blocks) {
        // region:raise
        AlertService alerts = ctx.sentrix().alerts();
        long caseId = alerts.raise(Alert.builder("xray", target.getName() + " mined a lot of diamonds")
                .player(target.getUniqueId(), target.getName())
                .severity(AlertSeverity.WARNING)                  // INFO, WARNING (default) or CRITICAL
                .detail(blocks + " diamond ore in 10 minutes")
                .detail("World: " + target.getWorld().getName())
                .action("Watch", "/spectate " + target.getName(), "Spectate " + target.getName())
                .action("Inventory", "/invsee " + target.getName())
                .build());
        // endregion:raise
        return caseId;
    }

    static void cases(ModuleContext ctx, Player target, long caseId) {
        // region:cases
        AlertService alerts = ctx.sentrix().alerts();
        Optional<AlertCase> found = alerts.find(caseId);
        found.ifPresent(c -> ctx.logger().info("#" + c.id() + " " + c.title() + " is " + c.status()));

        List<AlertCase> open = alerts.recent(target.getUniqueId(), 20).stream()
                .filter(c -> c.status() == CaseStatus.OPEN)
                .toList();

        boolean closed = alerts.close(caseId, "console");         // false if unknown or already closed
        // endregion:cases
        ctx.logger().info(open.size() + " open, closed=" + closed);
    }
}
