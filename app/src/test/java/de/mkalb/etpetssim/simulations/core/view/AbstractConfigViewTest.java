package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.viewmodel.AbstractConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import de.mkalb.etpetssim.ui.InputDoubleIntRangeProperty;
import de.mkalb.etpetssim.ui.InputDoubleProperty;
import de.mkalb.etpetssim.ui.InputIntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class AbstractConfigViewTest {

    private static final String VALIDATION_MESSAGE = "invalid";
    private static final String TITLE = "title";
    private static final String ICON_COLLAPSE = "▲";
    private static final String ICON_EXPAND = "▼";

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static TestConfigView createView(boolean multipleChoices) {
        return new TestConfigView(new TestConfigViewModel(new SimpleObjectProperty<>(SimulationState.READY),
                multipleChoices));
    }

    private static FXComponentFactory.LabeledControl<TextField> createLabeledTextField() {
        return new FXComponentFactory.LabeledControl<>(new Label(), new TextField());
    }

    private static String tooltipText(FXComponentFactory.LabeledControl<? extends Region> labeledControl) {
        return labeledControl.label().getTooltip().getText();
    }

    private static List<Node> paneContent(TitledPane pane) {
        return assertInstanceOf(VBox.class, pane.getContent()).getChildren();
    }

    private static HBox configPaneBox(Region mainBox) {
        VBox contentBox = assertInstanceOf(VBox.class, assertInstanceOf(ScrollPane.class, mainBox).getContent());
        return assertInstanceOf(HBox.class, contentBox.getChildren().getFirst());
    }

    private static Button toggleButton(Region mainBox) {
        return assertInstanceOf(Button.class, configPaneBox(mainBox).getChildren().getFirst());
    }

    private static void assertToggleButtonAction(Button button, String expectedIcon, String expectedTextKey) {
        String expectedText = AppLocalization.getText(expectedTextKey);
        assertAll(
                () -> assertEquals(expectedIcon, button.getText()),
                () -> assertEquals(expectedText, button.getTooltip().getText()),
                () -> assertEquals(expectedText, button.getAccessibleText())
        );
    }

    private static void assertCollapseAction(Button button) {
        assertToggleButtonAction(button, ICON_COLLAPSE, SimulationLocalizationKeys.CONFIG_SECTIONS_COLLAPSE_TOOLTIP);
    }

    private static void assertExpandAction(Button button) {
        assertToggleButtonAction(button, ICON_EXPAND, SimulationLocalizationKeys.CONFIG_SECTIONS_EXPAND_TOOLTIP);
    }

    private static ListView<?> createPopupList(AtomicInteger confirmationCount) {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll("first", "second");
        var skin = new ComboBoxListViewSkin<>(comboBox);
        AbstractConfigView.registerPresetConfirmationHandlers(skin, confirmationCount::incrementAndGet);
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
        assertEquals(0, countConfirmations(AbstractConfigViewTest::fireMouseReleased));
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

    @Test
    void testCreateConfigMainBox() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            TitledPane pane = view.createConfigTitledPane(TITLE);

            Region mainBox = view.createConfigMainBox(pane);

            VBox contentBox = assertInstanceOf(VBox.class, assertInstanceOf(ScrollPane.class, mainBox).getContent());
            HBox paneBox = assertInstanceOf(HBox.class, contentBox.getChildren().get(0));
            Label validationLabel = assertInstanceOf(Label.class, contentBox.getChildren().get(1));
            boolean visibleWithoutIssues = validationLabel.isVisible() || validationLabel.isManaged();
            view.viewModel.registerRule(new SimpleBooleanProperty(true), VALIDATION_MESSAGE);

            assertAll(
                    () -> assertEquals(List.of(toggleButton(mainBox), pane), paneBox.getChildren()),
                    () -> assertFalse(visibleWithoutIssues),
                    () -> assertTrue(validationLabel.isVisible()),
                    () -> assertTrue(validationLabel.isManaged()),
                    () -> assertEquals(VALIDATION_MESSAGE, validationLabel.getText())
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, false",
            "true, false, false",
            "false, true, false",
            "false, false, true"
    })
    void testCreateConfigMainBoxTogglesAllPanes(boolean firstExpanded, boolean secondExpanded,
                                                boolean expectedExpanded) {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            TitledPane first = view.createConfigTitledPane(TITLE, createLabeledTextField());
            TitledPane second = view.createConfigTitledPane(TITLE, createLabeledTextField());
            Button button = toggleButton(view.createConfigMainBox(first, second));
            first.setExpanded(firstExpanded);
            second.setExpanded(secondExpanded);

            button.fire();

            assertAll(
                    () -> assertEquals(expectedExpanded, first.isExpanded()),
                    () -> assertEquals(expectedExpanded, second.isExpanded())
            );
        });
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testCreateConfigMainBoxUpdatesToggleButtonWithPanes() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            TitledPane first = view.createConfigTitledPane(TITLE, createLabeledTextField());
            TitledPane second = view.createConfigTitledPane(TITLE, createLabeledTextField());
            Button button = toggleButton(view.createConfigMainBox(first, second));
            assertCollapseAction(button);

            first.setExpanded(false);
            assertCollapseAction(button);

            second.setExpanded(false);
            assertExpandAction(button);

            first.setExpanded(true);
            assertCollapseAction(button);
        });
    }

    @Test
    void testCreateConfigMainBoxIgnoresPanesWithoutControls() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            TitledPane emptyPane = view.createConfigTitledPane(TITLE);
            TitledPane pane = view.createConfigTitledPane(TITLE, createLabeledTextField());
            Button button = toggleButton(view.createConfigMainBox(emptyPane, pane));

            button.fire();
            boolean expandedAfterCollapse = pane.isExpanded();
            assertExpandAction(button);

            button.fire();

            assertAll(
                    () -> assertFalse(expandedAfterCollapse),
                    () -> assertTrue(pane.isExpanded()),
                    () -> assertFalse(emptyPane.isExpanded())
            );
        });
    }

    @ParameterizedTest
    @EnumSource(SimulationState.class)
    void testCreateConfigMainBoxKeepsToggleButtonEnabled(SimulationState simulationState) {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            Button button = toggleButton(view.buildConfigRegion());

            view.viewModel.simulationState().set(simulationState);

            assertAll(
                    () -> assertFalse(button.isDisabled()),
                    () -> assertTrue(button.isFocusTraversable())
            );
        });
    }

    @Test
    void testCreateConfigMainBoxAlignsToggleButtonWithTitles() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            TitledPane pane = view.createConfigTitledPane(TITLE, createLabeledTextField());
            pane.setAnimated(false);
            pane.setExpanded(false);
            Region mainBox = view.createConfigMainBox(pane);
            Button button = toggleButton(mainBox);
            Scene scene = new Scene(mainBox);
            scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
            mainBox.applyCss();
            mainBox.resize(600, 300);
            mainBox.layout();

            assertAll(
                    () -> assertEquals(pane.getLayoutY(), button.getLayoutY(), 0.0d),
                    () -> assertTrue(button.getHeight() <= pane.getHeight(),
                            () -> "button=" + button.getHeight() + ", pane=" + pane.getHeight())
            );
        });
    }

    @Test
    void testCreateConfigTitledPane() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            var first = createLabeledTextField();
            var second = createLabeledTextField();

            TitledPane pane = view.createConfigTitledPane(TITLE, first, second);

            assertAll(
                    () -> assertEquals(TITLE, pane.getText()),
                    () -> assertEquals(AppLocalization.getText(AppLocalizationKeys.SIMULATION_SECTION_ROLE),
                            pane.getAccessibleRoleDescription()),
                    () -> assertEquals(List.of(first.label(), first.controlRegion(), second.label(),
                            second.controlRegion()), paneContent(pane)),
                    () -> assertTrue(pane.isCollapsible()),
                    () -> assertTrue(pane.isExpanded()),
                    () -> assertFalse(pane.isDisabled())
            );
        });
    }

    @Test
    void testCreateConfigTitledPaneDisablesControlsWhenNotStartable() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            var labeledControl = createLabeledTextField();
            view.createConfigTitledPane(TITLE, labeledControl);
            boolean disabledWhenReady = labeledControl.controlRegion().isDisabled();

            view.viewModel.simulationState().set(SimulationState.PAUSED);

            assertAll(
                    () -> assertFalse(disabledWhenReady),
                    () -> assertTrue(labeledControl.controlRegion().isDisabled()),
                    () -> assertFalse(labeledControl.label().isDisabled())
            );
        });
    }

    @Test
    void testCreateConfigTitledPaneDisablesEmptyPane() {
        FXTestSupport.runAndWait(() -> {
            TitledPane pane = createView(true).createConfigTitledPane(TITLE);

            assertAll(
                    () -> assertTrue(paneContent(pane).isEmpty()),
                    () -> assertFalse(pane.isCollapsible()),
                    () -> assertFalse(pane.isExpanded()),
                    () -> assertTrue(pane.isDisabled())
            );
        });
    }

    @Test
    void testCreateConfigTitledPaneKeepsExistingDisableBinding() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            var labeledControl = createLabeledTextField();
            var unused = new SimpleBooleanProperty(true);
            view.bindDisabledWhileUnused(labeledControl, unused);
            view.createConfigTitledPane(TITLE, labeledControl);
            boolean disabledWhileUnused = labeledControl.controlRegion().isDisabled();

            unused.set(false);
            boolean disabledWhileUsed = labeledControl.controlRegion().isDisabled();

            view.viewModel.simulationState().set(SimulationState.PAUSED);

            assertAll(
                    () -> assertTrue(disabledWhileUnused),
                    () -> assertFalse(disabledWhileUsed),
                    () -> assertTrue(labeledControl.controlRegion().isDisabled())
            );
        });
    }

    @Test
    void testBindVisibilityToCellShape() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            Label label = new Label();
            Region controlRegion = new Region();
            view.bindVisibilityToCellShape(label, controlRegion, CellShape.HEXAGON);
            boolean visibleForSquare = label.isVisible() || label.isManaged()
                    || controlRegion.isVisible() || controlRegion.isManaged();

            view.viewModel.cellShapeProperty().setValue(CellShape.HEXAGON);

            assertAll(
                    () -> assertFalse(visibleForSquare),
                    () -> assertTrue(label.isVisible()),
                    () -> assertTrue(label.isManaged()),
                    () -> assertTrue(controlRegion.isVisible()),
                    () -> assertTrue(controlRegion.isManaged())
            );
        });
    }

    @Test
    void testCreateRulePresetControl() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            InputChoiceProperty<String> presetProperty = InputChoiceProperty.ofList(
                    "first", List.of("first", "second"), String::toUpperCase);
            List<String> reappliedPresets = new ArrayList<>();

            var presetControl = view.createRulePresetControl(CellShape.HEXAGON, presetProperty,
                    SimulationLocalizationKeys.CONFIG_SEED, SimulationLocalizationKeys.CONFIG_SEED_TOOLTIP,
                    reappliedPresets::add);
            boolean visibleForSquare = presetControl.label().isVisible()
                    || presetControl.controlRegion().isVisible();
            view.viewModel.cellShapeProperty().setValue(CellShape.HEXAGON);
            var skin = new ComboBoxListViewSkin<>(presetControl.controlRegion());
            presetControl.controlRegion().setSkin(skin);
            fireKeyPressed(skin.getPopupContent(), KeyCode.ENTER);

            assertAll(
                    () -> assertEquals(List.of("first"), reappliedPresets),
                    () -> assertFalse(visibleForSquare),
                    () -> assertTrue(presetControl.label().isVisible()),
                    () -> assertTrue(presetControl.controlRegion().isVisible()),
                    () -> assertEquals(List.of("first", "second"), presetControl.controlRegion().getItems()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_TOOLTIP),
                            tooltipText(presetControl))
            );
        });
    }

    @Test
    void testBindDisabledWhileUnused() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            var labeledControl = createLabeledTextField();
            var unused = new SimpleBooleanProperty(false);
            view.createConfigTitledPane(TITLE, labeledControl);
            view.bindDisabledWhileUnused(labeledControl, unused);
            boolean disabledWhileUsed = labeledControl.label().isDisabled()
                    || labeledControl.controlRegion().isDisabled();

            unused.set(true);
            boolean labelDisabledWhileUnused = labeledControl.label().isDisabled();
            boolean controlDisabledWhileUnused = labeledControl.controlRegion().isDisabled();

            unused.set(false);
            view.viewModel.simulationState().set(SimulationState.PAUSED);

            assertAll(
                    () -> assertFalse(disabledWhileUsed),
                    () -> assertTrue(labelDisabledWhileUnused),
                    () -> assertTrue(controlDisabledWhileUnused),
                    // The control stays disabled while the simulation state is not startable.
                    () -> assertTrue(labeledControl.controlRegion().isDisabled()),
                    () -> assertFalse(labeledControl.label().isDisabled())
            );
        });
    }

    @Test
    void testCreateStructurePane() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            var additional = createLabeledTextField();

            TitledPane pane = view.createStructurePane(additional);

            Label gridWidthLabel = assertInstanceOf(Label.class, paneContent(pane).get(4));
            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_STRUCTURE),
                            pane.getText()),
                    () -> assertEquals(10, paneContent(pane).size()),
                    () -> assertSame(additional.controlRegion(), paneContent(pane).getLast()),
                    () -> assertEquals(AppLocalization.getFormattedText(
                                    SimulationLocalizationKeys.CONFIG_GRID_WIDTH_TOOLTIP, 10, 1_000),
                            gridWidthLabel.getTooltip().getText())
            );
        });
    }

    @Test
    void testCreateStructurePaneOmitsSingleChoiceControls() {
        FXTestSupport.runAndWait(() -> {
            TitledPane pane = createView(false).createStructurePane();

            assertEquals(4, paneContent(pane).size());
        });
    }

    @Test
    void testCreateLayoutPane() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            var additional = createLabeledTextField();

            TitledPane pane = view.createLayoutPane(additional);

            Label cellEdgeLengthLabel = assertInstanceOf(Label.class, paneContent(pane).getFirst());
            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_TITLE_LAYOUT),
                            pane.getText()),
                    () -> assertEquals(6, paneContent(pane).size()),
                    () -> assertSame(additional.controlRegion(), paneContent(pane).getLast()),
                    () -> assertEquals(AppLocalization.getFormattedText(
                                    SimulationLocalizationKeys.CONFIG_CELL_EDGE_LENGTH_TOOLTIP, 4, 20),
                            cellEdgeLengthLabel.getTooltip().getText())
            );
        });
    }

    @Test
    void testCreateLayoutPaneOmitsSingleChoiceControls() {
        FXTestSupport.runAndWait(() -> {
            TitledPane pane = createView(false).createLayoutPane();

            assertEquals(2, paneContent(pane).size());
        });
    }

    @Test
    void testCreateSeedControl() {
        FXTestSupport.runAndWait(() -> {
            var seedControl = createView(true).createSeedControl();

            assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_SEED_TOOLTIP),
                    tooltipText(seedControl));
        });
    }

    @Test
    void testCreateNeighborhoodModeControl() {
        FXTestSupport.runAndWait(() -> {
            InputChoiceProperty<NeighborhoodMode> neighborhoodMode = InputChoiceProperty.ofList(
                    NeighborhoodMode.EDGES_ONLY, List.of(NeighborhoodMode.values()), NeighborhoodMode::name);

            var neighborhoodModeControl = createView(true).createNeighborhoodModeControl(neighborhoodMode);

            assertEquals(AppLocalization.getText(SimulationLocalizationKeys.CONFIG_NEIGHBORHOOD_MODE_TOOLTIP),
                    tooltipText(neighborhoodModeControl));
        });
    }

    @Test
    void testCreateNeighborhoodModeControlDisablesForHexagonCells() {
        FXTestSupport.runAndWait(() -> {
            TestConfigView view = createView(true);
            InputChoiceProperty<NeighborhoodMode> neighborhoodMode = InputChoiceProperty.ofList(
                    NeighborhoodMode.EDGES_AND_VERTICES, List.of(NeighborhoodMode.values()), NeighborhoodMode::name);
            var neighborhoodModeControl = view.createNeighborhoodModeControl(neighborhoodMode);
            view.createConfigTitledPane(TITLE, neighborhoodModeControl);
            boolean disabledForSquare = neighborhoodModeControl.label().isDisabled()
                    || neighborhoodModeControl.controlRegion().isDisabled();

            view.viewModel.cellShapeProperty().setValue(CellShape.HEXAGON);
            boolean labelDisabledForHexagon = neighborhoodModeControl.label().isDisabled();
            boolean controlDisabledForHexagon = neighborhoodModeControl.controlRegion().isDisabled();

            view.viewModel.cellShapeProperty().setValue(CellShape.SQUARE);
            boolean disabledAfterChangeBack = neighborhoodModeControl.label().isDisabled()
                    || neighborhoodModeControl.controlRegion().isDisabled();
            view.viewModel.simulationState().set(SimulationState.PAUSED);

            assertAll(
                    () -> assertFalse(disabledForSquare),
                    () -> assertTrue(labelDisabledForHexagon),
                    () -> assertTrue(controlDisabledForHexagon),
                    () -> assertFalse(disabledAfterChangeBack),
                    () -> assertEquals(NeighborhoodMode.EDGES_AND_VERTICES, neighborhoodMode.getValue()),
                    // The control stays disabled while the simulation state is not startable.
                    () -> assertTrue(neighborhoodModeControl.controlRegion().isDisabled())
            );
        });
    }

    @Test
    void testFormatPercentRangeTooltip() {
        String tooltip = createView(true).formatPercentRangeTooltip("conway.config.alivepercent.tooltip",
                InputDoubleProperty.of(0.1d, 0.0d, 0.5d));

        assertEquals("Set the initial percentage of living cells (0% – 50%)", tooltip);
    }

    @Test
    void testFormatPercentRangeTooltipWithDecimalPlaces() {
        TestConfigView view = createView(true);

        String wholeBounds = view.formatPercentRangeTooltip("forest.config.lightningignitionprobability.tooltip",
                InputDoubleProperty.of(0.001d, 0.0d, 0.02d), 2);
        String fractionalBounds = view.formatPercentRangeTooltip("forest.config.treegrowthprobability.tooltip",
                InputDoubleProperty.of(0.002d, 0.001d, 0.2d), 1);

        assertAll(
                () -> assertEquals("Set the probability per step that lightning sets a tree on fire (0% – 2%)",
                        wholeBounds),
                () -> assertEquals(
                        "Set the probability per step that a new tree grows on an empty cell (0.1% – 20%)",
                        fractionalBounds)
        );
    }

    @Test
    void testFormatDoubleRangeTooltip() {
        String tooltip = createView(true).formatDoubleRangeTooltip("snake.config.segmentlengthmultiplier.tooltip",
                InputDoubleProperty.of(1.5d, 1.0d, 2.5d));

        assertEquals("Set the bonus points per segment that a snake earns for eating food (1.0 – 2.5)", tooltip);
    }

    @Test
    void testFormatIntRangeTooltip() {
        String tooltip = createView(true).formatIntRangeTooltip(SimulationLocalizationKeys.CONFIG_GRID_WIDTH_TOOLTIP,
                InputIntegerProperty.of(40, 10, 1_000, 2));

        assertEquals("Set the width of the grid (10 – 1,000 cells)", tooltip);
    }

    @Test
    void testFormatIntRangeTooltipWithDoubleIntRangeProperty() {
        String tooltip = createView(true).formatIntRangeTooltip(
                SimulationLocalizationKeys.CONFIG_CELL_EDGE_LENGTH_TOOLTIP, InputDoubleIntRangeProperty.of(12, 4, 20));

        assertEquals("Set the edge length of each cell (4 – 20 pixels)", tooltip);
    }

    private static final class TestConfigViewModel extends AbstractConfigViewModel<ConwayConfig> {

        private final ObjectProperty<SimulationState> simulationState;

        TestConfigViewModel(ObjectProperty<SimulationState> simulationState, boolean multipleChoices) {
            super(simulationState, new CommonConfigConstraints(
                    CellShape.SQUARE,
                    multipleChoices ? List.of(CellShape.SQUARE, CellShape.HEXAGON) : List.of(CellShape.SQUARE),
                    GridEdgeBehavior.BLOCK_XY,
                    multipleChoices ? List.of(GridEdgeBehavior.BLOCK_XY, GridEdgeBehavior.WRAP_XY)
                            : List.of(GridEdgeBehavior.BLOCK_XY),
                    40, 10, 1_000, 2,
                    30, 10, 800, 2,
                    12, 4, 20,
                    CellDisplayMode.SHAPE,
                    multipleChoices ? List.of(CellDisplayMode.values()) : List.of(CellDisplayMode.SHAPE),
                    ""));
            this.simulationState = simulationState;
        }

        ObjectProperty<SimulationState> simulationState() {
            return simulationState;
        }

        void registerRule(ObservableBooleanValue violatedCondition, String message) {
            registerConfigValidationRule(violatedCondition, () -> message);
        }

        @NonNull
        @Override
        public ConwayConfig createConfig() {
            throw new UnsupportedOperationException();
        }

    }

    private static final class TestConfigView extends AbstractConfigView<ConwayConfig, TestConfigViewModel> {

        TestConfigView(TestConfigViewModel viewModel) {
            super(viewModel);
        }

        @NonNull
        @Override
        public Region buildConfigRegion() {
            return createConfigMainBox(createStructurePane(), createLayoutPane());
        }

    }

}
