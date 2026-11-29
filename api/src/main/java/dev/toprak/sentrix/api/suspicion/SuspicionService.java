package dev.toprak.sentrix.api.suspicion;

import java.util.List;
import java.util.UUID;

/**
 * Shared suspicion score per player. Modules report flags with a weight; the score decays over time and a
 * {@link SuspicionThresholdEvent} is fired when it reaches the configured threshold. Safe to call from any
 * thread; events are always delivered on the main thread.
 */
public interface SuspicionService {

    /**
     * Reports a flag and fires {@link SuspicionFlagEvent}; fires {@link SuspicionThresholdEvent} when the score
     * crosses the threshold (once, until it decayed below the re-arm level).
     *
     * @param player player UUID
     * @param name   player name for display
     * @param source id of the reporter
     * @param reason short reason
     * @param weight points to add, must be positive
     * @return the new score
     */
    double report(UUID player, String name, String source, String reason, double weight);

    /**
     * @param player player UUID
     * @return the current score after decay, 0 if unknown
     */
    double score(UUID player);

    /**
     * @param player player UUID
     * @param limit  maximum number of entries
     * @return the newest flags first
     */
    List<FlagRecord> recent(UUID player, int limit);

    /**
     * Resets the score and history of a player.
     *
     * @param player player UUID
     */
    void clear(UUID player);

    /** @return the score at which {@link SuspicionThresholdEvent} fires */
    double threshold();
}
