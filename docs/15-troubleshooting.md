# Troubleshooting

## /sentrix modules

`/sentrix modules` (permission `sentrix.admin`) lists every jar the loader found, in load order; jars whose
`module.yml` could not be read come last:

```
Sentrix modules (3)
 - grim v0.1.0 [enabled] depends: -
 - hello v1.0.0 [enabled] depends: -
 - broken v1.0 [failed] onEnable failed: IllegalStateException: no world named arena
```

The status is one of `discovered`, `loaded`, `enabled`, `disabled`, `failed`. For a failed module the reason is
printed instead of the dependencies. A jar whose `module.yml` could not be read is listed under its file name
(without `.jar`) with version `unknown`.

The console has the same reasons when the server starts, as `Module <name> skipped: <reason>` (warning) or, for
exceptions from your code, `Module <name> failed and was skipped: <reason>` (error, with the stack trace below it).

## Loader messages

| Message | Cause | Fix |
|---|---|---|
| `invalid module jar: no module.yml in the jar` | `module.yml` is missing or not at the root of the jar | put it in `src/main/resources/` |
| `invalid module jar: module.yml is not valid YAML: ...` | YAML syntax error | check quotes and indentation |
| `invalid module jar: module.yml needs a 'name' made of letters, digits, '_' or '-'` | `name` missing, too long (over 40) or has other characters | e.g. `name: my-module` |
| `invalid module jar: module.yml needs a 'main' class` | `main` missing or empty | full class name |
| `invalid module jar: module.yml needs an integer 'api-version'` | missing, quoted (`"1"`) or a decimal (`1.0`) | `api-version: 1` |
| `invalid module jar: api-version must be 1 or higher` | `0` or negative | `api-version: 1` |
| `invalid module jar: <other text>` | the file is not a readable jar (zip) | rebuild it |
| `built into the Sentrix core now; delete <jar>` | an old `modcheck` module jar | delete the jar, the mod check is built in |
| `needs Sentrix API 2 but this Sentrix provides 1` | the module was made for a newer Sentrix | update Sentrix, or use an older module version |
| `duplicate module name 'x' (already loaded from <jar>)` | two jars with the same `name` (often an old and a new version) | delete the old jar |
| `missing dependency 'x'` | a module from `depends` is not installed | install it, or fix the name |
| `dependency 'x' failed to load` | a module from `depends` failed | fix that module first |
| `circular dependency involving [a, b]` | modules depend on each other in a circle | remove one of the `depends` |
| `onLoad failed: ClassNotFoundException: <class>` | `main` is wrong, or the class is not in the jar | compare `main` with the package and class name |
| `onLoad failed: IllegalStateException: <class> does not implement SentrixModule` | the `main` class does not implement the interface | `implements SentrixModule` |
| `onLoad failed: NoSuchMethodException: <class>.<init>()` | the main class has no no-argument constructor | add a public one |
| `onLoad failed: IllegalAccessException: ...` | the main class or its constructor is not public | make both public |
| `onLoad failed: NoClassDefFoundError: <class>` | a class your code needs is not there: another plugin's API without the plugin, a library you forgot to shade, or a Sentrix internal class | see [04 Class loading](04-class-loading.md) |
| `onLoad failed: UnsupportedClassVersionError: ...` | the module was compiled for a newer Java than the server runs | `options.release = 17` |
| `onLoad failed: <exception>` / `onEnable failed: <exception>` | your code threw | read the stack trace in the console |
| `dependency 'x' is not enabled` | a dependency loaded but failed in `onEnable` | fix that module first |

## Other problems

| Problem | Check |
|---|---|
| The module is not listed at all | Is the jar in `plugins/Sentrix/modules/` (not `plugins/`) and does its name end in `.jar`? Did you restart? |
| Paper complains that a jar in `plugins/` has no `plugin.yml` | a module jar was put into `plugins/`; move it to `plugins/Sentrix/modules/` |
| My command does nothing / says Unknown command | Did `register` return `false`? Another module or plugin may own the label; try `/sentrix:<label>`. |
| `You do not have permission to use this command.` | The command's permission defaults to op unless a plugin declares it; grant it with a permission plugin. |
| `Usage: ...` shows every time | `execute` returned `false`. |
| `Missing message: <key>` in chat | The key is not in your bundled `messages.yml` (and not in the server's copy). |
| Config changes have no effect | Module config is read at startup or when you call `reloadConfig()`; `/sentrix reload` does not reload modules. |
| My `config.yml` contains the core's settings | You used `getClass().getResourceAsStream`; use `ctx.resource` / `ctx.config()`. |
| No alert in chat | Staff need `sentrix.alerts`. With `alerts.console: true` the alert is also in the console. |
| No threshold alert although flags arrive | The threshold fires once until the score falls below `threshold * rearm-fraction`; `alert-on-threshold` may be `false`. |
| `IllegalArgumentException: weight must be positive` | `report` was called with a weight of 0 or less. |
| `IllegalArgumentException: Namespace must match [a-z0-9_-]{1,48}` | use a lower case namespace name. |
| `IncompatibleClassChangeError` on 1.20 or 1.21 | `InventoryView` call, see [11 Paper version compatibility](11-paper-compatibility.md). |
