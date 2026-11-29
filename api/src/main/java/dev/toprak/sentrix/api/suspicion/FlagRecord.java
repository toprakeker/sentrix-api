package dev.toprak.sentrix.api.suspicion;

import java.time.Instant;

/**
 * One suspicion flag.
 *
 * @param source id of whatever raised it ({@code "modcheck"}, {@code "grim"}, ...)
 * @param reason short reason text
 * @param weight how many points it added
 * @param time   when it was reported
 */
public record FlagRecord(String source, String reason, double weight, Instant time) {
}
