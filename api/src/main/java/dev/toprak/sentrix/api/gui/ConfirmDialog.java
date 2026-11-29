package dev.toprak.sentrix.api.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Consumer;

/**
 * Description of a yes/no dialog for {@link MenuService#confirm}.
 *
 * @param title        inventory title
 * @param prompt       lines shown on the centre item
 * @param confirmLabel text of the confirm button
 * @param cancelLabel  text of the cancel button
 * @param onConfirm    runs after the dialog closed when the viewer confirms
 * @param onCancel     runs after the dialog closed when the viewer cancels or closes it, may be {@code null}
 */
public record ConfirmDialog(Component title, List<Component> prompt, Component confirmLabel, Component cancelLabel,
                            Consumer<Player> onConfirm, Consumer<Player> onCancel) {
}
