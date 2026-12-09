package de.mkalb.etpetssim.simulations.conway.view;

import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetSquare;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class ConwayConfigViewTest {

    @BeforeAll
    static void setUpBeforeAll() {
        FXTestSupport.ensureStarted();
    }

    private static ListView<?> createPopupList(AtomicInteger confirmationCount) {
        ComboBox<ConwayRulePresetSquare> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(ConwayRulePresetSquare.EMPTY, ConwayRulePresetSquare.HIGHLIFE);
        var skin = new ComboBoxListViewSkin<>(comboBox);
        ConwayConfigView.registerPresetConfirmationHandlers(skin, confirmationCount::incrementAndGet);
        ListView<?> listView = (ListView<?>) skin.getPopupContent();
        new Scene(new StackPane(listView), 200, 200);
        listView.applyCss();
        listView.resize(200, 200);
        listView.layout();
        return listView;
    }

    private static ListCell<?> findListCell(ListView<?> listView, boolean empty) {
        return listView.lookupAll(".list-cell").stream()
                .map(ListCell.class::cast)
                .filter(cell -> cell.isEmpty() == empty)
                .findFirst()
                .orElseThrow();
    }

    private static void fireMouseReleased(Node target) {
        Event.fireEvent(target, new MouseEvent(MouseEvent.MOUSE_RELEASED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false, false, false, false, false, false, true, null));
    }

    private static void fireKeyPressed(Node target, KeyCode keyCode) {
        Event.fireEvent(target, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, false, false, false, false));
    }

    private static int countConfirmations(Consumer<ListView<?>> action) {
        AtomicInteger confirmationCount = new AtomicInteger();
        FXTestSupport.runAndWait(() -> action.accept(createPopupList(confirmationCount)));
        return confirmationCount.get();
    }

    @Test
    void testRegisterPresetConfirmationHandlersConfirmsReleaseOnFilledCell() {
        assertEquals(1, countConfirmations(listView -> fireMouseReleased(findListCell(listView, false))));
    }

    @Test
    void testRegisterPresetConfirmationHandlersIgnoresReleaseOnEmptyCell() {
        assertEquals(0, countConfirmations(listView -> fireMouseReleased(findListCell(listView, true))));
    }

    @Test
    void testRegisterPresetConfirmationHandlersIgnoresReleaseOutsideCells() {
        assertEquals(0, countConfirmations(ConwayConfigViewTest::fireMouseReleased));
    }

    @Test
    void testRegisterPresetConfirmationHandlersConfirmsEnterKey() {
        assertEquals(1, countConfirmations(listView -> fireKeyPressed(listView, KeyCode.ENTER)));
    }

    @ParameterizedTest
    @EnumSource(value = KeyCode.class, names = {"SPACE", "ESCAPE", "DOWN"})
    void testRegisterPresetConfirmationHandlersIgnoresOtherKeys(KeyCode keyCode) {
        assertEquals(0, countConfirmations(listView -> fireKeyPressed(listView, keyCode)));
    }

}
