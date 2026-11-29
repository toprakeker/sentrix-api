package dev.toprak.sentrix.api.data;

/**
 * Persistent per-player data in the Sentrix SQLite database (table {@code sentrix_player_data}).
 * Use one {@link DataNamespace} per feature so keys never collide.
 */
public interface PlayerDataStore {

    /**
     * @param name namespace, for example your module name; lower case letters, digits, {@code _} and {@code -}
     * @return the namespace
     */
    DataNamespace namespace(String name);
}
