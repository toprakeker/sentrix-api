package dev.toprak.sentrix.api.alert;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Staff alerts and cases. Every raised alert becomes a stored case (table {@code sentrix_cases}), is shown to
 * players with {@code sentrix.alerts} and logged to the console. Safe to call from any thread.
 */
public interface AlertService {

    /**
     * Raises an alert.
     *
     * @param alert the alert
     * @return the new case number
     */
    long raise(Alert alert);

    /**
     * @param id case number
     * @return the case, or empty
     */
    Optional<AlertCase> find(long id);

    /**
     * @param playerId only cases about this player, or {@code null} for all
     * @param limit    maximum number of cases, newest first
     * @return cases, newest first
     */
    List<AlertCase> recent(UUID playerId, int limit);

    /**
     * Closes a case.
     *
     * @param id       case number
     * @param closedBy name of the staff member (or {@code "console"})
     * @return {@code false} if the case does not exist or was already closed
     */
    boolean close(long id, String closedBy);
}
