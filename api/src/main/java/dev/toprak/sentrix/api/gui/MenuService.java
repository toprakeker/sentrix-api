package dev.toprak.sentrix.api.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Factory for chest menus: plain menus, paged lists and confirm dialogs. */
public interface MenuService {

    /**
     * Creates an empty menu.
     *
     * @param title inventory title
     * @param rows  1 to 6
     * @return the menu
     */
    Menu create(Component title, int rows);

    /**
     * Creates a paged list menu.
     *
     * @param title inventory title
     * @param rows  2 to 6, the last row is used for navigation
     * @return the menu
     */
    PagedMenu paged(Component title, int rows);

    /**
     * Opens a confirm dialog for a player.
     *
     * @param viewer who must confirm
     * @param dialog what to ask
     */
    void confirm(Player viewer, ConfirmDialog dialog);

    /**
     * Builds an icon with a non-italic name and lore.
     *
     * @param material item type
     * @param name     display name
     * @param lore     lore lines
     * @return the item
     */
    default ItemStack icon(Material material, Component name, List<Component> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(name.decoration(TextDecoration.ITALIC, false));
            meta.lore(lore.stream().map(l -> l.decoration(TextDecoration.ITALIC, false)).toList());
            item.setItemMeta(meta);
        }
        return item;
    }
}
