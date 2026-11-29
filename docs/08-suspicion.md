# Suspicion score

Every player has one shared suspicion score. Built-in features (mod check, decoy bases) and modules (the grim
bridge, your module) add points to it. When the score reaches the threshold, staff get one alert with quick action
buttons. One weak signal from your module and one from another source can add up to an alert together.

## Reporting a flag

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/SuspicionExamples.java#report -->
```java
SuspicionService suspicion = ctx.sentrix().suspicion();
double score = suspicion.report(player.getUniqueId(), player.getName(),
        "xray",                        // source: your module name
        "12 diamond ore in 5 minutes", // reason, shown to staff
        3.0);                          // weight, must be > 0
```

`report` adds the weight, stores the flag in the player's history and returns the new score. It throws
`IllegalArgumentException` if the weight is 0, negative or NaN. It is safe to call from any thread, for example from
another plugin's async callback.

## How the score works

Server owners set these values in the core `config.yml` (`plugins/Sentrix/config.yml`):

```yaml
suspicion:
  threshold: 10.0          # score that fires the threshold event and the staff alert
  decay-per-minute: 1.0    # points removed per minute, per player
  rearm-fraction: 0.5      # after firing, the score must drop below threshold * this before it can fire again
  history-size: 20         # flags remembered per player
  alert-on-threshold: true # raise the core "suspicion" alert
```

- **Decay is linear.** With the defaults, a score of 6 is 3 after three minutes and 0 after six. It never goes below
  0.
- **The threshold fires once.** When a report brings the score to the threshold or above, `SuspicionThresholdEvent`
  fires. Further reports do not fire it again until the score has decayed below `threshold * rearm-fraction`
  (5.0 with the defaults).
- **Scores live in memory.** They start at 0 after a restart. Use [09 Player data](09-player-data.md) for things that
  must be kept.
- With `alert-on-threshold: true` the core raises a `CRITICAL` alert from source `suspicion` with the five newest
  flags and buttons Freeze, Invsee, Rollback, Spectate, and Mod check when `/modcheck` exists.

## Choosing weights

Pick weights relative to the threshold (10 by default, but server owners can change it, so read
`suspicion.threshold()` if you need the value):

- One signal that is nearly proof on its own: close to the threshold (8 to 10).
- A signal that is often wrong alone: 1 to 3, so it only counts together with others.
- Make weights configurable. The grim module has a weight per check name, `default-weight`, an `ignore` list and a
  per-player, per-check cooldown, so a check that flags 20 times a second cannot fill the score or the history.
  See [`GrimSettings`](../examples/grim-module/src/main/java/dev/toprak/sentrix/grim/GrimSettings.java) and
  [`FlagProcessor`](../examples/grim-module/src/main/java/dev/toprak/sentrix/grim/FlagProcessor.java).

With the defaults, 4 reports of weight 3 within a minute reach the threshold (12 minus a little decay). One report of
weight 3 per minute gets there too, more slowly: each minute removes 1 point, so the score grows by 2 per minute and
passes 10 with the fifth report, after 4 minutes. One report of weight 1 per minute never adds up at all.

## Reading the score

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/SuspicionExamples.java#read -->
```java
SuspicionService suspicion = ctx.sentrix().suspicion();
double now = suspicion.score(player.getUniqueId());      // after decay, 0 if unknown
double threshold = suspicion.threshold();                // suspicion.threshold of the core config
List<FlagRecord> last = suspicion.recent(player.getUniqueId(), 5);   // newest first
for (FlagRecord f : last) {
    ctx.logger().info(f.time() + " " + f.source() + ": " + f.reason() + " +" + f.weight());
}
```

`FlagRecord` holds `source`, `reason`, `weight` and `time`. `clear(player)` resets a player's score and history.

## Events

Both events are normal Bukkit events, fired on the main thread. A report from the main thread fires them right away
(inside `report`); a report from another thread fires them on the next tick.

| Event | When | Getters |
|---|---|---|
| `SuspicionFlagEvent` | after every report | `getPlayerId()`, `getPlayerName()`, `getFlag()`, `getScore()` (after adding the flag) |
| `SuspicionThresholdEvent` | after the flag event, when that report reached the threshold | `getPlayerId()`, `getPlayerName()`, `getScore()`, `getThreshold()`, `getRecentFlags()` (newest first, up to `history-size`) |

Neither event can be cancelled. To react only when your module tipped the score, check the source of the newest flag:

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/SuspicionExamples.java#events -->
```java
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
```

Register the listener with `ctx.registerListener(...)`. The grim module's
[`ThresholdListener`](../examples/grim-module/src/main/java/dev/toprak/sentrix/grim/ThresholdListener.java) raises its
own alert this way when a Grim flag pushed a player over the threshold.
