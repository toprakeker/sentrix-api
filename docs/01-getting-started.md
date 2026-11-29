# Getting started

You need Java 21 to build (Java 17 bytecode is produced, see below) and a Paper server with Sentrix 0.1.0 to try the
module. The API jar is served by JitPack from this repository.

## Dependency setup

The coordinate is **`com.github.toprakeker:sentrix-api:v0.1.0`** from the repository `https://jitpack.io`.

Always `compileOnly` (Maven: `provided`): the Sentrix plugin jar already contains the API classes and gives them to
your module at runtime. Next to it, compile against **paper-api 1.20.1**, the oldest server Sentrix runs on (see
[11 Paper version compatibility](11-paper-compatibility.md)).

### Gradle, Groovy DSL (`build.gradle`)

```groovy
plugins {
    id 'java'
}

repositories {
    mavenCentral()
    maven { url = 'https://repo.papermc.io/repository/maven-public/' }
    maven { url = 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.toprakeker:sentrix-api:v0.1.0'
    compileOnly 'io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT'
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

tasks.withType(JavaCompile).configureEach {
    options.release = 17   // runs on Java 17 servers (Paper 1.20.1 to 1.20.4) too
}
```

### Gradle, Kotlin DSL (`build.gradle.kts`)

```kotlin
plugins {
    java
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.toprakeker:sentrix-api:v0.1.0")
    compileOnly("io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT")
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}
```

### Maven (`pom.xml`)

```xml
<properties>
    <maven.compiler.release>17</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>

<repositories>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.toprakeker</groupId>
        <artifactId>sentrix-api</artifactId>
        <version>v0.1.0</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.20.1-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

These three setups were each tested in an empty project outside this repository that compiles the hello module
sources against nothing but the JitPack artifact and paper-api.

The JitPack artifact also has a `-sources.jar` and a `-javadoc.jar`, so your IDE shows the Javadoc. The package of
every API type is `dev.toprak.sentrix.api`.

## Your first module

A module is a normal jar with a `module.yml` at its root and one class that implements `SentrixModule`.

`src/main/resources/module.yml`:

```yaml
name: first
main: dev.example.first.MinimalModule
version: 1.0.0
description: My first Sentrix module
api-version: 1
```

The main class (needs a public no-argument constructor, which a class without constructors has):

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

Build it (`./gradlew build`), put the jar from `build/libs/` into `plugins/Sentrix/modules/` and restart the server.
The console prints `Enabled module first v1.0.0`, and `/sentrix modules` lists it.

## Next steps

- Copy [`examples/hello-module`](../examples/hello-module) for a complete module with a command, an alert, a
  suspicion report, config, player data, a paged menu and tests. Inside this repository it depends on the `:api`
  project; in your own project replace `compileOnly project(':api')` with the JitPack coordinate above.
- Read [02 module.yml](02-module-yml.md) and [03 Lifecycle](03-lifecycle.md) before you write more than a few lines.
