package dev.example.hello;

import dev.toprak.sentrix.api.alert.Alert;
import dev.toprak.sentrix.api.alert.AlertCase;
import dev.toprak.sentrix.api.alert.AlertService;
import dev.toprak.sentrix.api.data.DataNamespace;
import dev.toprak.sentrix.api.message.Messages;
import dev.toprak.sentrix.api.suspicion.FlagRecord;
import dev.toprak.sentrix.api.suspicion.SuspicionService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Small in-memory stand-ins for the Sentrix services. The real ones live in the (closed) core; a module only ever
 * sees the interfaces, so tests can replace them like this.
 */
final class Fakes {

    private Fakes() {
    }

    /** DataNamespace on a map. */
    static final class Data implements DataNamespace {
        final Map<UUID, Map<String, String>> values = new HashMap<>();

        @Override
        public Optional<String> get(UUID player, String key) {
            return Optional.ofNullable(values.getOrDefault(player, Map.of()).get(key));
        }

        @Override
        public void set(UUID player, String key, String value) {
            values.computeIfAbsent(player, k -> new HashMap<>()).put(key, value);
        }

        @Override
        public boolean remove(UUID player, String key) {
            return values.getOrDefault(player, new HashMap<>()).remove(key) != null;
        }

        @Override
        public Map<String, String> all(UUID player) {
            return Map.copyOf(values.getOrDefault(player, Map.of()));
        }

        @Override
        public Set<UUID> playersWith(String key) {
            return values.entrySet().stream().filter(e -> e.getValue().containsKey(key)).map(Map.Entry::getKey)
                    .collect(Collectors.toSet());
        }

        @Override
        public void clear(UUID player) {
            values.remove(player);
        }
    }

    /** Adds weights up, no decay. */
    static final class Suspicion implements SuspicionService {
        final Map<UUID, Double> scores = new HashMap<>();
        final List<FlagRecord> flags = new ArrayList<>();
        double threshold = 10.0;

        @Override
        public double report(UUID player, String name, String source, String reason, double weight) {
            flags.add(new FlagRecord(source, reason, weight, Instant.now()));
            return scores.merge(player, weight, Double::sum);
        }

        @Override
        public double score(UUID player) {
            return scores.getOrDefault(player, 0.0);
        }

        @Override
        public List<FlagRecord> recent(UUID player, int limit) {
            return flags.stream().limit(limit).toList();
        }

        @Override
        public void clear(UUID player) {
            scores.remove(player);
        }

        @Override
        public double threshold() {
            return threshold;
        }
    }

    /** Remembers raised alerts. */
    static final class Alerts implements AlertService {
        final List<Alert> raised = new ArrayList<>();

        @Override
        public long raise(Alert alert) {
            raised.add(alert);
            return raised.size();
        }

        @Override
        public Optional<AlertCase> find(long id) {
            return Optional.empty();
        }

        @Override
        public List<AlertCase> recent(UUID playerId, int limit) {
            return List.of();
        }

        @Override
        public boolean close(long id, String closedBy) {
            return false;
        }
    }

    /** Messages from the bundled messages.yml, rendered like the core does (MiniMessage, unparsed placeholders). */
    static final class BundledMessages implements Messages {
        private final YamlConfiguration yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(
                Fakes.class.getClassLoader().getResourceAsStream("messages.yml"), StandardCharsets.UTF_8));

        @Override
        public Component render(String key, Map<String, String> placeholders) {
            String raw = raw(key);
            if (raw == null) {
                return Component.text("Missing message: " + key);
            }
            List<TagResolver> resolvers = new ArrayList<>();
            placeholders.forEach((k, v) -> resolvers.add(Placeholder.unparsed(k, v)));
            return MiniMessage.miniMessage().deserialize(raw, TagResolver.resolver(resolvers));
        }

        @Override
        public String raw(String key) {
            return yaml.isString(key) ? yaml.getString(key) : null;
        }
    }
}
