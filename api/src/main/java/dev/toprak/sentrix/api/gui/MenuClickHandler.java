package dev.toprak.sentrix.api.gui;

/** Callback for a menu slot. Runs on the main thread; the click itself is always cancelled. */
@FunctionalInterface
public interface MenuClickHandler {

    /**
     * @param click the click
     */
    void onClick(MenuClick click);
}
