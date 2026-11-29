![Sentrix](assets/banner-1600x480.png)

# Sentrix module developer guide

Sentrix is a staff and moderation plugin for Paper servers (1.20.1 to 26.3). Besides its built-in features
(inventory view and rollback, freeze, spectate, decoy bases, mod check) it loads **modules**: small jars in
`plugins/Sentrix/modules/` that use the Sentrix API to add commands, staff alerts, suspicion points, per-player data
and chest menus.

This guide explains everything a module developer needs. It is written against Sentrix 0.1.0, API version 1. Every
Java snippet on these pages is compiled as part of this repository (`docs/snippets`), so the code you copy works.

| Page | What |
|---|---|
| [01 Getting started](01-getting-started.md) | Gradle (Groovy and Kotlin) and Maven setup, your first module |
| [02 module.yml](02-module-yml.md) | Every descriptor field and how the loader checks it |
| [03 Lifecycle and load order](03-lifecycle.md) | `onLoad` / `onEnable` / `onDisable`, `depends`, what happens on failure |
| [04 Class loading](04-class-loading.md) | What a module can see, other plugins, shaded libraries |
| [05 ModuleContext](05-module-context.md) | Config, messages, files, listeners, tasks, logger |
| [06 Commands and permissions](06-commands.md) | `ModuleCommand`, `CommandRegistry`, permission defaults |
| [07 Alerts and cases](07-alerts.md) | `Alert`, buttons, severity, stored cases |
| [08 Suspicion score](08-suspicion.md) | Reporting flags, weights, decay, both events |
| [09 Player data](09-player-data.md) | `PlayerDataStore` and `DataNamespace` |
| [10 Menus](10-menus.md) | `Menu`, `PagedMenu`, `ConfirmDialog` |
| [11 Paper version compatibility](11-paper-compatibility.md) | Compile against 1.20.1, guard newer calls |
| [12 Packaging](12-packaging.md) | Jar layout and name, what to shade and what never to shade |
| [13 Testing](13-testing.md) | Unit tests and MockBukkit tests without the Sentrix core |
| [14 Installing a module](14-installing.md) | Where the jar goes, where its files end up |
| [15 Troubleshooting](15-troubleshooting.md) | `/sentrix modules`, every loader message and what it means |
| [16 API versioning](16-api-versioning.md) | `api-version: 1`, the Maven version, checking at runtime |
| [17 Using the API from a plugin](17-from-a-plugin.md) | Raising alerts from a normal Bukkit plugin |

Javadoc: https://toprakeker.github.io/sentrix-api/

Example modules in this repository:

- [`examples/hello-module`](../examples/hello-module): a small module that uses every part of the API (a command
  with sub-permissions, an alert with buttons, a suspicion report, config values, the player data store, a paged menu
  with a confirm dialog, both suspicion events) plus unit and MockBukkit tests. Start your own module by copying it.
- [`examples/grim-module`](../examples/grim-module): the GrimAC bridge that ships with Sentrix 0.1.0, unchanged.
  It shows how to talk to another plugin's API safely.
