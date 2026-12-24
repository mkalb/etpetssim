package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Collapsible section with a table of all agents on the grid.
 *
 * <p>The rows come from {@link ObservationViewModel#agentRowsProperty()}, which is filled only while the section is
 * expanded. The table marks the row of {@link ObservationViewModel#selectedAgentIdProperty()}. Rows can be selected
 * only while {@link ObservationViewModel#agentSelectionEnabledProperty()} is {@code true}; the table can always be
 * scrolled and sorted.
 */
final class AgentOverviewView {

    private static final double ID_COLUMN_WIDTH = 70.0d;
    private static final double STATUS_COLUMN_WIDTH = 80.0d;
    private static final double VALUE_COLUMN_WIDTH = 130.0d;

    private final ObservationViewModel<?, ?, ?> viewModel;
    private final Consumer<GridCoordinate> selectionHandler;
    private final NumberFormat integerFormat = NumberFormat.getIntegerInstance(AppLocalization.locale());
    private final String unknownText = AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_VALUE_UNKNOWN);
    private final TableView<AgentOverviewRow> table = new TableView<>();
    private final TableView.TableViewSelectionModel<AgentOverviewRow> selectionModel = table.getSelectionModel();
    private final Label hintLabel = new Label(
            AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_AGENTS_HINT));
    private final Region emptyPlaceholder = new Region();
    private final TitledPane titledPane;
    private final ChangeListener<List<AgentOverviewRow>> rowsListener;
    private final ChangeListener<Boolean> rowsPendingListener;
    private final ChangeListener<@Nullable Long> selectedAgentIdListener;
    /**
     * Whether the view itself changes the selection of the table, which must not select a cell.
     */
    private boolean selectionUpdating;

    /**
     * Creates a collapsed section.
     *
     * @param viewModel        the view model that provides the rows
     * @param valueLabelKeys   the localization keys of the simulation-specific columns, in the order of
     *                         {@link AgentOverviewRow#values()}
     * @param selectionHandler receives the coordinate of an agent when the user selects its row
     */
    AgentOverviewView(ObservationViewModel<?, ?, ?> viewModel,
                      List<String> valueLabelKeys,
                      Consumer<GridCoordinate> selectionHandler) {
        this.viewModel = viewModel;
        this.selectionHandler = selectionHandler;

        hintLabel.getStyleClass().add(FXStyleClasses.OBSERVATION_AGENT_HINT_LABEL);
        hintLabel.setWrapText(true);

        table.getStyleClass().add(FXStyleClasses.OBSERVATION_AGENT_TABLEVIEW);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setRowFactory(_ -> createRow());
        addColumns(valueLabelKeys);
        registerSelectionFilters();
        selectionModel.selectedItemProperty().addListener((_, _, row) -> handleRowSelected(row));

        String title = AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_AGENTS);
        table.setAccessibleText(title);
        titledPane = FXComponentFactory.createSectionPane(title, table, FXStyleClasses.OBSERVATION_TITLEDPANE);
        titledPane.setExpanded(false);
        titledPane.expandedProperty().bindBidirectional(viewModel.agentOverviewExpandedProperty());

        rowsListener = (_, _, rows) -> updateRows(rows);
        rowsPendingListener = (_, _, pending) -> updatePlaceholder(pending);
        viewModel.agentRowsProperty().addListener(rowsListener);
        viewModel.agentRowsPendingProperty().addListener(rowsPendingListener);
        selectedAgentIdListener = (_, _, _) -> handleSelectedAgentChanged();
        viewModel.selectedAgentIdProperty().addListener(selectedAgentIdListener);
        updateRows(viewModel.agentRowsProperty().get());
        updatePlaceholder(viewModel.agentRowsPendingProperty().get());
    }

    /**
     * Formats the ID of an agent; IDs are identifiers, not quantities, so they have no grouping separators.
     *
     * @param id the ID of the agent
     * @return the display text, e.g., {@code #3}
     */
    static String formatAgentId(long id) {
        return "#" + id;
    }

    /**
     * Creates a comparator of a value column. Equal values are ordered by ID, so that an update of the rows does not
     * change their order; unknown values are lower than all others.
     *
     * @param valueIndex the index of the column in {@link AgentOverviewRow#values()}
     * @return the comparator of the rows
     */
    private static Comparator<AgentOverviewRow> createValueComparator(int valueIndex) {
        Comparator<@Nullable Integer> valueComparator = Comparator.nullsFirst(Comparator.naturalOrder());
        return Comparator
                .comparing((AgentOverviewRow row) -> row.values().get(valueIndex), valueComparator)
                .thenComparingLong(AgentOverviewRow::id);
    }

    private static boolean isInTableRow(EventTarget target) {
        Node node = (target instanceof Node targetNode) ? targetNode : null;
        while ((node != null) && !(node instanceof TableRow<?>)) {
            node = node.getParent();
        }
        return node != null;
    }

    private static boolean isSelectionKey(KeyCode keyCode) {
        return keyCode.isNavigationKey() || (keyCode == KeyCode.SPACE) || (keyCode == KeyCode.A);
    }

    void shutdown() {
        titledPane.expandedProperty().unbindBidirectional(viewModel.agentOverviewExpandedProperty());
        viewModel.agentRowsProperty().removeListener(rowsListener);
        viewModel.agentRowsPendingProperty().removeListener(rowsPendingListener);
        viewModel.selectedAgentIdProperty().removeListener(selectedAgentIdListener);
        updateRows(List.of());
    }

    TitledPane titledPane() {
        return titledPane;
    }

    TableView<AgentOverviewRow> table() {
        return table;
    }

    private void addColumns(List<String> valueLabelKeys) {
        TableColumn<AgentOverviewRow, AgentOverviewRow> idColumn = createColumn(
                SimulationLocalizationKeys.OBSERVATION_AGENTS_ID, ID_COLUMN_WIDTH, Pos.CENTER_RIGHT,
                row -> formatAgentId(row.id()), Comparator.comparingLong(AgentOverviewRow::id));
        table.getColumns().add(idColumn);
        table.getColumns().add(createColumn(
                SimulationLocalizationKeys.OBSERVATION_AGENTS_STATUS, STATUS_COLUMN_WIDTH, Pos.CENTER_LEFT,
                row -> AppLocalization.getText(row.statusKey()),
                Comparator.comparing(AgentOverviewRow::statusKey).thenComparingLong(AgentOverviewRow::id)));
        for (int i = 0; i < valueLabelKeys.size(); i++) {
            int valueIndex = i;
            table.getColumns().add(createColumn(
                    valueLabelKeys.get(i), VALUE_COLUMN_WIDTH, Pos.CENTER_RIGHT,
                    row -> formatValue(row.values().get(valueIndex)),
                    createValueComparator(valueIndex)));
        }
        table.getSortOrder().add(idColumn);
    }

    private TableColumn<AgentOverviewRow, AgentOverviewRow> createColumn(String titleKey,
                                                                         double width,
                                                                         Pos alignment,
                                                                         Function<AgentOverviewRow, String> formatter,
                                                                         Comparator<AgentOverviewRow> comparator) {
        TableColumn<AgentOverviewRow, AgentOverviewRow> column = new TableColumn<>(AppLocalization.getText(titleKey));
        column.setPrefWidth(width);
        column.setReorderable(false);
        column.setCellValueFactory(features -> new ReadOnlyObjectWrapper<>(features.getValue()));
        column.setCellFactory(_ -> new FormattedTableCell(formatter, alignment));
        column.setComparator(comparator);
        return column;
    }

    private TableRow<AgentOverviewRow> createRow() {
        TableRow<AgentOverviewRow> tableRow = new TableRow<>();
        // A click on the marked row does not change the selection, but must bring its agent into view again
        tableRow.setOnMouseClicked(_ -> {
            if (viewModel.agentSelectionEnabledProperty().get() && !tableRow.isEmpty() && tableRow.isSelected()) {
                handleRowSelected(tableRow.getItem());
            }
        });
        return tableRow;
    }

    /**
     * Registers filters that keep the mouse and the keyboard from selecting a row while no cell can be selected. The
     * table is not disabled instead, because it must still scroll and sort.
     */
    private void registerSelectionFilters() {
        EventHandler<MouseEvent> mouseFilter = event -> {
            if (!viewModel.agentSelectionEnabledProperty().get() && isInTableRow(event.getTarget())) {
                event.consume();
            }
        };
        table.addEventFilter(MouseEvent.MOUSE_PRESSED, mouseFilter);
        table.addEventFilter(MouseEvent.MOUSE_RELEASED, mouseFilter);
        table.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!viewModel.agentSelectionEnabledProperty().get() && isSelectionKey(event.getCode())) {
                event.consume();
            }
        });
    }

    private String formatValue(@Nullable Integer value) {
        return (value == null) ? unknownText : integerFormat.format(value);
    }

    private void handleRowSelected(@Nullable AgentOverviewRow row) {
        if (selectionUpdating) {
            return;
        }
        if (row != null) {
            selectionHandler.accept(row.coordinate());
        } else if (viewModel.getSelectedAgentId() != null) {
            // The user removed the mark (e.g., with Ctrl and a click), but the cell of the agent is still selected
            Platform.runLater(this::markSelectedRow);
        }
    }

    /**
     * Marks the row of the selected agent and scrolls the table to it, unless the row is already marked.
     */
    private void handleSelectedAgentChanged() {
        AgentOverviewRow previousRow = selectionModel.getSelectedItem();
        markSelectedRow();
        if (!selectionModel.isEmpty() && !selectionModel.getSelectedItem().equals(previousRow)) {
            table.scrollTo(selectionModel.getSelectedIndex());
        }
    }

    private void updateRows(List<AgentOverviewRow> rows) {
        boolean rowMarked = !selectionModel.isEmpty();
        List<AgentOverviewRow> sortedRows = new ArrayList<>(rows);
        Comparator<AgentOverviewRow> comparator = table.getComparator();
        if (comparator != null) {
            sortedRows.sort(comparator);
        }
        selectionUpdating = true;
        try {
            selectionModel.clearSelection();
            table.getItems().setAll(sortedRows);
        } finally {
            selectionUpdating = false;
        }
        markSelectedRow();
        // Other updates keep the scroll position
        if (!rowMarked && !selectionModel.isEmpty()) {
            table.scrollTo(selectionModel.getSelectedIndex());
        }
    }

    private void updatePlaceholder(boolean rowsPending) {
        table.setPlaceholder(rowsPending ? hintLabel : emptyPlaceholder);
    }

    private void markSelectedRow() {
        AgentOverviewRow row = findSelectedRow();
        selectionUpdating = true;
        try {
            if (row == null) {
                selectionModel.clearSelection();
            } else if (!row.equals(selectionModel.getSelectedItem())) {
                selectionModel.clearAndSelect(table.getItems().indexOf(row));
            }
        } finally {
            selectionUpdating = false;
        }
    }

    private @Nullable AgentOverviewRow findSelectedRow() {
        Long selectedAgentId = viewModel.getSelectedAgentId();
        if (selectedAgentId == null) {
            return null;
        }
        for (AgentOverviewRow row : table.getItems()) {
            if (row.id() == selectedAgentId) {
                return row;
            }
        }
        return null;
    }

    private static final class FormattedTableCell extends TableCell<AgentOverviewRow, AgentOverviewRow> {

        private final Function<AgentOverviewRow, String> formatter;

        private FormattedTableCell(Function<AgentOverviewRow, String> formatter, Pos alignment) {
            this.formatter = formatter;
            setAlignment(alignment);
        }

        @Override
        protected void updateItem(AgentOverviewRow item, boolean empty) {
            super.updateItem(item, empty);
            // JavaFX passes null as the item of an empty cell
            setText(empty ? null : formatter.apply(item));
        }

    }

}
