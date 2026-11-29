package dev.toprak.sentrix.api.message;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.HashMap;
import java.util.Map;

/**
 * A MiniMessage message bundle loaded from a {@code messages.yml}. Placeholders are written {@code <name>} in the
 * text and are inserted as plain text, so player names can never inject formatting.
 */
public interface Messages {

    /**
     * @param key          dotted key, for example {@code "freeze.title"}
     * @param placeholders values for {@code <name>} tags, may be empty
     * @return the rendered text; a red "missing message" notice if the key is unknown
     */
    Component render(String key, Map<String, String> placeholders);

    /**
     * @param key dotted key
     * @return the rendered text without placeholders
     */
    default Component render(String key) {
        return render(key, Map.of());
    }

    /**
     * Sends a message. A message that is an empty string is not sent, so a message can be turned off in the file.
     *
     * @param to           receiver
     * @param key          dotted key
     * @param placeholders placeholder values
     */
    default void send(CommandSender to, String key, Map<String, String> placeholders) {
        String raw = raw(key);
        if (raw != null && raw.isEmpty()) {
            return;
        }
        to.sendMessage(render(key, placeholders));
    }

    /**
     * @param to  receiver
     * @param key dotted key
     */
    default void send(CommandSender to, String key) {
        send(to, key, Map.of());
    }

    /**
     * @param key dotted key
     * @return the unparsed MiniMessage text, {@code null} if the key is unknown
     */
    String raw(String key);

    /**
     * Builds a placeholder map from alternating names and values.
     *
     * @param pairs {@code name, value, name, value, ...}
     * @return the map
     */
    static Map<String, String> placeholders(String... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("placeholders need name/value pairs");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
