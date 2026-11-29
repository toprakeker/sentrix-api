package dev.toprak.sentrix.api.alert;

/** How serious an alert is. Used for colouring and for filtering the case list. */
public enum AlertSeverity {
    /** Audit trail entries, nothing to act on. */
    INFO,
    /** Worth a look. */
    WARNING,
    /** Staff should act now. */
    CRITICAL
}
