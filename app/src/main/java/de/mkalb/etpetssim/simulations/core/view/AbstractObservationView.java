package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.entity.GridEntity;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.model.SimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsChartGroup;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtrema;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremum;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.Nullable;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Base class for simulation observation views.
 *
 * @param <ENT> entity type stored in grid cells
 * @param <GC>  grid cell type used for cell selection
 * @param <STA> statistics type shown by the view
 */
public abstract class AbstractObservationView<
        ENT extends GridEntity,
        GC extends GridCellView<ENT>,
        STA extends SimulationStatistics> {

    @SuppressWarnings("HardcodedLineSeparator")
    public static final String CELL_TOOLTIP_LINE_SEPARATOR = "\n";

    private static final String LABEL_SEPARATOR = ":";
    private static final String TOOLTIP_KEY_SUFFIX = ".tooltip";
    private static final Consumer<GridCoordinate> NO_OP_AGENT_SELECTION_HANDLER = _ -> {};

    protected final ObservationViewModel<ENT, GC, STA> viewModel;
    private final GridEntityDescriptorRegistry entityDescriptorRegistry;
    private final Label stepCountLabel = new Label();
    private final Label cellShapeLabel = new Label();
    private final Label gridEdgeBehaviorLabel = new Label();
    private final Label gridSizeLabel = new Label();
    private final Label totalCellsLabel = new Label();
    private final Label selectedCellCoordinateLabel = new Label();
    private final Label selectedCellTypeLabel = new Label();
    private final Tooltip selectedCellTypeTooltip = new Tooltip();
    private final List<StatisticsHistoryChartView> statisticsHistoryChartViews = new ArrayList<>();
    private Consumer<GridCoordinate> agentSelectionHandler = NO_OP_AGENT_SELECTION_HANDLER;
    private @Nullable AgentOverviewView agentOverviewView;
    private @Nullable GC selectedGridCell;
    private @Nullable VBox selectedCellSection;
    private @Nullable NumberFormat integerFormat;
    private @Nullable List<StatisticsMetric<STA>> genericMetrics;
    private @Nullable List<MetricLabels> genericMetricLabels;
    private @Nullable ReadOnlyObjectProperty<@Nullable GC> selectedGridCellProperty;
    private @Nullable ChangeListener<@Nullable GC> selectedGridCellListener;

    protected AbstractObservationView(ObservationViewModel<ENT, GC, STA> viewModel,
                                      GridEntityDescriptorRegistry entityDescriptorRegistry) {
        this.viewModel = viewModel;
        this.entityDescriptorRegistry = entityDescriptorRegistry;
    }

    /**
     * Formats the ID of an agent in the same way as the agent overview.
     *
     * @param id the ID of the agent
     * @return the display text, e.g., {@code #3}
     */
    protected static String formatAgentId(long id) {
        return AgentOverviewView.formatAgentId(id);
    }

    /**
     * Formats a line of a cell tooltip with a named value.
     *
     * @param nameKey localization key of the name, which the observation view also uses
     * @param value   the display text of the value
     * @return the line, e.g., {@code Age: 12}
     */
    protected static String formatCellTooltipLine(String nameKey, String value) {
        return AppLocalization.getText(nameKey) + LABEL_SEPARATOR + " " + value;
    }

    protected static String unknownValue() {
        return AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_VALUE_UNKNOWN);
    }

    /**
     * Sets one shared tooltip on the name label and the value label if the bundle has a text for the key of the name
     * with the suffix {@value #TOOLTIP_KEY_SUFFIX}; otherwise, both labels stay unchanged.
     *
     * @param nameKey    localization key of the name
     * @param nameLabel  the label of the name
     * @param valueLabel the label of the current value
     */
    private static void setOptionalTooltip(String nameKey, Label nameLabel, Label valueLabel) {
        AppLocalization.getOptionalText(nameKey + TOOLTIP_KEY_SUFFIX).ifPresent(text -> {
            Tooltip sharedTooltip = new Tooltip(text);
            nameLabel.setTooltip(sharedTooltip);
            valueLabel.setTooltip(sharedTooltip);
        });
    }

    /**
     * Builds the observation UI region.
     *
     * @return root region for simulation observation
     */
    public abstract Region buildObservationRegion();

    /**
     * Initializes observation labels when the simulation has been created.
     */
    public final void initializeObservationLabels() {
        updateGridSectionLabels();
        updateObservationLabels();
    }

    /**
     * Releases listeners and bindings owned by the observation view.
     */
    public final void shutdownObservation() {
        if ((selectedGridCellProperty != null) && (selectedGridCellListener != null)) {
            selectedGridCellProperty.removeListener(selectedGridCellListener);
        }
        selectedGridCellProperty = null;
        selectedGridCellListener = null;
        selectedGridCell = null;

        for (StatisticsHistoryChartView chartView : statisticsHistoryChartViews) {
            chartView.shutdown();
        }
        statisticsHistoryChartViews.clear();

        if (agentOverviewView != null) {
            agentOverviewView.shutdown();
            agentOverviewView = null;
        }
        agentSelectionHandler = NO_OP_AGENT_SELECTION_HANDLER;
    }

    /**
     * Formats the text of the tooltip that the main view shows for the cell under the mouse pointer.
     *
     * <p>Called when the pointer reaches another cell while a cell can be selected. The default implementation returns
     * no text. Override to show a few important values of the cell with
     * {@link #formatCellTooltipText(GridCellView, String...)}.
     *
     * @param gridCell the cell under the mouse pointer
     * @return the text, or an empty result for no tooltip
     */
    protected Optional<String> formatCellTooltip(GC gridCell) {
        return Optional.empty();
    }

    /**
     * Wraps the given regions in a vertically stacked {@link VBox} inside a {@link ScrollPane}.
     * The scroll pane and its content are styled with the standard observation CSS classes.
     *
     * @param regions one or more regions to stack vertically inside the scroll pane
     * @return a styled {@link ScrollPane} containing all provided regions
     */
    protected final ScrollPane createObservationScrollPane(@Nullable Region... regions) {
        VBox content = new VBox();
        content.getStyleClass().add(FXStyleClasses.OBSERVATION_CONTENT_VBOX);

        for (Region region : regions) {
            if (region != null) {
                content.getChildren().add(region);
            }
        }

        ScrollPane observationScrollPane = new ScrollPane(content);
        observationScrollPane.getStyleClass().add(FXStyleClasses.OBSERVATION_SCROLLPANE);
        observationScrollPane.setFitToWidth(true);

        return observationScrollPane;
    }

    /**
     * Creates the standard grid section displaying the cell shape, the grid edge behavior, the grid size, and the
     * total cell count of the running simulation.
     * The values show the unknown placeholder until the simulation is initialized and after a reset.
     *
     * @return a VBox region containing the grid section
     */
    protected final VBox createGridSection() {
        setUnknownValues(cellShapeLabel, gridEdgeBehaviorLabel, gridSizeLabel, totalCellsLabel);

        return createObservationSection(
                SimulationLocalizationKeys.OBSERVATION_SECTION_GRID,
                new String[]{
                        CellShape.labelResourceKey(),
                        GridEdgeBehavior.labelResourceKey(),
                        SimulationLocalizationKeys.OBSERVATION_GRID_SIZE,
                        SimulationLocalizationKeys.OBSERVATION_GRID_TOTAL_CELLS
                },
                new Label[]{
                        cellShapeLabel,
                        gridEdgeBehaviorLabel,
                        gridSizeLabel,
                        totalCellsLabel
                }
        );
    }

    /**
     * Creates the standard status section displaying the current step count.
     *
     * @return a VBox region containing the status section
     */
    protected final VBox createStatusSection() {
        setUnknownValues(stepCountLabel);

        return createObservationSection(
                SimulationLocalizationKeys.OBSERVATION_SECTION_STATUS,
                new String[]{
                        SimulationLocalizationKeys.OBSERVATION_STEP
                },
                new Label[]{
                        stepCountLabel
                }
        );
    }

    /**
     * Formats the text of a cell tooltip with the name of the entity in the first line.
     *
     * @param gridCell   the cell whose entity is named
     * @param valueLines the lines below the name, created with {@link #formatCellTooltipLine(String, String)}
     * @return the text, or an empty result if the entity has no descriptor
     */
    protected final Optional<String> formatCellTooltipText(GC gridCell, String... valueLines) {
        return entityDescriptorRegistry.findByDescriptorId(gridCell.descriptorId())
                .map(descriptor -> Stream.concat(Stream.of(descriptor.name()), Arrays.stream(valueLines))
                        .collect(Collectors.joining(CELL_TOOLTIP_LINE_SEPARATOR)));
    }

    /**
     * Formats an integer value for the locale of the application.
     *
     * @param value the numeric value
     * @return the display text, e.g., {@code 1,234}
     */
    protected final String formatInteger(Number value) {
        return integerFormat().format(value);
    }

    /**
     * Sets the text of {@code valueLabel} to the locale-formatted integer representation of {@code value}.
     *
     * @param valueLabel the label whose text is updated
     * @param value      the numeric value to format and display
     */
    protected final void setFormattedIntegerValue(Label valueLabel, Number value) {
        valueLabel.setText(formatInteger(value));
    }

    /**
     * Sets the text of each provided label to the localized unknown-value placeholder.
     * Use this to reset labels to their initial indeterminate state.
     *
     * @param valueLabels one or more labels to reset
     */
    protected final void setUnknownValues(Label... valueLabels) {
        String unknown = unknownValue();
        for (Label valueLabel : valueLabels) {
            valueLabel.setText(unknown);
        }
    }

    /**
     * Registers a listener on the provided selected-cell property that calls
     * {@link #handleSelectedGridCellChanged(GridCellView)} whenever the selection changes.
     * Call this in the subclass constructor to wire up the standard cell-selection behavior.
     *
     * @param property selected-cell property to listen on
     */
    protected final void registerSelectedCellListener(ReadOnlyObjectProperty<@Nullable GC> property) {
        selectedGridCell = property.get();
        selectedGridCellProperty = property;
        selectedGridCellListener = (_, _, newCell) -> {
            selectedGridCell = newCell;
            handleSelectedGridCellChanged(newCell);
        };
        property.addListener(selectedGridCellListener);
    }

    /**
     * Handles a change of the selected grid cell. It is also called with the same cell when its entity may have
     * changed, e.g., after each step with a followed agent.
     *
     * <p>The default implementation updates the selected cell section visibility
     * and the standard coordinate and cell type labels; the cell type label shows the description of the
     * entity as its tooltip.
     * Override to add simulation-specific selected cell behavior.
     *
     * @param gridCell the selected grid cell, or {@code null} if no cell is selected
     */
    protected void handleSelectedGridCellChanged(@Nullable GC gridCell) {
        if (selectedCellSection != null) {
            boolean hasSelectedCell = (gridCell != null);
            selectedCellSection.setManaged(hasSelectedCell);
            selectedCellSection.setVisible(hasSelectedCell);

            if (hasSelectedCell) {
                selectedCellCoordinateLabel.setText(gridCell.coordinate().toDisplayString());
                entityDescriptorRegistry.findByDescriptorId(gridCell.entity().descriptorId())
                        .ifPresentOrElse(this::setSelectedCellType, this::clearSelectedCellType);
            } else {
                setUnknownValues(selectedCellCoordinateLabel);
                clearSelectedCellType();
            }
        }
    }

    /**
     * Creates a standard selected cell section displaying coordinate and cell type.
     * The standard coordinate and cell type labels are managed by this base class; visibility and
     * label values are updated by {@link #handleSelectedGridCellChanged(GridCellView)}.
     *
     * @return a VBox region containing the selected cell section with the standard labels
     */
    protected final VBox createSelectedCellSection() {
        return createExtendedSelectedCellSection(new String[0], new Label[0]);
    }

    /**
     * Creates an extended selected cell section with coordinate and cell type as the first two rows,
     * followed by the provided simulation-specific extra rows.
     * The section is stored internally; its visibility and the standard label values are managed by
     * {@link #handleSelectedGridCellChanged(GridCellView)}.
     *
     * <p>If the bundle has a text for a name key with the suffix {@value #TOOLTIP_KEY_SUFFIX}, the name and its value
     * show it as their tooltip.
     *
     * @param extraNameKeys    additional localization keys for the extra rows
     * @param extraValueLabels additional labels for the extra rows
     * @return a VBox region containing the extended selected cell section
     */
    protected final VBox createExtendedSelectedCellSection(String[] extraNameKeys, Label[] extraValueLabels) {
        String[] allNameKeys = new String[2 + extraNameKeys.length];
        allNameKeys[0] = SimulationLocalizationKeys.OBSERVATION_COORDINATE;
        allNameKeys[1] = SimulationLocalizationKeys.OBSERVATION_CELL_TYPE;
        System.arraycopy(extraNameKeys, 0, allNameKeys, 2, extraNameKeys.length);

        Label[] allValueLabels = new Label[2 + extraValueLabels.length];
        allValueLabels[0] = selectedCellCoordinateLabel;
        allValueLabels[1] = selectedCellTypeLabel;
        System.arraycopy(extraValueLabels, 0, allValueLabels, 2, extraValueLabels.length);

        selectedCellSection = createObservationSection(
                SimulationLocalizationKeys.OBSERVATION_SECTION_SELECTED_CELL,
                allNameKeys,
                allValueLabels
        );
        handleSelectedGridCellChanged(selectedGridCell);
        return selectedCellSection;
    }

    /**
     * Creates a titled metrics section displaying current values and running extrema for each metric.
     *
     * <p>When any metric tracks extrema, a "min" / "max" header row is prepended; step-count context
     * appears in a tooltip on each extremum value label on hover.
     * {@code updateObservationLabels()} refreshes all values.
     *
     * <p>If the bundle has a text for the label key of a metric with the suffix {@value #TOOLTIP_KEY_SUFFIX}, the name
     * and the current value show it as their tooltip.
     *
     * @param metrics ordered metric descriptors defining the row layout
     * @return a styled {@link VBox} containing the title and the metric grid
     */
    protected final VBox createGenericMetricSection(List<StatisticsMetric<STA>> metrics) {
        genericMetrics = List.copyOf(metrics);
        List<MetricLabels> labels = new ArrayList<>(metrics.size());
        genericMetricLabels = labels;

        GridPane grid = new GridPane();
        grid.getStyleClass().add(FXStyleClasses.OBSERVATION_GRIDPANE);

        ColumnConstraints nameColumn = new ColumnConstraints();
        nameColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().add(nameColumn);

        boolean hasMin = metrics.stream().anyMatch(m -> m.extremaMode().includesMinimum());
        boolean hasMax = metrics.stream().anyMatch(m -> m.extremaMode().includesMaximum());
        int minCol = 2;
        int maxCol = hasMin ? 3 : 2;
        if (hasMin) {
            addExtremumHeader(grid, SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MIN,
                    SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MIN_TOOLTIP, minCol);
        }
        if (hasMax) {
            addExtremumHeader(grid, SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MAX,
                    SimulationLocalizationKeys.OBSERVATION_EXTREMUM_MAX_TOOLTIP, maxCol);
        }
        int rowOffset = (hasMin || hasMax) ? 1 : 0;

        // Only the names shrink in a narrow region, so that the values are never cut off
        int lastValueCol = hasMax ? maxCol : (hasMin ? minCol : 1);
        for (int col = 1; col <= lastValueCol; col++) {
            ColumnConstraints valueColumn = new ColumnConstraints();
            valueColumn.setMinWidth(Region.USE_PREF_SIZE);
            grid.getColumnConstraints().add(valueColumn);
        }

        for (int i = 0; i < metrics.size(); i++) {
            StatisticsMetric<STA> metric = metrics.get(i);
            int row = i + rowOffset;

            Label nameLabel = new Label(AppLocalization.getText(metric.labelKey()) + LABEL_SEPARATOR);
            nameLabel.getStyleClass().add(FXStyleClasses.OBSERVATION_NAME_LABEL);
            nameLabel.setMaxWidth(Double.MAX_VALUE);
            nameLabel.setWrapText(true);

            Label currentLabel = createValueLabel();
            setOptionalTooltip(metric.labelKey(), nameLabel, currentLabel);

            grid.add(nameLabel, 0, row);
            grid.add(currentLabel, 1, row);
            GridPane.setHalignment(nameLabel, HPos.LEFT);
            GridPane.setHgrow(nameLabel, Priority.ALWAYS);
            GridPane.setHalignment(currentLabel, HPos.RIGHT);

            var mode = metric.extremaMode();
            ExtremumLabel minimum = mode.includesMinimum() ? createExtremumLabel(grid, minCol, row) : null;
            ExtremumLabel maximum = mode.includesMaximum() ? createExtremumLabel(grid, maxCol, row) : null;
            labels.add(new MetricLabels(currentLabel, minimum, maximum));
        }

        return createTitledSection(SimulationLocalizationKeys.OBSERVATION_SECTION_METRICS, grid);
    }

    /**
     * Creates the chart section for simulations that have at least one charted metric.
     * Must be called after {@link #createGenericMetricSection}, whose metrics define the charts.
     *
     * @return a {@link TitledPane} wrapping the history line charts, or {@code null} if no generic metric section
     * was created or none of its metrics is charted
     */
    protected final @Nullable TitledPane createChartSection() {
        if ((genericMetrics == null) ||
                genericMetrics.stream().noneMatch(m -> m.chartGroup() != StatisticsChartGroup.NONE)) {
            return null;
        }
        StatisticsHistoryChartView chartView = new StatisticsHistoryChartView(
                genericMetrics,
                viewModel.statisticsHistoryProperty());
        statisticsHistoryChartViews.add(chartView);
        return chartView.titledPane();
    }

    /**
     * Creates the collapsible section with the overview of all agents on the grid.
     *
     * <p>The main view model must have a provider for the rows; otherwise, the table stays empty.
     *
     * @param valueLabelKeys localization keys of the simulation-specific columns, in the order of the row values
     * @return a collapsed {@link TitledPane} wrapping the table of the agents
     */
    protected final TitledPane createAgentOverviewSection(List<String> valueLabelKeys) {
        AgentOverviewView overviewView = new AgentOverviewView(viewModel, valueLabelKeys,
                coordinate -> agentSelectionHandler.accept(coordinate));
        agentOverviewView = overviewView;
        return overviewView.titledPane();
    }

    /**
     * Sets the handler that is called when the user selects an agent in the agent overview; replaces any previous
     * handler.
     *
     * @param handler receives the coordinate of the selected agent
     */
    final void setAgentSelectionHandler(Consumer<GridCoordinate> handler) {
        agentSelectionHandler = handler;
    }

    /**
     * Updates the step count and the generic metrics section with the latest statistics and extrema, and the selected
     * cell section with the current values of the selected cell.
     * Called by {@link #initializeObservationLabels()} on simulation creation and by the main view
     * whenever a step has been executed or a user action has changed the simulation state.
     */
    final void updateObservationLabels() {
        updateStatusSectionLabel();
        updateGenericMetricSection();
        // The listener is not notified when a followed agent stays on its cell
        if (selectedGridCell != null) {
            handleSelectedGridCellChanged(selectedGridCell);
        }
    }

    final boolean hasSelectedGridCellListener() {
        return selectedGridCellListener != null;
    }

    private void setSelectedCellType(GridEntityDescriptor descriptor) {
        selectedCellTypeLabel.setText(descriptor.name());
        selectedCellTypeTooltip.setText(descriptor.description());
        selectedCellTypeLabel.setTooltip(selectedCellTypeTooltip);
    }

    private void clearSelectedCellType() {
        setUnknownValues(selectedCellTypeLabel);
        selectedCellTypeLabel.setTooltip(null);
    }

    private void updateGridSectionLabels() {
        Optional<STA> statistics = viewModel.getStatistics();
        if (statistics.isPresent()) {
            GridStructure structure = statistics.get().gridStructure();
            GridSize size = structure.size();
            cellShapeLabel.setText(AppLocalization.getText(structure.cellShape().resourceKey()));
            gridEdgeBehaviorLabel.setText(
                    AppLocalization.getText(structure.topology().gridEdgeBehavior().resourceKey()));
            gridSizeLabel.setText(AppLocalization.getFormattedText(
                    SimulationLocalizationKeys.OBSERVATION_GRID_SIZE_VALUE, size.width(), size.height()));
            setFormattedIntegerValue(totalCellsLabel, statistics.get().totalCells());
        } else {
            setUnknownValues(cellShapeLabel, gridEdgeBehaviorLabel, gridSizeLabel, totalCellsLabel);
        }
    }

    private void updateStatusSectionLabel() {
        Optional<STA> statistics = viewModel.getStatistics();
        if (statistics.isPresent()) {
            setFormattedIntegerValue(stepCountLabel, statistics.get().stepCount());
        } else {
            setUnknownValues(stepCountLabel);
        }
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    private void updateGenericMetricSection() {
        if ((genericMetrics == null) || (genericMetricLabels == null)) {
            return;
        }
        Optional<STA> statistics = viewModel.getStatistics();
        StatisticsExtrema extrema = viewModel.getStatisticsExtrema();
        String unknown = unknownValue();
        String atStep = AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_EXTREMUM_AT_STEP);
        for (int i = 0; i < genericMetrics.size(); i++) {
            StatisticsMetric<STA> metric = genericMetrics.get(i);
            MetricLabels rowLabels = genericMetricLabels.get(i);
            if (statistics.isPresent()) {
                double currentValue = metric.extractor().applyAsDouble(statistics.get());
                if (Double.isFinite(currentValue)) {
                    setFormattedIntegerValue(rowLabels.currentLabel(), (int) currentValue);
                } else {
                    rowLabels.currentLabel().setText(unknown);
                }
            } else {
                rowLabels.currentLabel().setText(unknown);
            }
            ExtremumLabel minimum = rowLabels.minimum();
            if (minimum != null) {
                updateExtremumLabel(minimum, extrema.minimumValues().get(metric.key()), unknown, atStep);
            }
            ExtremumLabel maximum = rowLabels.maximum();
            if (maximum != null) {
                updateExtremumLabel(maximum, extrema.maximumValues().get(metric.key()), unknown, atStep);
            }
        }
    }

    private void updateExtremumLabel(ExtremumLabel extremumLabel, @Nullable StatisticsExtremum extremum,
                                     String unknown, String atStep) {
        Label label = extremumLabel.label();
        if (extremum != null) {
            setFormattedIntegerValue(label, extremum.intValue());
            extremumLabel.tooltip().setText(atStep + " " + formatInteger(extremum.stepCount()));
            label.setTooltip(extremumLabel.tooltip());
        } else {
            label.setText(unknown);
            label.setTooltip(null);
        }
    }

    /**
     * Creates a titled observation section as a {@link VBox} containing a two-column {@link GridPane}.
     * Each row pairs a localized name label (left-aligned, followed by a colon) with a value label (right-aligned,
     * expanding).
     * {@code nameKeys} and {@code valueLabels} must have the same length.
     *
     * @param titleKey    localization key for the section title
     * @param nameKeys    localization keys for the row name labels, one per row
     * @param valueLabels pre-created value labels to place in the right column, one per row
     * @return a styled {@link VBox} containing the title and the name/value grid
     * @throws IllegalArgumentException if {@code nameKeys} and {@code valueLabels} differ in length
     */
    private VBox createObservationSection(String titleKey, String[] nameKeys, Label[] valueLabels) {
        if (nameKeys.length != valueLabels.length) {
            throw new IllegalArgumentException("nameKeys and valueLabels must have the same length, but was: "
                    + "nameKeys.length=" + nameKeys.length + ", valueLabels.length=" + valueLabels.length);
        }

        GridPane grid = new GridPane();
        grid.getStyleClass().add(FXStyleClasses.OBSERVATION_GRIDPANE);

        ColumnConstraints nameColumn = new ColumnConstraints();
        ColumnConstraints valueColumn = new ColumnConstraints();
        valueColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(nameColumn, valueColumn);

        for (int i = 0; i < nameKeys.length; i++) {
            Label nameLabel = new Label(AppLocalization.getText(nameKeys[i]) + LABEL_SEPARATOR);
            nameLabel.getStyleClass().add(FXStyleClasses.OBSERVATION_NAME_LABEL);
            valueLabels[i].getStyleClass().add(FXStyleClasses.OBSERVATION_VALUE_LABEL);
            valueLabels[i].setMaxWidth(Double.MAX_VALUE);
            valueLabels[i].setAlignment(Pos.CENTER_RIGHT);
            setOptionalTooltip(nameKeys[i], nameLabel, valueLabels[i]);

            grid.add(nameLabel, 0, i);
            grid.add(valueLabels[i], 1, i);

            GridPane.setHalignment(nameLabel, HPos.LEFT);
            GridPane.setHalignment(valueLabels[i], HPos.RIGHT);
            GridPane.setHgrow(valueLabels[i], Priority.ALWAYS);
        }

        return createTitledSection(titleKey, grid);
    }

    private VBox createTitledSection(String titleKey, GridPane grid) {
        VBox section = new VBox();
        section.getStyleClass().add(FXStyleClasses.OBSERVATION_SECTION_VBOX);

        Label titleLabel = new Label(AppLocalization.getText(titleKey));
        titleLabel.getStyleClass().add(FXStyleClasses.OBSERVATION_SECTION_TITLE_LABEL);
        section.getChildren().addAll(titleLabel, grid);

        return section;
    }

    private void addExtremumHeader(GridPane grid, String titleKey, String tooltipKey, int column) {
        Label header = new Label(AppLocalization.getText(titleKey));
        header.setTooltip(new Tooltip(AppLocalization.getText(tooltipKey)));
        header.getStyleClass().add(FXStyleClasses.OBSERVATION_EXTREMUM_HEADER_LABEL);
        grid.add(header, column, 0);
        GridPane.setHalignment(header, HPos.RIGHT);
    }

    private Label createValueLabel() {
        Label label = new Label();
        label.getStyleClass().add(FXStyleClasses.OBSERVATION_VALUE_LABEL);
        label.setAlignment(Pos.CENTER_RIGHT);
        setUnknownValues(label);
        return label;
    }

    private ExtremumLabel createExtremumLabel(GridPane grid, int column, int row) {
        Label label = createValueLabel();
        grid.add(label, column, row);
        GridPane.setHalignment(label, HPos.RIGHT);
        return new ExtremumLabel(label, new Tooltip());
    }

    private NumberFormat integerFormat() {
        if (integerFormat == null) {
            integerFormat = NumberFormat.getIntegerInstance(AppLocalization.locale());
        }
        return integerFormat;
    }

    /**
     * Labels of one metric row.
     *
     * @param currentLabel the label of the current value
     * @param minimum      the label of the minimum, or {@code null} if the metric tracks no minimum
     * @param maximum      the label of the maximum, or {@code null} if the metric tracks no maximum
     */
    private record MetricLabels(
            Label currentLabel,
            @Nullable ExtremumLabel minimum,
            @Nullable ExtremumLabel maximum) {
    }

    private record ExtremumLabel(Label label, Tooltip tooltip) {
    }

}
