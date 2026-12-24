package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.InputIntegerProperty;
import javafx.event.Event;
import javafx.event.EventTarget;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class SimulationShortcutsTest {

    private static final KeyCode SHORTCUT = KeyCode.F5;
    private static final KeyCode SHORTCUT_WITHOUT_BUTTON = KeyCode.F2;
    private static final int INITIAL_VALUE = 10;
    private static final int TYPED_VALUE = 42;

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static void fireKey(EventTarget target, EventType<KeyEvent> eventType, KeyCode keyCode) {
        Event.fireEvent(target, new KeyEvent(eventType, "", "", keyCode, false, false, false, false));
    }

    private static void press(EventTarget target, KeyCode keyCode) {
        fireKey(target, KeyEvent.KEY_PRESSED, keyCode);
    }

    private static void release(EventTarget target, KeyCode keyCode) {
        fireKey(target, KeyEvent.KEY_RELEASED, keyCode);
    }

    @Test
    void testRegisterTriggersButtonWithoutFocusedControl() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();

            press(fixture.scene, SHORTCUT);

            assertEquals(List.of(INITIAL_VALUE), fixture.firedValues);
        });
    }

    @Test
    void testRegisterTriggersButtonForEachFocusedControl() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();
            List<Node> controls = List.of(fixture.spinner, new ComboBox<String>(), new Slider(), new Canvas());
            fixture.mainRegion.getChildren().addAll(controls.subList(1, controls.size()));
            fixture.mainRegion.applyCss();

            for (Node control : controls) {
                control.requestFocus();
                assertSame(control, fixture.scene.getFocusOwner());
                press(control, SHORTCUT);
                release(control, SHORTCUT);
            }

            assertEquals(controls.size(), fixture.firedValues.size());
        });
    }

    @Test
    void testRegisterCommitsFocusedSpinnerBeforeAction() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();
            fixture.spinner.requestFocus();
            fixture.spinner.getEditor().setText(String.valueOf(TYPED_VALUE));
            int valueBeforeShortcut = fixture.value.getValue();

            press(fixture.spinner, SHORTCUT);

            assertAll(
                    () -> assertEquals(INITIAL_VALUE, valueBeforeShortcut),
                    () -> assertEquals(List.of(TYPED_VALUE), fixture.firedValues)
            );
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "-", "010"})
    void testRegisterNormalizesSpinnerTextWhenValueIsUnchanged(String text) {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();
            fixture.spinner.requestFocus();
            fixture.spinner.getEditor().setText(text);

            press(fixture.spinner, SHORTCUT);

            assertAll(
                    () -> assertEquals(List.of(INITIAL_VALUE), fixture.firedValues),
                    () -> assertEquals(String.valueOf(INITIAL_VALUE), fixture.spinner.getEditor().getText())
            );
        });
    }

    @Test
    void testRegisterIgnoresDisabledButton() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();
            fixture.spinner.requestFocus();
            fixture.spinner.getEditor().setText(String.valueOf(TYPED_VALUE));
            fixture.button.setDisable(true);

            press(fixture.spinner, SHORTCUT);

            assertAll(
                    () -> assertTrue(fixture.firedValues.isEmpty()),
                    () -> assertEquals(INITIAL_VALUE, fixture.value.getValue())
            );
        });
    }

    @Test
    void testRegisterIgnoresMissingButtonAndOtherKeys() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();

            press(fixture.scene, SHORTCUT_WITHOUT_BUTTON);
            press(fixture.scene, KeyCode.F7);

            assertTrue(fixture.firedValues.isEmpty());
        });
    }

    @ParameterizedTest
    @CsvSource({
            "true, false, false, false",
            "false, true, false, false",
            "false, false, true, false",
            "false, false, false, true"
    })
    void testRegisterIgnoresKeyWithModifier(boolean shift, boolean control, boolean alt, boolean meta) {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();

            Event.fireEvent(fixture.scene,
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", SHORTCUT, shift, control, alt, meta));
            press(fixture.scene, SHORTCUT);
            int firedWhileHeld = fixture.firedValues.size();
            release(fixture.scene, SHORTCUT);
            press(fixture.scene, SHORTCUT);

            assertAll(
                    () -> assertEquals(0, firedWhileHeld),
                    () -> assertEquals(1, fixture.firedValues.size())
            );
        });
    }

    @Test
    void testRegisterTriggersButtonOnceForHeldKey() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();

            press(fixture.scene, SHORTCUT);
            press(fixture.scene, SHORTCUT);
            int firedWhileHeld = fixture.firedValues.size();
            release(fixture.scene, SHORTCUT);
            press(fixture.scene, SHORTCUT);

            assertAll(
                    () -> assertEquals(1, firedWhileHeld),
                    () -> assertEquals(2, fixture.firedValues.size())
            );
        });
    }

    @Test
    void testRegisterForgetsHeldKeyWhenWindowFocusChanges() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();
            Stage stage = new Stage();
            stage.setScene(fixture.scene);
            boolean focusedBeforeShow = stage.isFocused();
            press(fixture.scene, SHORTCUT);

            stage.show();
            stage.requestFocus();
            boolean focusedWhileShown = stage.isFocused();
            press(fixture.scene, SHORTCUT);
            stage.close();

            assertAll(
                    () -> assertFalse(focusedBeforeShow),
                    () -> assertTrue(focusedWhileShown),
                    () -> assertEquals(2, fixture.firedValues.size())
            );
        });
    }

    @Test
    void testRegisterFollowsRegionToOtherScene() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();
            fixture.scene.setRoot(new StackPane());
            press(fixture.scene, SHORTCUT);
            int firedAfterRootChange = fixture.firedValues.size();

            Scene otherScene = new Scene(new StackPane(fixture.mainRegion));
            press(otherScene, SHORTCUT);
            press(fixture.scene, SHORTCUT);

            assertAll(
                    () -> assertEquals(0, firedAfterRootChange),
                    () -> assertEquals(1, fixture.firedValues.size())
            );
        });
    }

    @Test
    void testUnregister() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = new Fixture();

            fixture.shortcuts.unregister();
            press(fixture.scene, SHORTCUT);
            Scene otherScene = new Scene(new StackPane(fixture.mainRegion));
            press(otherScene, SHORTCUT);

            assertTrue(fixture.firedValues.isEmpty());
        });
    }

    private static final class Fixture {

        private final InputIntegerProperty value = InputIntegerProperty.of(INITIAL_VALUE, 0, 100, 1);
        private final List<Integer> firedValues = new ArrayList<>();
        private final Button button = new Button();
        private final Spinner<Integer> spinner =
                FXComponentFactory.createLabeledIntSpinner(value, "label", "tooltip", "style").controlRegion();
        private final VBox mainRegion = new VBox(button, spinner);
        private final Scene scene = new Scene(new StackPane(mainRegion));
        private final SimulationShortcuts shortcuts = new SimulationShortcuts(Map.of(
                SHORTCUT, () -> button,
                SHORTCUT_WITHOUT_BUTTON, () -> null));

        private Fixture() {
            button.setOnAction(_ -> firedValues.add(value.getValue()));
            shortcuts.register(mainRegion);
        }

    }

}
