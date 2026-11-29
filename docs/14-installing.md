# Installing a module

1. Install Sentrix and start the server once. Sentrix creates `plugins/Sentrix/modules/`.
2. Put the module jar into `plugins/Sentrix/modules/` (not into `plugins/`).
3. Restart the server. Modules are loaded at startup only; `/reload` and `/sentrix reload` do not load new modules.
4. Check the console for `Enabled module <name> v<version>` and the summary line
   `Sentrix 0.1.0 enabled: 5 feature(s), 1/1 module(s) running.`, or run `/sentrix modules` (permission
   `sentrix.admin`).

```
plugins/
├── Sentrix-0.1.0.jar
└── Sentrix/
    ├── config.yml
    ├── messages.yml
    ├── sentrix.db                       alerts, cases and player data of all modules
    └── modules/
        ├── sentrix-module-hello-1.0.0.jar
        └── hello/                       the module's data folder
            ├── config.yml               copied from the jar on first start
            └── messages.yml
```

## Updating

Replace the jar and restart. Your `config.yml` and `messages.yml` in the data folder are kept. New keys of the
bundled files are used as defaults, but they are not written into the existing files, so tell server owners in your
changelog which keys are new.

## Removing

Delete the jar and restart. The data folder and the module's rows in `sentrix.db` (its player data namespace and
its cases) stay; delete the folder by hand if you do not need it.

## Modules that need another plugin

The grim module needs GrimAC in `plugins/`. Without it, it logs one line
(`GrimAC is not installed: Grim bridge stays disabled.`) and does nothing. Write the same kind of line for your
module, and list the plugin in your module's description.
