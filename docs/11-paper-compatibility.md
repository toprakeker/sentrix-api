# Paper version compatibility

Sentrix 0.1.0 runs on Paper 1.20.1, 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.1.2, 26.2 and 26.3 with one
jar (each of those versions was boot-tested). Your module runs on the same servers if you follow three rules.

## 1. Compile against paper-api 1.20.1

```groovy
compileOnly 'io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT'
```

Everything that compiles against 1.20.1 exists on every newer server, with the exceptions below. If you compile
against a newer API, your code can call methods that a 1.20 server does not have, and the module fails with
`NoSuchMethodError` the first time that code runs (or `onLoad failed: NoClassDefFoundError` if a whole class is
missing).

If you decide to support only newer servers, say so on your download page; Sentrix itself will still load your
module on older servers.

## 2. Emit Java 17 bytecode

Paper 1.20.1 to 1.20.4 can run on Java 17. Build with Java 21 but set `options.release = 17` (Maven:
`maven.compiler.release` 17), as in [01 Getting started](01-getting-started.md). A module built for Java 21 fails on a
Java 17 server with `onLoad failed: UnsupportedClassVersionError: ...`. Tests may use Java 21.

## 3. Guard calls that only newer servers have

Look up newer methods at runtime and keep a fallback:

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/CompatExamples.java#method-guard -->
```java
/** ItemMeta#setItemModel exists from 1.21.4 only; compiled against 1.20.1 we look it up at runtime. */
static final class ItemModels {
    private static final MethodHandle SET_ITEM_MODEL = find();

    private static MethodHandle find() {
        try {
            return MethodHandles.publicLookup().findVirtual(ItemMeta.class, "setItemModel",
                    MethodType.methodType(void.class, NamespacedKey.class));
        } catch (ReflectiveOperationException e) {
            return null;   // older server: feature off
        }
    }

    static boolean supported() {
        return SET_ITEM_MODEL != null;
    }

    static void set(ItemMeta meta, NamespacedKey model) {
        if (SET_ITEM_MODEL == null) {
            return;
        }
        try {
            SET_ITEM_MODEL.invoke(meta, model);
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }
}
```

Enum constants and registry entries added after 1.20.1 do not exist at compile time; look them up by name:

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/CompatExamples.java#enum-guard -->
```java
// Constants added after 1.20.1 do not exist at compile time: look them up by name.
Material heavyCore = Material.matchMaterial("HEAVY_CORE");   // null before 1.21
return heavyCore != null ? heavyCore : Material.STONE;
```

## Known traps

- **`InventoryView`** is an abstract class on 1.20.x and an interface from 1.21. A call like
  `event.getView().getTopInventory()` compiled against one of them fails on the other with
  `IncompatibleClassChangeError`. Use `event.getInventory()`, `event.getWhoClicked()` and friends instead, or call
  the view through reflection / method handles.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/CompatExamples.java#inventory-view -->
```java
static final class ClickListener implements Listener {
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        // InventoryView is a class on 1.20.x and an interface from 1.21. Code compiled against one
        // fails on the other (IncompatibleClassChangeError) as soon as it calls a method on the view.
        // event.getView().getTopInventory();     // do not
        Inventory top = event.getInventory();     // the top inventory, works everywhere
        HumanEntity who = event.getWhoClicked();  // instead of event.getView().getPlayer()
        who.sendMessage("Clicked in a " + top.getType());
    }
}
```

- **Attributes** were renamed in 1.21.2 (`generic.max_health` became `max_health`). Look them up through
  `Registry.ATTRIBUTE` with both keys, newest first.
- **Enum constants** that are new (for example teleport causes like `CONSUMABLE_EFFECT`, added in 1.21.2) must be
  compared by `name()`, not by constant.
- **Things that went away.** Test on the newest server too: methods deprecated in 1.20 may be gone in 26.x.

## Testing on several versions

Boot a server of the oldest and the newest supported version with Sentrix and your module, and run your commands.
Compile-time checks do not catch the `InventoryView` kind of problem; only running the code on both does.
