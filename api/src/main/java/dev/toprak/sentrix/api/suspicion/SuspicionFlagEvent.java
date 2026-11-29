package dev.toprak.sentrix.api.suspicion;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/** Fired on the main thread for every reported flag. */
public class SuspicionFlagEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String playerName;
    private final FlagRecord flag;
    private final double score;

    /**
     * @param player     player UUID
     * @param playerName player name
     * @param flag       the flag
     * @param score      score after adding the flag
     */
    public SuspicionFlagEvent(UUID player, String playerName, FlagRecord flag, double score) {
        this.player = player;
        this.playerName = playerName;
        this.flag = flag;
        this.score = score;
    }

    /** @return player UUID */
    public UUID getPlayerId() {
        return player;
    }

    /** @return player name */
    public String getPlayerName() {
        return playerName;
    }

    /** @return the flag */
    public FlagRecord getFlag() {
        return flag;
    }

    /** @return the score after this flag */
    public double getScore() {
        return score;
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
