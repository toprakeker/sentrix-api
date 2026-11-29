# Player data

`ctx.sentrix().data()` is a small key/value store per player, kept in the Sentrix SQLite database
(`plugins/Sentrix/sentrix.db`, table `sentrix_player_data`). It survives restarts and works for offline players.

Keys and values are strings. Each feature or module uses its own **namespace**, so keys never collide.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/DataExamples.java#data -->
```java
DataNamespace data = ctx.sentrix().data().namespace("notes");   // [a-z0-9_-]{1,48}
UUID id = player.getUniqueId();

data.set(id, "note", "Asked about x-ray texture packs");
data.set(id, "warnings", "2");                                   // values are strings
int warnings = Integer.parseInt(data.get(id, "warnings", "0"));

Map<String, String> everything = data.all(id);                  // keys sorted by name
Set<UUID> warned = data.playersWith("warnings");                 // also offline players
boolean removed = data.remove(id, "note");
data.clear(id);                                                  // only this namespace
```

| Method | Does |
|---|---|
| `namespace(name)` | a namespace. `name` must match `[a-z0-9_-]{1,48}` (lower case), otherwise `IllegalArgumentException`. Use your module name. |
| `get(player, key)` | `Optional<String>` |
| `get(player, key, def)` | the value or `def` |
| `set(player, key, value)` | stores or replaces. The value must not be `null` (use `remove`). |
| `remove(player, key)` | `true` if something was removed |
| `all(player)` | every key and value of the player in this namespace, sorted by key |
| `playersWith(key)` | every player that has a value for the key, online or offline (the freeze feature uses this for "all frozen players") |
| `clear(player)` | removes the player's values in this namespace only |

## Things to know

- **Every call goes to the database right away** and waits for it. Calls are safe from any thread, but they are
  not free: do not call them in events that fire very often (`PlayerMoveEvent`, packet listeners). Load what you need
  on join into a map, and write when it changes.
- Numbers, times and lists have to be turned into strings yourself (`Long.toString`, `Long.parseLong`). Parse
  carefully, a server owner can edit the database.
- Data is never removed automatically, not even when your module is uninstalled. Offer a command that clears it if
  that matters.
- Namespaces are shared: two modules that pick the same namespace read and write the same keys. Built-in features
  use their own names (`freeze` for example), so do not use those.

The hello module stores a greeting counter (`greetings`) and the time of the last report (`last-report`, used for the
cooldown) in the namespace `hello`; see
[`HelloCommand`](../examples/hello-module/src/main/java/dev/example/hello/HelloCommand.java) and
[`Reports`](../examples/hello-module/src/main/java/dev/example/hello/Reports.java).
