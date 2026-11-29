package dev.example.snippets;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

final class CompatExamples {

    private CompatExamples() {
    }

    // region:method-guard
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
    // endregion:method-guard

    static Material heavyCore() {
        // region:enum-guard
        // Constants added after 1.20.1 do not exist at compile time: look them up by name.
        Material heavyCore = Material.matchMaterial("HEAVY_CORE");   // null before 1.21
        return heavyCore != null ? heavyCore : Material.STONE;
        // endregion:enum-guard
    }

    // region:inventory-view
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
    // endregion:inventory-view
}
