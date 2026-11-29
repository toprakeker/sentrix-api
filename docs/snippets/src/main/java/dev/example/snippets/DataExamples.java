package dev.example.snippets;

import dev.toprak.sentrix.api.data.DataNamespace;
import dev.toprak.sentrix.api.module.ModuleContext;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class DataExamples {

    private DataExamples() {
    }

    static void use(ModuleContext ctx, Player player) {
        // region:data
        DataNamespace data = ctx.sentrix().data().namespace("notes");   // [a-z0-9_-]{1,48}
        UUID id = player.getUniqueId();

        data.set(id, "note", "Asked about x-ray texture packs");
        data.set(id, "warnings", "2");                                   // values are strings
        int warnings = Integer.parseInt(data.get(id, "warnings", "0"));

        Map<String, String> everything = data.all(id);                  // keys sorted by name
        Set<UUID> warned = data.playersWith("warnings");                 // also offline players
        boolean removed = data.remove(id, "note");
        data.clear(id);                                                  // only this namespace
        // endregion:data
        ctx.logger().info(warnings + " " + everything + " " + warned.size() + " " + removed);
    }
}
