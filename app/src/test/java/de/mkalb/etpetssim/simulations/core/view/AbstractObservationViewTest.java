package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;
import de.mkalb.etpetssim.simulations.core.model.SimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsChartGroup;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtrema;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremaMode;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremum;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static de.mkalb.etpetssim.testsupport.LocalizationTestSupport.assertKeysInAllBundles;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class AbstractObservationViewTest {

    private static final GridCoordinate SELECTED_COORDINATE = new GridCoordinate(3, 4);
    private static final String KEY_ALIVE_CELLS = "aliveCells";
    private static final String KEY_DEAD_CELLS = "deadCells";
    private static final String KEY_CHANGED_CELLS = "changedCells";
    private static final String KEY_NOT_FINITE = "notFinite";
    private static final String LABEL_KEY_ALIVE_CELLS = "conway.observation.cells.alive";
    private static final String LABEL_KEY_DEAD_CELLS = "conway.observation.cells.dead";
    private static final String LABEL_KEY_CHANGED_CELLS = "conway.observation.cells.changed";
    private static final String NAME_KEY_SNAKE_STRATEGY = "snake.observation.snake.strategy";
    private static final String TOOLTIP_KEY_SUFFIX = ".tooltip";
    private static final List<String> NAME_KEYS_WITH_TOOLTIP = List.of(
            LABEL_KEY_CHANGED_CELLS,
            "etpets.observation.children",
            "etpets.observation.movementcostmodifier",
            "etpets.observation.reproductioncooldown",
            "etpets.observation.reproductionminenergy",
            "snake.observation.cells.snakehead",
            "snake.observation.snake.points",
            NAME_KEY_SNAKE_STRATEGY,
            "sugar.observation.agentenergyginipercent",
            "sugar.observation.maxamount",
            "sugar.observation.metabolismrate",
            "sugar.observation.visionrange"
    );
    private static final int CHART_WINDOW_SIZE = 50;
    private static final int GRID_WIDTH = 1_200;
    private static final int GRID_HEIGHT = 30;
    private static final List<StatisticsMetric<TestStatistics>> METRICS = List.of(
            new StatisticsMetric<>(KEY_ALIVE_CELLS, LABEL_KEY_ALIVE_CELLS, TestStatistics::aliveCells,
                    StatisticsExtremaMode.MIN_AND_MAX, StatisticsChartGroup.PRIMARY, CHART_WINDOW_SIZE),
            new StatisticsMetric<>(KEY_DEAD_CELLS, LABEL_KEY_DEAD_CELLS, TestStatistics::deadCells,
                    StatisticsExtremaMode.MIN_AND_MAX),
            new StatisticsMetric<>(KEY_CHANGED_CELLS, LABEL_KEY_CHANGED_CELLS, TestStatistics::changedCells,
                    StatisticsExtremaMode.MAX)
    );

    private static GridEntityDescriptorRegistry entityDescriptorRegistry;

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        entityDescriptorRegistry = GridEntityDescriptorRegistry.of(ConwayEntity.values());
        FXTestSupport.ensureStarted();
    }

    private static TestObservationView createView() {
        return new TestObservationView(new ObservationViewModel<>(), entityDescriptorRegistry);
    }

    private static TestStatistics createStatistics(int stepCount, int aliveCells, int changedCells) {
        var structure = new GridStructure(new GridTopology(CellShape.HEXAGON, GridEdgeBehavior.WRAP_X_BLOCK_Y),
                new GridSize(GRID_WIDTH, GRID_HEIGHT));
        return new TestStatistics(structure, stepCount, aliveCells, structure.cellCount() - aliveCells, changedCells);
    }

    private static String unknown() {
        return AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_VALUE_UNKNOWN);
    }

    private static String nameText(String key) {
        return AppLocalization.getText(key) + ":";
    }

    private static Label titleLabel(VBox section) {
        return assertInstanceOf(Label.class, section.getChildren().getFirst());
    }

    private static GridPane grid(VBox section) {
        return assertInstanceOf(GridPane.class, section.getChildren().get(1));
    }

    private static Optional<Node> findCell(VBox section, int column, int row) {
        return grid(section).getChildren().stream()
                .filter(node -> Objects.equals(column, GridPane.getColumnIndex(node))
                        && Objects.equals(row, GridPane.getRowIndex(node)))
                .findFirst();
    }

    private static Label cell(VBox section, int column, int row) {
        return assertInstanceOf(Label.class, findCell(section, column, row).orElseThrow());
    }

    private static List<String> columnTexts(VBox section, int column) {
        return IntStream.range(0, grid(section).getRowCount())
                .mapToObj(row -> cell(section, column, row).getText())
                .toList();
    }

    private static List<String> valueTexts(VBox section) {
        return columnTexts(section, 1);
    }

    @Test
    void testOptionalTooltipKeysAndNameKeysExistInAllBundles() {
        assertKeysInAllBundles(NAME_KEYS_WITH_TOOLTIP.stream()
                .flatMap(key -> Stream.of(key, key + TOOLTIP_KEY_SUFFIX))
                .toList());
    }

    @Test
    void testInitializeObservationLabels() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            VBox gridSection = view.createGridSection();
            VBox statusSection = view.createStatusSection();
            view.initializeObservationLabels();
            List<String> gridValuesWithoutStatistics = valueTexts(gridSection);

            view.viewModel.setStatistics(createStatistics(1_234, 0, 0));
            view.initializeObservationLabels();

            assertAll(
                    () -> assertEquals(Collections.nCopies(4, unknown()), gridValuesWithoutStatistics),
                    () -> assertEquals(List.of(
                            AppLocalization.getText(CellShape.HEXAGON.resourceKey()),
                            AppLocalization.getText(GridEdgeBehavior.WRAP_X_BLOCK_Y.resourceKey()),
                            "1,200 × 30",
                            "36,000"), valueTexts(gridSection)),
                    () -> assertEquals("1,234", cell(statusSection, 1, 0).getText())
            );
        });
    }

    @Test
    void testInitializeObservationLabelsShowsUnknownAfterReset() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            VBox gridSection = view.createGridSection();
            view.viewModel.setStatistics(createStatistics(0, 0, 0));
            view.initializeObservationLabels();

            view.viewModel.resetStatistics();
            view.initializeObservationLabels();

            assertEquals(Collections.nCopies(4, unknown()), valueTexts(gridSection));
        });
    }

    @Test
    void testShutdownObservation() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.registerSelectedCellListener(view.viewModel.selectedGridCellProperty());
            boolean registeredBeforeShutdown = view.hasSelectedGridCellListener();

            view.shutdownObservation();

            assertAll(
                    () -> assertTrue(registeredBeforeShutdown),
                    () -> assertFalse(view.hasSelectedGridCellListener())
            );
        });
    }

    @Test
    void testShutdownObservationForgetsSelectedCell() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.registerSelectedCellListener(view.viewModel.selectedGridCellProperty());
            var selectedCell = new GridCell<>(SELECTED_COORDINATE, ConwayEntity.ALIVE);
            view.viewModel.selectedGridCellProperty().set(selectedCell);

            view.shutdownObservation();
            view.initializeObservationLabels();

            assertEquals(List.of(selectedCell), view.handledCells());
        });
    }

    @Test
    void testFormatCellTooltip() {
        FXTestSupport.runAndWait(() -> assertEquals(Optional.empty(),
                createView().formatCellTooltip(new GridCell<>(SELECTED_COORDINATE, ConwayEntity.ALIVE))));
    }

    @Test
    void testCreateObservationScrollPane() {
        FXTestSupport.runAndWait(() -> {
            Region first = new Region();
            Region second = new Region();

            ScrollPane scrollPane = createView().createObservationScrollPane(first, null, second);

            VBox content = assertInstanceOf(VBox.class, scrollPane.getContent());
            assertAll(
                    () -> assertEquals(List.of(first, second), content.getChildren()),
                    () -> assertTrue(scrollPane.isFitToWidth())
            );
        });
    }

    @Test
    void testCreateGridSection() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createGridSection();

            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_GRID),
                            titleLabel(section).getText()),
                    () -> assertEquals(List.of(
                                    nameText(CellShape.labelResourceKey()),
                                    nameText(GridEdgeBehavior.labelResourceKey()),
                                    nameText(SimulationLocalizationKeys.OBSERVATION_GRID_SIZE),
                                    nameText(SimulationLocalizationKeys.OBSERVATION_GRID_TOTAL_CELLS)),
                            columnTexts(section, 0)),
                    () -> assertEquals(Collections.nCopies(4, unknown()), valueTexts(section))
            );
        });
    }

    @Test
    void testCreateStatusSection() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createStatusSection();

            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_STATUS),
                            titleLabel(section).getText()),
                    () -> assertEquals(nameText(SimulationLocalizationKeys.OBSERVATION_STEP),
                            cell(section, 0, 0).getText()),
                    () -> assertEquals(unknown(), cell(section, 1, 0).getText())
            );
        });
    }

    @Test
    void testSetFormattedIntegerValue() {
        FXTestSupport.runAndWait(() -> {
            Label label = new Label();

            createView().setFormattedIntegerValue(label, 1_234_567);

            assertEquals("1,234,567", label.getText());
        });
    }

    @Test
    void testSetUnknownValues() {
        FXTestSupport.runAndWait(() -> {
            Label first = new Label("1");
            Label second = new Label("2");

            createView().setUnknownValues(first, second);

            assertAll(
                    () -> assertEquals(unknown(), first.getText()),
                    () -> assertEquals(unknown(), second.getText())
            );
        });
    }

    @Test
    void testRegisterSelectedCellListener() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.registerSelectedCellListener(view.viewModel.selectedGridCellProperty());
            VBox section = view.createSelectedCellSection();
            boolean visibleWithoutSelection = section.isVisible() || section.isManaged();

            view.viewModel.selectedGridCellProperty().set(new GridCell<>(SELECTED_COORDINATE, ConwayEntity.ALIVE));
            boolean visibleWithSelection = section.isVisible() && section.isManaged();
            String coordinateText = cell(section, 1, 0).getText();
            String cellTypeText = cell(section, 1, 1).getText();
            Tooltip cellTypeTooltip = cell(section, 1, 1).getTooltip();
            view.viewModel.selectedGridCellProperty().set(null);

            GridEntityDescriptor descriptor =
                    entityDescriptorRegistry.requireByDescriptorId(ConwayEntity.ALIVE.descriptorId());
            assertAll(
                    () -> assertFalse(visibleWithoutSelection),
                    () -> assertTrue(visibleWithSelection),
                    () -> assertEquals(SELECTED_COORDINATE.toDisplayString(), coordinateText),
                    () -> assertEquals(descriptor.name(), cellTypeText),
                    () -> assertEquals(descriptor.description(), cellTypeTooltip.getText()),
                    () -> assertFalse(section.isVisible()),
                    () -> assertEquals(unknown(), cell(section, 1, 0).getText()),
                    () -> assertEquals(unknown(), cell(section, 1, 1).getText()),
                    () -> assertNull(cell(section, 1, 1).getTooltip())
            );
        });
    }

    @Test
    void testCreateSelectedCellSection() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createSelectedCellSection();

            assertAll(
                    () -> assertEquals(
                            AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_SELECTED_CELL),
                            titleLabel(section).getText()),
                    () -> assertEquals(nameText(SimulationLocalizationKeys.OBSERVATION_COORDINATE),
                            cell(section, 0, 0).getText()),
                    () -> assertEquals(nameText(SimulationLocalizationKeys.OBSERVATION_CELL_TYPE),
                            cell(section, 0, 1).getText()),
                    () -> assertEquals(4, grid(section).getChildren().size()),
                    () -> assertFalse(section.isVisible())
            );
        });
    }

    @Test
    void testCreateExtendedSelectedCellSection() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.viewModel.selectedGridCellProperty().set(new GridCell<>(SELECTED_COORDINATE, ConwayEntity.DEAD));
            view.registerSelectedCellListener(view.viewModel.selectedGridCellProperty());
            Label extraLabel = new Label();

            VBox section = view.createExtendedSelectedCellSection(
                    new String[]{SimulationLocalizationKeys.OBSERVATION_STEP}, new Label[]{extraLabel});

            assertAll(
                    () -> assertEquals(nameText(SimulationLocalizationKeys.OBSERVATION_STEP),
                            cell(section, 0, 2).getText()),
                    () -> assertSame(extraLabel, cell(section, 1, 2)),
                    () -> assertTrue(section.isVisible()),
                    () -> assertEquals(SELECTED_COORDINATE.toDisplayString(), cell(section, 1, 0).getText())
            );
        });
    }

    @Test
    void testCreateExtendedSelectedCellSectionSetsOptionalTooltips() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createExtendedSelectedCellSection(
                    new String[]{NAME_KEY_SNAKE_STRATEGY, SimulationLocalizationKeys.OBSERVATION_STEP},
                    new Label[]{new Label(), new Label()});

            Tooltip tooltip = cell(section, 0, 2).getTooltip();
            assertAll(
                    () -> assertEquals(AppLocalization.getText(NAME_KEY_SNAKE_STRATEGY + TOOLTIP_KEY_SUFFIX),
                            tooltip.getText()),
                    () -> assertSame(tooltip, cell(section, 1, 2).getTooltip()),
                    () -> assertNull(cell(section, 0, 3).getTooltip()),
                    () -> assertNull(cell(section, 1, 3).getTooltip())
            );
        });
    }

    @Test
    void testCreateExtendedSelectedCellSectionRejectsDifferentLengths() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();

            assertThrows(IllegalArgumentException.class, () -> view.createExtendedSelectedCellSection(
                    new String[]{SimulationLocalizationKeys.OBSERVATION_STEP}, new Label[0]));
        });
    }

    @Test
    void testCreateGenericMetricSection() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createGenericMetricSection(METRICS);

            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_METRICS),
                            titleLabel(section).getText()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MIN),
                            cell(section, 2, 0).getText()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MAX),
                            cell(section, 3, 0).getText()),
                    () -> assertEquals(nameText(METRICS.getFirst().labelKey()),
                            cell(section, 0, 1).getText()),
                    () -> assertEquals(unknown(), cell(section, 1, 1).getText()),
                    () -> assertEquals(unknown(), cell(section, 2, 1).getText()),
                    () -> assertTrue(findCell(section, 2, 3).isEmpty(), "changed cells track no minimum"),
                    () -> assertEquals(unknown(), cell(section, 3, 3).getText())
            );
        });
    }

    @Test
    void testCreateGenericMetricSectionSetsTooltips() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createGenericMetricSection(METRICS);

            Tooltip tooltip = cell(section, 0, 3).getTooltip();
            assertAll(
                    () -> assertEquals(
                            AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MIN_TOOLTIP),
                            cell(section, 2, 0).getTooltip().getText()),
                    () -> assertEquals(
                            AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MAX_TOOLTIP),
                            cell(section, 3, 0).getTooltip().getText()),
                    () -> assertEquals(AppLocalization.getText(LABEL_KEY_CHANGED_CELLS + TOOLTIP_KEY_SUFFIX),
                            tooltip.getText()),
                    () -> assertSame(tooltip, cell(section, 1, 3).getTooltip()),
                    () -> assertNull(cell(section, 3, 3).getTooltip()),
                    () -> assertNull(cell(section, 0, 1).getTooltip()),
                    () -> assertNull(cell(section, 1, 1).getTooltip())
            );
        });
    }

    @Test
    void testCreateGenericMetricSectionPlacesMaximumInMinimumColumnWithoutMinimum() {
        FXTestSupport.runAndWait(() -> {
            var metric = new StatisticsMetric<>(KEY_CHANGED_CELLS,
                    LABEL_KEY_CHANGED_CELLS, TestStatistics::changedCells, StatisticsExtremaMode.MAX);

            VBox section = createView().createGenericMetricSection(List.of(metric));

            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MAX),
                            cell(section, 2, 0).getText()),
                    () -> assertEquals(unknown(), cell(section, 2, 1).getText()),
                    () -> assertEquals(4, grid(section).getChildren().size())
            );
        });
    }

    @Test
    void testCreateGenericMetricSectionOmitsHeaderWithoutExtrema() {
        FXTestSupport.runAndWait(() -> {
            var metric = new StatisticsMetric<>(KEY_CHANGED_CELLS,
                    LABEL_KEY_CHANGED_CELLS, TestStatistics::changedCells, StatisticsExtremaMode.NONE);

            VBox section = createView().createGenericMetricSection(List.of(metric));

            assertAll(
                    () -> assertEquals(2, grid(section).getChildren().size()),
                    () -> assertEquals(nameText(LABEL_KEY_CHANGED_CELLS), cell(section, 0, 0).getText())
            );
        });
    }

    @Test
    void testCreateGenericMetricSectionWrapsNamesWhenNarrow() {
        FXTestSupport.runAndWait(() -> {
            VBox section = createView().createGenericMetricSection(METRICS);
            new Scene(section);
            section.applyCss();
            Label nameLabel = cell(section, 0, 1);
            Label valueLabel = cell(section, 1, 1);
            valueLabel.setText("1,234,567,890");
            double lineHeight = nameLabel.prefHeight(-1);
            double narrowWidth = section.prefWidth(-1) - (nameLabel.prefWidth(-1) / 3.0d);

            section.resize(narrowWidth, section.prefHeight(narrowWidth));
            section.layout();

            assertAll(
                    () -> assertTrue(nameLabel.getHeight() > lineHeight),
                    () -> assertTrue(valueLabel.getWidth() >= valueLabel.prefWidth(-1))
            );
        });
    }

    @Test
    void testCreateChartSection() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            TitledPane chartSectionWithoutMetrics = view.createChartSection();
            view.createGenericMetricSection(METRICS);

            TitledPane chartSection = view.createChartSection();

            assertAll(
                    () -> assertNull(chartSectionWithoutMetrics),
                    () -> assertNotNull(chartSection)
            );
            view.shutdownObservation();
        });
    }

    @Test
    void testCreateChartSectionReturnsNullWithoutChartedMetric() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.createGenericMetricSection(List.of(new StatisticsMetric<>(KEY_CHANGED_CELLS,
                    LABEL_KEY_CHANGED_CELLS, TestStatistics::changedCells, StatisticsExtremaMode.MAX)));

            assertNull(view.createChartSection());
        });
    }

    @Test
    void testUpdateObservationLabels() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            VBox statusSection = view.createStatusSection();
            VBox metricSection = view.createGenericMetricSection(METRICS);
            view.viewModel.setStatistics(createStatistics(7, 1_100, 25));
            view.viewModel.setStatisticsExtrema(new StatisticsExtrema(
                    Map.of(KEY_ALIVE_CELLS, new StatisticsExtremum(900.0d, 2)),
                    Map.of(KEY_ALIVE_CELLS, new StatisticsExtremum(1_150.0d, 1_005))));

            view.updateObservationLabels();

            Label minimumLabel = cell(metricSection, 2, 1);
            Label maximumLabel = cell(metricSection, 3, 1);
            Label missingMaximumLabel = cell(metricSection, 3, 3);
            String atStep = AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_AT_STEP);
            assertAll(
                    () -> assertEquals("7", cell(statusSection, 1, 0).getText()),
                    () -> assertEquals("1,100", cell(metricSection, 1, 1).getText()),
                    () -> assertEquals("34,900", cell(metricSection, 1, 2).getText()),
                    () -> assertEquals("25", cell(metricSection, 1, 3).getText()),
                    () -> assertEquals("900", minimumLabel.getText()),
                    () -> assertEquals(atStep + " 2", minimumLabel.getTooltip().getText()),
                    () -> assertEquals("1,150", maximumLabel.getText()),
                    () -> assertEquals(atStep + " 1,005", maximumLabel.getTooltip().getText()),
                    () -> assertEquals(unknown(), missingMaximumLabel.getText()),
                    () -> assertNull(missingMaximumLabel.getTooltip())
            );
        });
    }

    @Test
    void testUpdateObservationLabelsShowsUnknownForNonFiniteValue() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            VBox metricSection = view.createGenericMetricSection(List.of(new StatisticsMetric<>(KEY_NOT_FINITE,
                    LABEL_KEY_CHANGED_CELLS, _ -> Double.NaN, StatisticsExtremaMode.NONE)));
            view.viewModel.setStatistics(createStatistics(1, 0, 0));

            view.updateObservationLabels();

            assertEquals(unknown(), cell(metricSection, 1, 0).getText());
        });
    }

    @Test
    void testUpdateObservationLabelsUpdatesUnchangedSelectedCell() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.registerSelectedCellListener(view.viewModel.selectedGridCellProperty());
            view.updateObservationLabels();
            List<GridCell<ConwayEntity>> cellsWithoutSelection = List.copyOf(view.handledCells());
            var selectedCell = new GridCell<>(SELECTED_COORDINATE, ConwayEntity.ALIVE);
            view.viewModel.selectedGridCellProperty().set(selectedCell);

            view.updateObservationLabels();

            assertAll(
                    () -> assertEquals(List.of(), cellsWithoutSelection),
                    () -> assertEquals(List.of(selectedCell, selectedCell), view.handledCells())
            );
        });
    }

    @Test
    void testUpdateObservationLabelsKeepsTooltipOfSelectedCell() {
        FXTestSupport.runAndWait(() -> {
            TestObservationView view = createView();
            view.registerSelectedCellListener(view.viewModel.selectedGridCellProperty());
            Label cellTypeLabel = cell(view.createSelectedCellSection(), 1, 1);
            view.viewModel.selectedGridCellProperty().set(new GridCell<>(SELECTED_COORDINATE, ConwayEntity.ALIVE));
            List<Tooltip> changedTooltips = new ArrayList<>();
            cellTypeLabel.tooltipProperty().addListener((_, _, tooltip) -> changedTooltips.add(tooltip));

            view.updateObservationLabels();

            assertAll(
                    () -> assertNotNull(cellTypeLabel.getTooltip()),
                    () -> assertEquals(List.of(), changedTooltips)
            );
        });
    }

    private record TestStatistics(GridStructure gridStructure, int stepCount, int aliveCells, int deadCells,
                                  int changedCells)
            implements SimulationStatistics {
    }

    private static final class TestObservationView
            extends AbstractObservationView<ConwayEntity, GridCell<ConwayEntity>, TestStatistics> {

        private final List<GridCell<ConwayEntity>> handledCells = new ArrayList<>();

        TestObservationView(ObservationViewModel<ConwayEntity, GridCell<ConwayEntity>, TestStatistics> viewModel,
                            GridEntityDescriptorRegistry entityDescriptorRegistry) {
            super(viewModel, entityDescriptorRegistry);
        }

        List<GridCell<ConwayEntity>> handledCells() {
            return handledCells;
        }

        @Override
        protected void handleSelectedGridCellChanged(GridCell<ConwayEntity> gridCell) {
            super.handleSelectedGridCellChanged(gridCell);
            if (gridCell != null) {
                handledCells.add(gridCell);
            }
        }

        @NonNull
        @Override
        public Region buildObservationRegion() {
            return createObservationScrollPane(createStatusSection(), createGridSection(),
                    createGenericMetricSection(METRICS), createSelectedCellSection(), createChartSection());
        }

    }

}
