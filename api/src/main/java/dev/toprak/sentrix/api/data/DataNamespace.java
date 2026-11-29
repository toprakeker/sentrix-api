package dev.toprak.sentrix.api.data;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** String key/value storage for players, scoped to one feature or module. */
public interface DataNamespace {

    /**
     * @param player player UUID (online or offline)
     * @param key    key
     * @return the value, or empty
     */
    Optional<String> get(UUID player, String key);

    /**
     * @param player player UUID
     * @param key    key
     * @param def    fallback
     * @return the value or the fallback
     */
    default String get(UUID player, String key, String def) {
        return get(player, key).orElse(def);
    }

    /**
     * Stores a value, replacing an existing one.
     *
     * @param player player UUID
     * @param key    key
     * @param value  value, never {@code null}
     */
    void set(UUID player, String key, String value);

    /**
     * @param player player UUID
     * @param key    key
     * @return {@code true} if something was removed
     */
    boolean remove(UUID player, String key);

    /**
     * @param player player UUID
     * @return every key and value of that player in this namespace
     */
    Map<String, String> all(UUID player);

    /**
     * @param key key
     * @return every player that has a value for the key (for example all frozen players)
     */
    Set<UUID> playersWith(String key);

    /**
     * Removes everything this namespace stores for a player.
     *
     * @param player player UUID
     */
    void clear(UUID player);
}
