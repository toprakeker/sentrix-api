package dev.example.snippets;

import dev.toprak.sentrix.api.Sentrix;
import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.ModuleInfo;

import java.util.Optional;

final class ApiVersionExamples {

    private ApiVersionExamples() {
    }

    static void check(ModuleContext ctx) {
        // region:api-version
        int running = ctx.sentrix().apiVersion();   // API version of the installed core
        int compiled = Sentrix.API_VERSION;         // constant inlined when your module was compiled
        ctx.logger().info("built against API " + compiled + ", running on API " + running);
        // endregion:api-version
    }

    static void otherModule(ModuleContext ctx) {
        // region:module-info
        Optional<ModuleInfo> grim = ctx.sentrix().module("grim");   // case-insensitive
        if (grim.isPresent() && grim.get().enabled()) {
            ctx.logger().info("Grim bridge " + grim.get().version() + " is running");
        }
        for (ModuleInfo m : ctx.sentrix().modules()) {
            ctx.logger().info(m.name() + " " + m.status() + " " + m.failureReason().orElse(""));
        }
        // endregion:module-info
    }
}
