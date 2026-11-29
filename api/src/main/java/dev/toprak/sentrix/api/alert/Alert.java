package dev.toprak.sentrix.api.alert;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A staff alert. Raising it stores a case and shows the message to everyone with the
 * {@code sentrix.alerts} permission and in the console.
 *
 * @param source     short id of whatever raised it ({@code "modcheck"}, {@code "freeze"}, ...)
 * @param title      one line headline, plain text
 * @param playerId   the player concerned, may be {@code null}
 * @param playerName name of that player, may be {@code null}
 * @param severity   severity, {@code null} becomes {@link AlertSeverity#WARNING}
 * @param details    extra lines, plain text
 * @param actions    clickable buttons
 */
public record Alert(String source, String title, UUID playerId, String playerName, AlertSeverity severity,
                    List<String> details, List<AlertAction> actions) {

    /** Normalises nulls and makes the lists immutable. */
    public Alert {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source");
        }
        if (title == null) {
            throw new IllegalArgumentException("title");
        }
        severity = severity == null ? AlertSeverity.WARNING : severity;
        details = details == null ? List.of() : List.copyOf(details);
        actions = actions == null ? List.of() : List.copyOf(actions);
    }

    /**
     * Starts a builder.
     *
     * @param source short id of the raiser
     * @param title  headline
     * @return a new builder
     */
    public static Builder builder(String source, String title) {
        return new Builder(source, title);
    }

    /** Fluent builder for {@link Alert}. */
    public static final class Builder {
        private final String source;
        private final String title;
        private UUID playerId;
        private String playerName;
        private AlertSeverity severity = AlertSeverity.WARNING;
        private final List<String> details = new ArrayList<>();
        private final List<AlertAction> actions = new ArrayList<>();

        private Builder(String source, String title) {
            this.source = source;
            this.title = title;
        }

        /**
         * @param id   player UUID
         * @param name player name
         * @return this
         */
        public Builder player(UUID id, String name) {
            this.playerId = id;
            this.playerName = name;
            return this;
        }

        /**
         * @param severity the severity
         * @return this
         */
        public Builder severity(AlertSeverity severity) {
            this.severity = severity;
            return this;
        }

        /**
         * @param line a detail line
         * @return this
         */
        public Builder detail(String line) {
            this.details.add(line);
            return this;
        }

        /**
         * @param label   button text
         * @param command command with leading slash
         * @return this
         */
        public Builder action(String label, String command) {
            this.actions.add(new AlertAction(label, command));
            return this;
        }

        /**
         * @param label   button text
         * @param command command with leading slash
         * @param hover   tooltip
         * @return this
         */
        public Builder action(String label, String command, String hover) {
            this.actions.add(new AlertAction(label, command, hover));
            return this;
        }

        /** @return the alert */
        public Alert build() {
            return new Alert(source, title, playerId, playerName, severity, details, actions);
        }
    }
}
