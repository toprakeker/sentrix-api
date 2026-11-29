package dev.example.hello;

import dev.toprak.sentrix.api.gui.ConfirmDialog;
import dev.toprak.sentrix.api.gui.MenuService;
import dev.toprak.sentrix.api.gui.PagedMenu;
import dev.toprak.sentrix.api.message.Messages;
import dev.toprak.sentrix.api.suspicion.SuspicionService;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** {@code /hello list}: online players in a paged menu; clicking one asks for confirmation, then files a report. */
final class PlayerListMenu {

    private final MenuService menus;
    private final SuspicionService suspicion;
    private final Messages messages;
    private final Reports reports;
    private final int rows;

    PlayerListMenu(MenuService menus, SuspicionService suspicion, Messages messages, Reports reports, int rows) {
        this.menus = menus;
        this.suspicion = suspicion;
        this.messages = messages;
        this.reports = reports;
        this.rows = rows;
    }

    void open(Player viewer) {
        PagedMenu menu = menus.paged(messages.render("menu.title"), rows);
        for (Player target : Bukkit.getOnlinePlayers()) {
            String score = String.format(Locale.ROOT, "%.1f", suspicion.score(target.getUniqueId()));
            ItemStack head = menus.icon(Material.PLAYER_HEAD, Component.text(target.getName()), List.of(
                    messages.render("menu.score", Messages.placeholders("score", score)),
                    messages.render("menu.click")));
            if (head.getItemMeta() instanceof SkullMeta skull) {
                skull.setOwningPlayer(target);
                head.setItemMeta(skull);
            }
            UUID id = target.getUniqueId();
            String name = target.getName();
            menu.add(head, click -> confirm(click.player(), id, name));
        }
        menu.open(viewer);
    }

    private void confirm(Player viewer, UUID targetId, String targetName) {
        var ph = Messages.placeholders("player", targetName);
        menus.confirm(viewer, new ConfirmDialog(
                messages.render("menu.confirm-title", ph),
                List.of(messages.render("menu.confirm-prompt", ph)),
                messages.render("menu.confirm"),
                messages.render("menu.cancel"),
                // runs after the dialog closed
                who -> HelloCommand.tell(who, targetName,
                        reports.file(who.getUniqueId(), who.getName(), targetId, targetName, "reported from /hello list"),
                        messages),
                who -> messages.send(who, "menu.cancelled")));
    }
}
