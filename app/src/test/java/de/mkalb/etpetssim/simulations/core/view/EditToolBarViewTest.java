package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.simulations.core.shared.NoUserActionContext;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class EditToolBarViewTest {

    private static final String TOOL_ID_CELL = "test.cell";
    private static final String TOOL_ID_GLOBAL = "test.global";
    private static final String TOOL_ID_OTHER_CELL = "test.otherCell";
    private static final String TOOL_ID_UNKNOWN = "test.unknown";
    private static final String LABEL_KEY_CELL = "conway.toolbar.togglecell";
    private static final String TOOLTIP_KEY_CELL = "conway.toolbar.togglecell.tooltip";
    private static final String LABEL_KEY_GLOBAL = "conway.toolbar.cleargrid";
    private static final String TOOLTIP_KEY_GLOBAL = "conway.toolbar.cleargrid.tooltip";
    private static final double TOOLBAR_HEIGHT = 36.0d;

    private static final SimulationUserActionDescriptor<NoUserActionContext> CELL_DESCRIPTOR =
            new SimulationUserActionDescriptor<>(TOOL_ID_CELL, NoUserActionContext.NO_CONTEXT,
                    SimulationUserActionScope.SELECTED_CELL, LABEL_KEY_CELL, TOOLTIP_KEY_CELL);
    private static final SimulationUserActionDescriptor<NoUserActionContext> GLOBAL_DESCRIPTOR =
            new SimulationUserActionDescriptor<>(TOOL_ID_GLOBAL, NoUserActionContext.NO_CONTEXT,
                    SimulationUserActionScope.GLOBAL, LABEL_KEY_GLOBAL, TOOLTIP_KEY_GLOBAL);

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static List<Node> toolbarNodes(EditToolBarView<NoUserActionContext> view) {
        List<Node> nodes = new ArrayList<>();
        Button editModeButton = view.editModeButton();
        if (editModeButton != null) {
            nodes.add(editModeButton);
        }
        nodes.addAll(assertInstanceOf(HBox.class, toolsScrollPane(view).scrollPane().getContent()).getChildren());
        return nodes;
    }

    private static ArrowScrollPane toolsScrollPane(EditToolBarView<NoUserActionContext> view) {
        return assertInstanceOf(ArrowScrollPane.class,
                assertInstanceOf(HBox.class, view.getNode()).getChildren().getLast());
    }

    private static Fixture createRebuiltFixture(Node optionPanel) {
        var fixture = new Fixture(new EditToolBarView<>(), new SimpleBooleanProperty(false),
                new SimpleObjectProperty<>(SimulationUserActionDescriptor.SELECT_TOOL_ID),
                new SimpleObjectProperty<>(SimulationState.PAUSED), new ArrayList<>());
        fixture.rebuild(List.of(CELL_DESCRIPTOR, GLOBAL_DESCRIPTOR), optionPanel);
        return fixture;
    }

    private static Fixture createFixtureWithHiddenTool() {
        Fixture fixture = createRebuiltFixture(new Label());
        fixture.rebuild(List.of(CELL_DESCRIPTOR, createDescriptor(TOOL_ID_OTHER_CELL,
                SimulationUserActionScope.SELECTED_CELL, new SimpleBooleanProperty(true))), new Label());
        Scene scene = new Scene(new StackPane(fixture.view().getNode()), 300.0d, 100.0d);
        scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
        fixture.editMode().set(true);
        fixture.layout();
        return fixture;
    }

    private static SimulationUserActionDescriptor<NoUserActionContext> createDescriptor(
            String toolId, SimulationUserActionScope scope, ObservableBooleanValue available) {
        return new SimulationUserActionDescriptor<>(toolId, scope, LABEL_KEY_CELL, TOOLTIP_KEY_CELL,
                () -> Optional.of(NoUserActionContext.NO_CONTEXT), available);
    }

    private static List<String> editModeButtonTexts(Button button) {
        return List.of(button.getText(), button.getTooltip().getText(), button.getAccessibleText());
    }

    private static void assertTooltip(String expectedTooltipKey, ButtonBase button) {
        assertEquals(AppLocalization.getText(expectedTooltipKey), button.getTooltip().getText());
    }

    @Test
    void testConstructor() {
        FXTestSupport.runAndWait(() -> {
            var view = new EditToolBarView<NoUserActionContext>();

            assertAll(
                    () -> assertFalse(view.getNode().isVisible()),
                    () -> assertFalse(view.getNode().isManaged()),
                    () -> assertTrue(view.getNode().isDisabled()),
                    () -> assertTrue(toolbarNodes(view).isEmpty())
            );
        });
    }

    @Test
    void testRegisterCleanup() {
        FXTestSupport.runAndWait(() -> {
            var view = new EditToolBarView<NoUserActionContext>();
            AtomicInteger cleanupCount = new AtomicInteger();
            view.registerCleanup(cleanupCount::incrementAndGet);

            view.clear();
            view.clear();

            assertEquals(1, cleanupCount.get());
        });
    }

    @Test
    void testRegisterCleanupContinuesAfterFailingAction() {
        FXTestSupport.runAndWait(() -> {
            var view = new EditToolBarView<NoUserActionContext>();
            AtomicInteger cleanupCount = new AtomicInteger();
            view.registerCleanup(() -> {
                throw new IllegalStateException("Test cleanup failure");
            });
            view.registerCleanup(cleanupCount::incrementAndGet);

            view.clear();

            assertEquals(1, cleanupCount.get());
        });
    }

    @Test
    void testClear() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            ToggleButton cellButton = fixture.toggleButton(2);

            fixture.view().clear();
            fixture.selectedToolId().set(TOOL_ID_CELL);

            assertAll(
                    () -> assertFalse(fixture.view().getNode().isVisible()),
                    () -> assertFalse(fixture.view().getNode().isManaged()),
                    () -> assertTrue(fixture.view().getNode().isDisabled()),
                    () -> assertTrue(toolbarNodes(fixture.view()).isEmpty()),
                    () -> assertFalse(cellButton.isSelected(), "listener of the selected tool id must be removed")
            );
        });
    }

    @Test
    void testClearRemovesAvailabilityListener() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            BooleanProperty available = new SimpleBooleanProperty(true);
            fixture.rebuild(List.of(
                    createDescriptor(TOOL_ID_CELL, SimulationUserActionScope.SELECTED_CELL, available)), new Label());
            fixture.selectedToolId().set(TOOL_ID_CELL);

            fixture.view().clear();
            available.set(false);

            assertEquals(TOOL_ID_CELL, fixture.selectedToolId().get());
        });
    }

    @Test
    void testRebuild() {
        FXTestSupport.runAndWait(() -> {
            Label optionPanel = new Label();
            Fixture fixture = createRebuiltFixture(optionPanel);
            List<Node> nodes = toolbarNodes(fixture.view());

            assertAll(
                    () -> assertEquals(5, nodes.size()),
                    () -> assertSame(fixture.view().editModeButton(), nodes.getFirst()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.SIMULATION_TOOLBAR_SELECT),
                            fixture.toggleButton(1).getText()),
                    () -> assertTooltip(SimulationLocalizationKeys.SIMULATION_TOOLBAR_SELECT_TOOLTIP,
                            fixture.toggleButton(1)),
                    () -> assertEquals(AppLocalization.getText(LABEL_KEY_CELL), fixture.toggleButton(2).getText()),
                    () -> assertTooltip(TOOLTIP_KEY_CELL, fixture.toggleButton(2)),
                    () -> assertEquals(AppLocalization.getText(LABEL_KEY_GLOBAL), fixture.button(3).getText()),
                    () -> assertTooltip(TOOLTIP_KEY_GLOBAL, fixture.button(3)),
                    () -> assertSame(optionPanel, nodes.get(4)),
                    () -> assertSame(fixture.toggleButton(1).getToggleGroup(), fixture.toggleButton(2).getToggleGroup()),
                    () -> assertTrue(fixture.view().getNode().isVisible()),
                    () -> assertTrue(fixture.view().getNode().isManaged())
            );
        });
    }

    @Test
    void testRebuildIgnoresEmptyDescriptors() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());

            fixture.rebuild(List.of(), new Label());

            assertAll(
                    () -> assertFalse(fixture.view().getNode().isVisible()),
                    () -> assertTrue(toolbarNodes(fixture.view()).isEmpty())
            );
        });
    }

    @Test
    void testRebuildOmitsMissingOptionPanel() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());

            fixture.rebuild(List.of(CELL_DESCRIPTOR, GLOBAL_DESCRIPTOR), null);

            assertEquals(4, toolbarNodes(fixture.view()).size());
        });
    }

    @Test
    void testRebuildRunsCleanupOfPreviousToolbar() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            AtomicInteger cleanupCount = new AtomicInteger();
            fixture.view().registerCleanup(cleanupCount::incrementAndGet);

            fixture.rebuild(List.of(CELL_DESCRIPTOR), new Label());

            assertAll(
                    () -> assertEquals(1, cleanupCount.get()),
                    () -> assertEquals(4, toolbarNodes(fixture.view()).size())
            );
        });
    }

    @Test
    void testRebuildBindsDisabledToPausedState() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            boolean disabledWhenPaused = fixture.view().getNode().isDisabled();

            fixture.simulationState().set(SimulationState.RUNNING_TIMED);

            assertAll(
                    () -> assertFalse(disabledWhenPaused),
                    () -> assertTrue(fixture.view().getNode().isDisabled())
            );
        });
    }

    @Test
    void testRebuildBindsVisibilityToEditMode() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            List<Node> nodes = toolbarNodes(fixture.view());
            List<Boolean> visibleBeforeEdit = nodes.stream().map(Node::isVisible).toList();

            fixture.button(0).fire();

            assertAll(
                    () -> assertEquals(List.of(true, false, false, false, false), visibleBeforeEdit),
                    () -> assertTrue(fixture.editMode().get()),
                    () -> assertEquals(List.of(true, true, true, true, true),
                            nodes.stream().map(Node::isVisible).toList()),
                    () -> assertEquals(List.of(true, true, true, true, true),
                            nodes.stream().map(Node::isManaged).toList())
            );
        });
    }

    @Test
    void testRebuildHidesUnavailableActions() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            BooleanProperty available = new SimpleBooleanProperty(false);
            fixture.rebuild(List.of(
                    createDescriptor(TOOL_ID_CELL, SimulationUserActionScope.SELECTED_CELL, available),
                    createDescriptor(TOOL_ID_GLOBAL, SimulationUserActionScope.GLOBAL, available)), new Label());
            List<Node> nodes = toolbarNodes(fixture.view());

            fixture.editMode().set(true);
            List<Boolean> visibleWhenUnavailable = nodes.stream().map(Node::isVisible).toList();
            List<Boolean> managedWhenUnavailable = nodes.stream().map(Node::isManaged).toList();
            available.set(true);
            List<Boolean> visibleWhenAvailable = nodes.stream().map(Node::isVisible).toList();
            fixture.editMode().set(false);

            assertAll(
                    () -> assertEquals(List.of(true, true, false, false, true), visibleWhenUnavailable),
                    () -> assertEquals(List.of(true, true, false, false, true), managedWhenUnavailable),
                    () -> assertEquals(List.of(true, true, true, true, true), visibleWhenAvailable),
                    () -> assertEquals(List.of(true, false, false, false, false),
                            nodes.stream().map(Node::isVisible).toList())
            );
        });
    }

    @Test
    void testRebuildResetsSelectedToolWhenItBecomesUnavailable() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            BooleanProperty available = new SimpleBooleanProperty(true);
            fixture.rebuild(List.of(
                    createDescriptor(TOOL_ID_CELL, SimulationUserActionScope.SELECTED_CELL, available)), new Label());
            fixture.toggleButton(2).fire();
            String toolIdWhenAvailable = fixture.selectedToolId().get();

            available.set(false);

            assertAll(
                    () -> assertEquals(TOOL_ID_CELL, toolIdWhenAvailable),
                    () -> assertEquals(SimulationUserActionDescriptor.SELECT_TOOL_ID, fixture.selectedToolId().get()),
                    () -> assertTrue(fixture.toggleButton(1).isSelected()),
                    () -> assertFalse(fixture.toggleButton(2).isSelected())
            );
        });
    }

    @Test
    void testRebuildKeepsSelectedToolWhenOtherToolBecomesUnavailable() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            BooleanProperty available = new SimpleBooleanProperty(true);
            fixture.rebuild(List.of(CELL_DESCRIPTOR,
                            createDescriptor(TOOL_ID_OTHER_CELL, SimulationUserActionScope.SELECTED_CELL, available)),
                    new Label());
            fixture.toggleButton(2).fire();

            available.set(false);

            assertAll(
                    () -> assertEquals(TOOL_ID_CELL, fixture.selectedToolId().get()),
                    () -> assertTrue(fixture.toggleButton(2).isSelected())
            );
        });
    }

    @Test
    void testRebuildResetsSelectedToolThatIsAlreadyUnavailable() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            fixture.selectedToolId().set(TOOL_ID_CELL);

            fixture.rebuild(List.of(createDescriptor(TOOL_ID_CELL, SimulationUserActionScope.SELECTED_CELL,
                    new SimpleBooleanProperty(false))), new Label());

            assertAll(
                    () -> assertEquals(SimulationUserActionDescriptor.SELECT_TOOL_ID, fixture.selectedToolId().get()),
                    () -> assertTrue(fixture.toggleButton(1).isSelected())
            );
        });
    }

    @Test
    void testRebuildSelectsToggleOfSelectedToolId() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            boolean selectSelectedInitially = fixture.toggleButton(1).isSelected();

            fixture.selectedToolId().set(TOOL_ID_CELL);
            boolean cellSelectedForCellTool = fixture.toggleButton(2).isSelected();
            fixture.selectedToolId().set(TOOL_ID_UNKNOWN);

            assertAll(
                    () -> assertTrue(selectSelectedInitially),
                    () -> assertTrue(cellSelectedForCellTool),
                    () -> assertTrue(fixture.toggleButton(1).isSelected()),
                    () -> assertEquals(SimulationUserActionDescriptor.SELECT_TOOL_ID, fixture.selectedToolId().get())
            );
        });
    }

    @Test
    void testRebuildUpdatesSelectedToolIdFromToggle() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());

            fixture.toggleButton(2).fire();
            String toolIdAfterCellToggle = fixture.selectedToolId().get();
            fixture.toggleButton(1).fire();

            assertAll(
                    () -> assertEquals(TOOL_ID_CELL, toolIdAfterCellToggle),
                    () -> assertEquals(SimulationUserActionDescriptor.SELECT_TOOL_ID, fixture.selectedToolId().get())
            );
        });
    }

    @Test
    void testRebuildKeepsHeightInEditMode() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            Scene scene = new Scene(new StackPane(fixture.view().getNode()), 200.0d, 100.0d);
            scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
            fixture.layout();
            double heightBeforeEdit = fixture.computePrefHeight();

            fixture.editMode().set(true);
            fixture.layout();
            double heightInEditMode = fixture.computePrefHeight();
            ArrowScrollPane toolsScrollPane = toolsScrollPane(fixture.view());
            double overlap = toolsScrollPane.scrollPane().getHeight() - toolsScrollPane.getHeight();
            fixture.editMode().set(false);
            fixture.simulationState().set(SimulationState.RUNNING_TIMED);
            fixture.layout();

            assertAll(
                    () -> assertEquals(TOOLBAR_HEIGHT, heightBeforeEdit, 0.0d),
                    () -> assertEquals(TOOLBAR_HEIGHT, heightInEditMode, 0.0d),
                    () -> assertEquals(0.0d, overlap, 0.0d),
                    () -> assertEquals(TOOLBAR_HEIGHT, fixture.computePrefHeight(), 0.0d)
            );
        });
    }

    @Test
    void testRebuildScrollsToToolSelectedWithArrowKey() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixtureWithHiddenTool();
            fixture.toggleButton(2).requestFocus();
            boolean visibleBefore = fixture.isToolCompletelyVisible(3);

            Event.fireEvent(fixture.toggleButton(2), new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.RIGHT,
                    false, false, false, false));

            assertAll(
                    () -> assertFalse(visibleBefore),
                    () -> assertEquals(TOOL_ID_OTHER_CELL, fixture.selectedToolId().get()),
                    () -> assertTrue(fixture.isToolCompletelyVisible(3))
            );
        });
    }

    @Test
    void testRebuildScrollsToSelectedToolWithoutFocus() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixtureWithHiddenTool();
            fixture.toggleButton(1).requestFocus();
            boolean visibleBefore = fixture.isToolCompletelyVisible(3);

            fixture.selectedToolId().set(TOOL_ID_OTHER_CELL);

            assertAll(
                    () -> assertFalse(visibleBefore),
                    () -> assertSame(fixture.toggleButton(1), fixture.view().getNode().getScene().getFocusOwner()),
                    () -> assertTrue(fixture.isToolCompletelyVisible(3))
            );
        });
    }

    @Test
    void testRebuildForwardsGlobalAction() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());

            fixture.button(3).fire();

            assertEquals(List.of(GLOBAL_DESCRIPTOR), fixture.globalActions());
        });
    }

    @Test
    void testEditModeButton() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            Button buttonAfterRebuild = fixture.view().editModeButton();
            Button expectedButton = fixture.button(0);

            fixture.view().clear();

            assertAll(
                    () -> assertSame(expectedButton, buttonAfterRebuild),
                    () -> assertNull(fixture.view().editModeButton())
            );
        });
    }

    @Test
    void testCreateEditModeButtonDescribesNextAction() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            Button button = fixture.button(0);
            String showText = AppLocalization.getText(SimulationLocalizationKeys.SIMULATION_TOOLBAR_EDIT_SHOW_TOOLTIP);
            String hideText = AppLocalization.getText(SimulationLocalizationKeys.SIMULATION_TOOLBAR_EDIT_HIDE_TOOLTIP);

            List<String> textsBeforeEdit = editModeButtonTexts(button);
            fixture.editMode().set(true);
            List<String> textsInEditMode = editModeButtonTexts(button);
            fixture.editMode().set(false);

            assertAll(
                    () -> assertEquals(List.of("▸", showText, showText), textsBeforeEdit),
                    () -> assertEquals(List.of("◂", hideText, hideText), textsInEditMode),
                    () -> assertEquals(List.of("▸", showText, showText), editModeButtonTexts(button))
            );
        });
    }

    @Test
    void testToggleEditModeSelectsSelectToolWhenSwitchedOff() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createRebuiltFixture(new Label());
            fixture.button(0).fire();
            fixture.toggleButton(2).fire();
            String toolIdInEditMode = fixture.selectedToolId().get();

            fixture.button(0).fire();

            assertAll(
                    () -> assertEquals(TOOL_ID_CELL, toolIdInEditMode),
                    () -> assertFalse(fixture.editMode().get()),
                    () -> assertEquals(SimulationUserActionDescriptor.SELECT_TOOL_ID, fixture.selectedToolId().get()),
                    () -> assertTrue(fixture.toggleButton(1).isSelected())
            );
        });
    }

    private record Fixture(
            EditToolBarView<NoUserActionContext> view,
            BooleanProperty editMode,
            ObjectProperty<String> selectedToolId,
            ObjectProperty<SimulationState> simulationState,
            List<SimulationUserActionDescriptor<NoUserActionContext>> globalActions) {

        void rebuild(List<SimulationUserActionDescriptor<NoUserActionContext>> descriptors, Node optionPanel) {
            view.rebuild(descriptors, editMode, selectedToolId, simulationState, _ -> optionPanel,
                    globalActions::add);
        }

        void layout() {
            Parent root = view.getNode().getScene().getRoot();
            root.applyCss();
            root.layout();
        }

        double computePrefHeight() {
            return view.getNode().prefHeight(-1);
        }

        boolean isToolCompletelyVisible(int index) {
            ScrollPane scrollPane = toolsScrollPane(view).scrollPane();
            Bounds toolBounds = toolbarNodes(view).get(index).getBoundsInParent();
            return AbstractMainView.isRangeVisible(toolBounds.getMinX(), toolBounds.getMaxX(),
                    scrollPane.getHvalue(), scrollPane.getViewportBounds().getWidth(),
                    scrollPane.getContent().getLayoutBounds().getWidth());
        }

        Button button(int index) {
            return assertInstanceOf(Button.class, toolbarNodes(view).get(index));
        }

        ToggleButton toggleButton(int index) {
            return assertInstanceOf(ToggleButton.class, toolbarNodes(view).get(index));
        }

    }

}
