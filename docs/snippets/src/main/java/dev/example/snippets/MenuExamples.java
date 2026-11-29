package dev.example.snippets;

import dev.toprak.sentrix.api.gui.ConfirmDialog;
import dev.toprak.sentrix.api.gui.Menu;
import dev.toprak.sentrix.api.gui.MenuService;
import dev.toprak.sentrix.api.gui.PagedMenu;
import dev.toprak.sentrix.api.module.ModuleContext;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.List;

final class MenuExamples {

    private MenuExamples() {
    }

    static void plain(ModuleContext ctx, Player viewer, Player target) {
        // region:menu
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
        // endregion:menu
    }

    static void paged(ModuleContext ctx, Player viewer, List<String> names) {
        // region:paged
        MenuService menus = ctx.sentrix().menus();
        PagedMenu list = menus.paged(Component.text("Notes"), 6);   // 2 to 6 rows, last row = buttons
        for (String name : names) {
            ItemStack icon = menus.icon(Material.PAPER, Component.text(name), List.of());
            list.add(icon, click -> click.player().sendMessage("You picked " + name));
        }
        list.onBack(() -> plain(ctx, viewer, viewer));   // middle button becomes "Back" instead of "Close"
        list.open(viewer);                                // always starts at page 0
        ctx.logger().info("page " + (list.page() + 1) + " of " + list.pages());
        // endregion:paged
    }

    static void confirm(ModuleContext ctx, Player viewer, String targetName) {
        // region:confirm
        ctx.sentrix().menus().confirm(viewer, new ConfirmDialog(
                Component.text("Clear notes of " + targetName + "?"),
                List.of(Component.text("This cannot be undone.", NamedTextColor.GRAY)),
                Component.text("Clear", NamedTextColor.GREEN),
                Component.text("Keep", NamedTextColor.RED),
                who -> who.sendMessage("Cleared."),     // after the dialog closed
                who -> who.sendMessage("Kept.")));      // cancel button or closing the dialog; may be null
        // endregion:confirm
    }
}
