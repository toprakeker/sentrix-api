# API versioning

There are two version numbers.

| Number | Where | Now |
|---|---|---|
| API version | `Sentrix.API_VERSION`, `api-version` in `module.yml` | `1` |
| Artifact version | the JitPack tag of this repository | `v0.1.0` (the Maven version inside the jar is `0.1.0`) |

## api-version in module.yml

Write the API version you compiled against: `api-version: 1`. When the core starts, it compares it with its own API
version:

- equal or lower: the module loads;
- higher: the module is skipped with `needs Sentrix API <yours> but this Sentrix provides <core's>`.

So a module that needs calls added in a later API version declares that version, and an older Sentrix refuses it with
a clear message instead of failing later with `NoSuchMethodError`. Sentrix 0.1.0 provides API version 1, the version
of every type in this repository.

## Checking at runtime

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ApiVersionExamples.java#api-version -->
```java
int running = ctx.sentrix().apiVersion();   // API version of the installed core
int compiled = Sentrix.API_VERSION;         // constant inlined when your module was compiled
ctx.logger().info("built against API " + compiled + ", running on API " + running);
```

`Sentrix.API_VERSION` is a compile-time constant: the number is copied into your class files when you compile, so it
tells you what you built against, while `apiVersion()` tells you what the server runs.

You can also look at other modules:

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/ApiVersionExamples.java#module-info -->
```java
Optional<ModuleInfo> grim = ctx.sentrix().module("grim");   // case-insensitive
if (grim.isPresent() && grim.get().enabled()) {
    ctx.logger().info("Grim bridge " + grim.get().version() + " is running");
}
for (ModuleInfo m : ctx.sentrix().modules()) {
    ctx.logger().info(m.name() + " " + m.status() + " " + m.failureReason().orElse(""));
}
```

## Keeping both repositories in sync

The API sources in this repository are the same files the Sentrix core is built with. A new API version means a new
tag here (and a new JitPack build); depend on the tag that matches the Sentrix version you target.
