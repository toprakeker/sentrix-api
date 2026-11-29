package dev.toprak.sentrix.api.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

/**
 * A chest menu. Items cannot be taken out; clicks are routed to handlers. Create one with
 * {@link MenuService#create}.
 */
public interface Menu {

    /** @return number of slots */
    int size();

    /**
     * Puts an item with a click handler into a slot.
     *
     * @param slot    slot index
     * @param item    the item, {@code null} to clear the slot
     * @param handler called when the slot is clicked, may be {@code null}
     * @return this
     */
    Menu set(int slot, ItemStack item, MenuClickHandler handler);

    /**
     * Puts a decorative item into a slot.
     *
     * @param slot slot index
     * @param item the item
     * @return this
     */
    default Menu set(int slot, ItemStack item) {
        return set(slot, item, null);
    }

    /**
     * Fills every empty slot.
     *
     * @param item filler
     * @return this
     */
    Menu fill(ItemStack item);

    /**
     * Sets a callback for when a viewer closes the menu. It is not called when the viewer is switched to
     * another menu.
     *
     * @param onClose receives the viewer
     * @return this
     */
    Menu onClose(Consumer<Player> onClose);

    /**
     * @param player who should see the menu
     */
    void open(Player player);

    /** @return the underlying inventory, for tests and advanced use */
    Inventory inventory();
}
