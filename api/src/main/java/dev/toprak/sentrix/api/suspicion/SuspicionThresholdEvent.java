package dev.toprak.sentrix.api.suspicion;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/** Fired on the main thread when a player's suspicion score reaches the threshold. */
public class SuspicionThresholdEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String playerName;
    private final double score;
    private final double threshold;
    private final List<FlagRecord> recent;

    /**
     * @param player     player UUID
     * @param playerName player name
     * @param score      score that crossed the threshold
     * @param threshold  the threshold
     * @param recent     newest flags first
     */
    public SuspicionThresholdEvent(UUID player, String playerName, double score, double threshold,
                                   List<FlagRecord> recent) {
        this.player = player;
        this.playerName = playerName;
        this.score = score;
        this.threshold = threshold;
        this.recent = List.copyOf(recent);
    }

    /** @return player UUID */
    public UUID getPlayerId() {
        return player;
    }

    /** @return player name */
    public String getPlayerName() {
        return playerName;
    }

    /** @return the score */
    public double getScore() {
        return score;
    }

    /** @return the threshold */
    public double getThreshold() {
        return threshold;
    }

    /** @return newest flags first */
    public List<FlagRecord> getRecentFlags() {
        return recent;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    /** @return the handler list */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
