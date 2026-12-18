package de.mkalb.etpetssim.simulations.core.view;

import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Spinner;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Window;
import javafx.util.Subscription;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Keyboard shortcuts that trigger buttons of a main view independent of the focused control.
 *
 * <p>The shortcuts are active while the main region belongs to a scene, so they are removed from a reused scene when
 * its root is replaced. A shortcut does the same as a click on its button: it first commits the text of a focused
 * spinner and does nothing while the button is disabled. Holding a key down triggers its button only once. A key
 * pressed together with a modifier key is not a shortcut.
 *
 * <p>The methods must be called on the JavaFX Application Thread.
 */
final class SimulationShortcuts {

    private final Map<KeyCode, Supplier<@Nullable Button>> buttonSuppliers;
    private final Set<KeyCode> heldKeys = EnumSet.noneOf(KeyCode.class);
    private Subscription regionSubscription = Subscription.EMPTY;
    private Subscription sceneSubscription = Subscription.EMPTY;

    /**
     * Creates inactive shortcuts for the given buttons.
     *
     * @param buttonSuppliers the button of each key; a supplier is called on each key press and returns {@code null}
     *                        while there is no button
     */
    SimulationShortcuts(Map<KeyCode, Supplier<@Nullable Button>> buttonSuppliers) {
        this.buttonSuppliers = Map.copyOf(buttonSuppliers);
    }

    private static void commitFocusedSpinner(Scene scene) {
        for (Node node = scene.getFocusOwner(); node != null; node = node.getParent()) {
            if (node instanceof Spinner<?> spinner) {
                spinner.commitValue();
                // Shows the committed value, because an unchanged value does not update the editor text
                spinner.cancelEdit();
                return;
            }
        }
    }

    private static boolean isModifierDown(KeyEvent event) {
        return event.isShiftDown() || event.isControlDown() || event.isAltDown() || event.isMetaDown();
    }

    /**
     * Activates the shortcuts in the current and each later scene of the given region; a later registration replaces
     * the previous one.
     *
     * @param mainRegion the main region that contains the buttons
     */
    void register(Region mainRegion) {
        unregister();
        regionSubscription = mainRegion.sceneProperty().subscribe(this::handleSceneChanged);
    }

    /**
     * Removes the shortcuts from the region and its scene.
     */
    void unregister() {
        regionSubscription.unsubscribe();
        regionSubscription = Subscription.EMPTY;
        handleSceneChanged(null);
    }

    private void handleSceneChanged(@Nullable Scene scene) {
        sceneSubscription.unsubscribe();
        sceneSubscription = (scene == null) ? Subscription.EMPTY : createSceneSubscription(scene);
    }

    private Subscription createSceneSubscription(Scene scene) {
        // A filter, because a focused control may consume the key
        EventHandler<KeyEvent> keyFilter = event -> handleKeyEvent(scene, event);
        scene.addEventFilter(KeyEvent.ANY, keyFilter);
        // A window without focus (e.g., behind a file dialog) does not receive the release of a held key
        Subscription focusSubscription = scene.windowProperty()
                .flatMap(Window::focusedProperty)
                .subscribe(_ -> heldKeys.clear());
        return focusSubscription.and(() -> scene.removeEventFilter(KeyEvent.ANY, keyFilter));
    }

    private void handleKeyEvent(Scene scene, KeyEvent event) {
        KeyCode keyCode = event.getCode();
        if (event.getEventType() == KeyEvent.KEY_RELEASED) {
            heldKeys.remove(keyCode);
            return;
        }
        Supplier<@Nullable Button> buttonSupplier = buttonSuppliers.get(keyCode);
        if ((event.getEventType() != KeyEvent.KEY_PRESSED) || (buttonSupplier == null)) {
            return;
        }
        // Also records a key with a modifier, because the modifier may be released while the key is still held
        boolean newlyPressed = heldKeys.add(keyCode);
        if (isModifierDown(event)) {
            return;
        }
        event.consume();
        if (newlyPressed) {
            Button button = buttonSupplier.get();
            if ((button != null) && !button.isDisabled()) {
                commitFocusedSpinner(scene);
                button.fire();
            }
        }
    }

}
