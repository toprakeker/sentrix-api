package dev.example.hello;

import dev.toprak.sentrix.api.alert.Alert;
import dev.toprak.sentrix.api.alert.AlertService;
import dev.toprak.sentrix.api.alert.AlertSeverity;
import dev.toprak.sentrix.api.data.DataNamespace;
import dev.toprak.sentrix.api.message.Messages;
import dev.toprak.sentrix.api.suspicion.SuspicionService;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

/** Files a player report: one suspicion report plus one staff alert with buttons. */
final class Reports {

    /** Reporter id of this module in alerts and suspicion flags. */
    static final String SOURCE = "hello";

    /** What happened to a report. */
    enum Result { FILED, SELF, COOLDOWN }

    /**
     * @param result      what happened
     * @param caseId      the alert case number, 0 unless filed
     * @param score       the target's new score, 0 unless filed
     * @param secondsLeft cooldown left, 0 unless {@link Result#COOLDOWN}
     */
    record Outcome(Result result, long caseId, double score, long secondsLeft) {
    }

    private static final String LAST_REPORT = "last-report";

    private final SuspicionService suspicion;
    private final AlertService alerts;
    private final Messages messages;
    private final DataNamespace data;
    private final HelloSettings settings;
    private final LongSupplier clock;

    Reports(SuspicionService suspicion, AlertService alerts, Messages messages, DataNamespace data,
            HelloSettings settings, LongSupplier clock) {
        this.suspicion = suspicion;
        this.alerts = alerts;
        this.messages = messages;
        this.data = data;
        this.settings = settings;
        this.clock = clock;
    }

    /**
     * @param reporterId   reporting player, {@code null} for the console (no cooldown)
     * @param reporterName name shown to staff
     * @param targetId     reported player
     * @param targetName   reported player's name
     * @param reason       free text
     * @return the outcome
     */
    Outcome file(UUID reporterId, String reporterName, UUID targetId, String targetName, String reason) {
        if (targetId.equals(reporterId)) {
            return new Outcome(Result.SELF, 0, 0, 0);
        }
        long now = clock.getAsLong();
        if (reporterId != null) {
            long last = parseLong(data.get(reporterId, LAST_REPORT, "0"));
            long waitMs = settings.reportCooldownSeconds() * 1000L - (now - last);
            if (waitMs > 0) {
                return new Outcome(Result.COOLDOWN, 0, 0, (waitMs + 999) / 1000);
            }
            // Stored in the Sentrix database, so the cooldown survives a restart.
            data.set(reporterId, LAST_REPORT, Long.toString(now));
        }
        double score = suspicion.report(targetId, targetName, SOURCE, "reported by " + reporterName + ": " + reason,
                settings.reportWeight());
        double threshold = suspicion.threshold();
        Alert alert = Alert.builder(SOURCE, plain("alert-title", Messages.placeholders(
                        "reporter", reporterName, "player", targetName)))
                .player(targetId, targetName)
                .severity(score >= threshold ? AlertSeverity.CRITICAL : AlertSeverity.WARNING)
                .detail(plain("alert-reason", Messages.placeholders("reason", reason)))
                .detail(plain("alert-score", Messages.placeholders(
                        "score", format(score), "threshold", format(threshold))))
                // Buttons run core commands; staff without the permission just get the core's "no permission" reply.
                .action(plain("button-watch", Map.of()), "/spectate " + targetName, "Spectate " + targetName)
                .action(plain("button-inventory", Map.of()), "/invsee " + targetName)
                .action(plain("button-freeze", Map.of()), "/freeze " + targetName)
                .build();
        long caseId = alerts.raise(alert);
        return new Outcome(Result.FILED, caseId, score, 0);
    }

    // region:plain
    /** Alert texts are plain text: render the MiniMessage text from messages.yml, then drop the formatting. */
    private String plain(String key, Map<String, String> placeholders) {
        return PlainTextComponentSerializer.plainText().serialize(messages.render(key, placeholders));
    }
    // endregion:plain

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
