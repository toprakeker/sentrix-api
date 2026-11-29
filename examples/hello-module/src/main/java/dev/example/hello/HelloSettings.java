package dev.example.hello;

import org.bukkit.configuration.ConfigurationSection;

import java.util.function.Consumer;

/**
 * Values of the module's {@code config.yml}, checked once at startup.
 *
 * @param reportWeight          suspicion points per report, above 0
 * @param reportCooldownSeconds seconds between two reports of one player
 * @param menuRows              rows of the player list menu, 2 to 6
 * @param logFlags              log every suspicion flag to the console
 */
record HelloSettings(double reportWeight, int reportCooldownSeconds, int menuRows, boolean logFlags) {

    static HelloSettings read(ConfigurationSection cfg, Consumer<String> warn) {
        double weight = cfg.getDouble("report-weight", 2.0);
        if (!(weight > 0)) {
            // SuspicionService.report rejects weights of 0 or less
            warn.accept("report-weight must be above 0, using 2.0");
            weight = 2.0;
        }
        int cooldown = Math.max(0, cfg.getInt("report-cooldown-seconds", 60));
        int rows = cfg.getInt("menu-rows", 4);
        if (rows < 2 || rows > 6) {
            warn.accept("menu-rows must be 2 to 6, using 4");
            rows = 4;
        }
        return new HelloSettings(weight, cooldown, rows, cfg.getBoolean("log-flags", false));
    }
}
