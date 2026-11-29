package dev.toprak.sentrix.api.alert;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * A stored alert.
 *
 * @param id         case number, unique and increasing
 * @param created    when the alert was raised
 * @param source     id of the raiser
 * @param playerId   player concerned, may be {@code null}
 * @param playerName name of that player, may be {@code null}
 * @param severity   severity
 * @param title      headline
 * @param details    detail lines
 * @param status     open or closed
 * @param closedBy   who closed it, {@code null} while open
 * @param closedAt   when it was closed, {@code null} while open
 */
public record AlertCase(long id, Instant created, String source, UUID playerId, String playerName,
                        AlertSeverity severity, String title, List<String> details, CaseStatus status,
                        String closedBy, Instant closedAt) {
}
