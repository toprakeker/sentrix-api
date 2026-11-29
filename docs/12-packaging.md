# Packaging

## What goes into the jar

```
sentrix-module-hello-1.0.0.jar
├── module.yml           required, at the root
├── config.yml           optional, defaults for ctx.config()
├── messages.yml         optional, defaults for ctx.messages()
└── dev/example/hello/   your classes
```

Your module jar must **not** contain `plugin.yml`: it is not a Bukkit plugin, and it does not go into `plugins/`.

## Jar name

The loader does not care about the file name, but use `sentrix-module-<name>-<version>.jar`, like the shipped
`sentrix-module-grim-0.1.0.jar`. Server owners can then tell modules from plugins and see the version. Jars are read in
file name order; if two jars use the same module `name`, the first one (by file name) wins and the second is skipped.

```groovy
tasks.named('jar') {
    archiveFileName = "sentrix-module-hello-${project.version}.jar"
}
```

## Never shade

- **The Sentrix API** (`com.github.toprakeker:sentrix-api`). The core provides it. A copy in your jar is ignored at
  best (the parent class loader is asked first) and confusing at worst. Keep it `compileOnly` / `provided`.
- **Paper, Bukkit, Adventure** and the libraries Paper ships (Gson, Guava, SnakeYAML, ...). Same reason.
- **Other plugins' APIs** (GrimAC's `GrimAPI`, for example). The plugin provides them at runtime.

## Shading other libraries

If you need a library that the server does not have, shade it into your jar with the Gradle Shadow plugin (or the
Maven Shade plugin) and **relocate** it into your own package (for example `dev.example.hello.libs.`). Without
relocation, a copy of the same library in Paper or in another plugin can win over yours, see
[04 Class loading](04-class-loading.md). Check the jar with `unzip -l` before you release it: only your package,
`module.yml` and your resources should be in it.

## Checklist before a release

- `module.yml` has the right `name`, `main`, `version` and `api-version: 1`.
- `./gradlew build` passes, tests included.
- `unzip -l build/libs/<jar>` shows no `dev/toprak/sentrix/api/`, no `org/bukkit/`, no `plugin.yml`.
- Class files are Java 17 (`javap -v` shows `major version: 61`) if you support Paper 1.20.1 to 1.20.4.
- You started a server with Sentrix and the jar, and `/sentrix modules` shows it as `enabled`.
