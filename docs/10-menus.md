# Menus

`ctx.sentrix().menus()` builds chest menus. Items in a Sentrix menu cannot be taken out: every click and drag in
the menu (also in the player's own inventory while the menu is open) is cancelled, and clicks on a slot of the menu
call that slot's handler. Use menus on the main thread only.

## Plain menu

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/MenuExamples.java#menu -->
```java
MenuService menus = ctx.sentrix().menus();
Menu menu = menus.create(Component.text("Actions for " + target.getName()), 3);   // 1 to 6 rows
menu.set(11, menus.icon(Material.ENDER_EYE, Component.text("Watch", NamedTextColor.AQUA), List.of()),
        click -> click.player().performCommand("spectate " + target.getName()));
menu.set(15, menus.icon(Material.CHEST, Component.text("Inventory"),
                List.of(Component.text("Right click: ender chest", NamedTextColor.GRAY))),
        click -> click.player().performCommand(
                (click.type() == ClickType.RIGHT ? "endersee " : "invsee ") + target.getName()));
menu.fill(menus.icon(Material.BLACK_STAINED_GLASS_PANE, Component.empty(), List.of()));
menu.onClose(p -> p.sendMessage("Closed"));   // not called when switching to another Sentrix menu
menu.open(viewer);
```

| Call | Notes |
|---|---|
| `create(title, rows)` | 1 to 6 rows, otherwise `IllegalArgumentException` |
| `set(slot, item, handler)` | `handler` may be `null`; `item` `null` clears the slot |
| `set(slot, item)` | decoration, no handler |
| `fill(item)` | puts a copy of `item` into every empty slot; call it after the real items |
| `onClose(consumer)` | runs when the viewer closes the menu, not when another inventory is opened in its place |
| `open(player)` | shows it; one menu object can be open for several players |
| `inventory()` | the Bukkit inventory, for tests |

The handler gets a `MenuClick` with `player()`, `type()` (Bukkit `ClickType`: `LEFT`, `RIGHT`, `SHIFT_LEFT`, ...) and
`slot()`.

`menus.icon(material, name, lore)` builds an item with a name and lore that are not italic (Minecraft shows custom
names in italics otherwise).

## Paged list

For lists longer than one screen. The last row holds the buttons: previous page (slot 0 of the row, only when there
is one), close or back (middle), next page (last slot, only when there is one). The rows above hold the entries:
`(rows - 1) * 9` per page.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/MenuExamples.java#paged -->
```java
MenuService menus = ctx.sentrix().menus();
PagedMenu list = menus.paged(Component.text("Notes"), 6);   // 2 to 6 rows, last row = buttons
for (String name : names) {
    ItemStack icon = menus.icon(Material.PAPER, Component.text(name), List.of());
    list.add(icon, click -> click.player().sendMessage("You picked " + name));
}
list.onBack(() -> plain(ctx, viewer, viewer));   // middle button becomes "Back" instead of "Close"
list.open(viewer);                                // always starts at page 0
ctx.logger().info("page " + (list.page() + 1) + " of " + list.pages());
```

| Call | Notes |
|---|---|
| `paged(title, rows)` | 2 to 6 rows |
| `add(item, handler)` | adds an entry at the end |
| `clear()` | removes every entry and goes back to page 0 |
| `onBack(runnable)` | the middle button becomes "Back" and runs the action; `null` makes it "Close" again |
| `page()`, `pages()` | current page (from 0) and page count (at least 1) |
| `showPage(n)` | shows page `n`, values out of range are clamped |
| `open(player)` | always opens page 0 |

The button texts come from the core `messages.yml` (`gui.previous`, `gui.next`, `gui.close`, `gui.back`, `gui.page`),
so server owners can change or translate them.

## Confirm dialog

A 3-row yes/no menu: confirm button (lime concrete) on the left, the question in the middle (paper with your title as
name and `prompt` as lore), cancel button (red concrete) on the right.

<!-- snippet: docs/snippets/src/main/java/dev/example/snippets/MenuExamples.java#confirm -->
```java
ctx.sentrix().menus().confirm(viewer, new ConfirmDialog(
        Component.text("Clear notes of " + targetName + "?"),
        List.of(Component.text("This cannot be undone.", NamedTextColor.GRAY)),
        Component.text("Clear", NamedTextColor.GREEN),
        Component.text("Keep", NamedTextColor.RED),
        who -> who.sendMessage("Cleared."),     // after the dialog closed
        who -> who.sendMessage("Kept.")));      // cancel button or closing the dialog; may be null
```

- `onConfirm` runs after the dialog was closed, when the viewer clicked confirm.
- `onCancel` runs when the viewer clicked cancel or closed the dialog any other way (Escape). It may be `null`.
- At most one of the two runs. Neither runs if a plugin opens another inventory in place of the dialog.

The hello module's [`PlayerListMenu`](../examples/hello-module/src/main/java/dev/example/hello/PlayerListMenu.java)
lists online players as heads in a paged menu and asks with a confirm dialog before it files a report.
