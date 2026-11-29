package dev.toprak.sentrix.api.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

/**
 * A click inside a Sentrix menu.
 *
 * @param player who clicked
 * @param type   click type (left, right, shift, ...)
 * @param slot   raw slot in the menu
 */
public record MenuClick(Player player, ClickType type, int slot) {
}
