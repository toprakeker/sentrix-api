package dev.example.hello;

import dev.toprak.sentrix.api.suspicion.FlagRecord;
import dev.toprak.sentrix.api.suspicion.SuspicionFlagEvent;
import dev.toprak.sentrix.api.suspicion.SuspicionThresholdEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Locale;
import java.util.logging.Logger;

/** Logs every suspicion flag and threshold event (config {@code log-flags: true}). Both events fire on the main thread. */
final class FlagLogger implements Listener {

    private final Logger log;

    FlagLogger(Logger log) {
        this.log = log;
    }

    @EventHandler
    public void onFlag(SuspicionFlagEvent event) {
        FlagRecord flag = event.getFlag();
        log.info(String.format(Locale.ROOT, "%s +%.1f from %s (%s), score now %.1f", event.getPlayerName(),
                flag.weight(), flag.source(), flag.reason(), event.getScore()));
    }

    @EventHandler
    public void onThreshold(SuspicionThresholdEvent event) {
        log.warning(String.format(Locale.ROOT, "%s reached the suspicion threshold: %.1f of %.1f, last flag from %s",
                event.getPlayerName(), event.getScore(), event.getThreshold(),
                event.getRecentFlags().isEmpty() ? "-" : event.getRecentFlags().get(0).source()));
    }
}
