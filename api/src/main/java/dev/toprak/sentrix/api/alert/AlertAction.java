package dev.toprak.sentrix.api.alert;

/**
 * A clickable button shown under an alert.
 *
 * @param label   text on the button, plain text (for example {@code "Freeze"})
 * @param command the command run when the staff member clicks it, with leading slash
 * @param hover   tooltip text, may be {@code null}
 */
public record AlertAction(String label, String command, String hover) {

    /**
     * @param label   button text
     * @param command command with leading slash
     */
    public AlertAction(String label, String command) {
        this(label, command, null);
    }
}
