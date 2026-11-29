package dev.toprak.sentrix.api.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * A menu that shows a long list over several pages. The last row holds previous / close (or back) / next
 * buttons; the rows above hold the entries.
 */
public interface PagedMenu {

    /**
     * Adds an entry.
     *
     * @param item    icon
     * @param handler click handler, may be {@code null}
     * @return this
     */
    PagedMenu add(ItemStack item, MenuClickHandler handler);

    /** @return this, after removing every entry and going back to page 0 */
    PagedMenu clear();

    /**
     * Makes the middle button a "back" button that runs the given action instead of closing the menu.
     *
     * @param back the action, {@code null} to restore the close button
     * @return this
     */
    PagedMenu onBack(Runnable back);

    /** @return zero based index of the shown page */
    int page();

    /** @return number of pages, at least 1 */
    int pages();

    /**
     * Shows another page. Out of range values are clamped.
     *
     * @param page zero based page
     */
    void showPage(int page);

    /**
     * @param player who should see the menu (page 0)
     */
    void open(Player player);

    /** @return the underlying inventory, for tests and advanced use */
    Inventory inventory();
}
