![Sentrix](docs/assets/banner-1600x480.png)

# Sentrix API

Public module API of **Sentrix**, a staff and moderation plugin for Paper servers (1.20.1 to 26.3): developer guide,
Javadoc and two example modules. The Sentrix plugin itself is on [Modrinth](https://modrinth.com/plugin/sentrix).

- **Developer guide:** [docs/](docs/README.md)
- **Javadoc:** https://toprakeker.github.io/sentrix-api/
- **API version:** 1 (Sentrix 0.1.0)

## Dependency

From [JitPack](https://jitpack.io/#toprakeker/sentrix-api):

```groovy
repositories {
    maven { url = 'https://repo.papermc.io/repository/maven-public/' }
    maven { url = 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.toprakeker:sentrix-api:v0.1.0'
    compileOnly 'io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT'
}
```

Kotlin DSL and Maven: [docs/01-getting-started.md](docs/01-getting-started.md). Always `compileOnly` / `provided`:
the Sentrix plugin contains the API classes. Build with `options.release = 17` so the module also runs on Java 17
servers.

## What is here

| Folder | What |
|---|---|
| `api/` | the API sources (`dev.toprak.sentrix.api`), the same files the Sentrix 0.1.0 core is built with |
| `examples/hello-module/` | small example module: a command with permissions, an alert with buttons, a suspicion report, config, player data, a paged menu with a confirm dialog, unit and MockBukkit tests. Copy it to start. |
| `examples/grim-module/` | the GrimAC bridge that ships with Sentrix 0.1.0 (`sentrix-module-grim-0.1.0.jar`), unchanged |
| `docs/` | the developer guide; `docs/snippets/` compiles every Java snippet of the guide and checks the Markdown against it |

Build everything with `./gradlew build` (Java 21). Jars land in each project's `build/libs/`: the hello module as
`sentrix-module-hello-1.0.0.jar`, which goes into `plugins/Sentrix/modules/` of a server with Sentrix.

## A module in short

`module.yml` at the root of the jar:

```yaml
name: hello
main: dev.example.hello.HelloModule
version: 1.0.0
api-version: 1
```

and a class that implements `SentrixModule`:

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/MinimalModule.java#minimal -->
```java
import dev.toprak.sentrix.api.module.ModuleContext;
import dev.toprak.sentrix.api.module.SentrixModule;

public final class MinimalModule implements SentrixModule {

    private ModuleContext ctx;

    @Override
    public void onLoad(ModuleContext context) {
        this.ctx = context;
    }

    @Override
    public void onEnable() {
        ctx.logger().info("Hello from " + ctx.name() + " " + ctx.version());
    }
}
```

Modules load at server startup only, each in its own class loader that sees the API, Paper and the JDK. Details:
[the guide](docs/README.md).

## License

MIT, see [LICENSE](LICENSE).
