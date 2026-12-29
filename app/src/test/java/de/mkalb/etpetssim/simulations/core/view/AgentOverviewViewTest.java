package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLocalizationKeys;
import de.mkalb.etpetssim.core.AppResources;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.conway.model.ConwayStatistics;
import de.mkalb.etpetssim.simulations.conway.model.entity.ConwayEntity;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.event.Event;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class AgentOverviewViewTest {

    private static final String STATUS_KEY = "snake.observation.status.alive";
    private static final List<String> VALUE_LABEL_KEYS =
            List.of("etpets.observation.age", "etpets.observation.currentenergy");
    private static final int ROW_COUNT = 100;
    private static final int VISIBLE_ROW_COUNT = 8;

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static AgentOverviewRow createRow(int id, Integer age, Integer energy) {
        return new AgentOverviewRow(id, new GridCoordinate(id, 0), STATUS_KEY, Arrays.asList(age, energy));
    }

    private static List<AgentOverviewRow> createRows(int energyOffset) {
        return IntStream.rangeClosed(1, ROW_COUNT)
                .mapToObj(id -> createRow(id, id, energyOffset - id))
                .toList();
    }

    private static List<Long> ids(Fixture fixture) {
        return fixture.view().table().getItems().stream().map(AgentOverviewRow::id).toList();
    }

    private static Fixture createFixture() {
        var viewModel = new ObservationViewModel<ConwayEntity, GridCell<ConwayEntity>, ConwayStatistics>();
        List<GridCoordinate> selections = new ArrayList<>();
        var view = new AgentOverviewView(viewModel, VALUE_LABEL_KEYS, selections::add);
        Scene scene = new Scene(view.titledPane(), 440.0d, 300.0d);
        scene.getStylesheets().add(AppResources.getCssUrl("scene.css").orElseThrow());
        view.titledPane().setAnimated(false);
        return new Fixture(viewModel, view, selections);
    }

    private static Fixture createExpandedFixture(List<AgentOverviewRow> rows) {
        Fixture fixture = createFixture();
        fixture.viewModel().agentOverviewExpandedProperty().set(true);
        fixture.viewModel().setAgentRows(rows);
        layout(fixture);
        return fixture;
    }

    private static void layout(Fixture fixture) {
        fixture.view().titledPane().applyCss();
        fixture.view().titledPane().layout();
    }

    private static ScrollBar verticalScrollBar(Fixture fixture) {
        return fixture.view().table().lookupAll(".scroll-bar").stream()
                .map(ScrollBar.class::cast)
                .filter(scrollBar -> scrollBar.getOrientation() == Orientation.VERTICAL)
                .findFirst()
                .orElseThrow();
    }

    private static TableRow<?> tableRow(Fixture fixture, int index) {
        return fixture.view().table().lookupAll(".table-row-cell").stream()
                .map(node -> (TableRow<?>) assertInstanceOf(TableRow.class, node))
                .filter(row -> row.getIndex() == index)
                .findFirst()
                .orElseThrow();
    }

    private static Node tableCell(Fixture fixture, int rowIndex) {
        return tableRow(fixture, rowIndex).lookup(".table-cell");
    }

    private static int firstVisibleRowIndex(Fixture fixture) {
        return assertInstanceOf(VirtualFlow.class, fixture.view().table().lookup(".virtual-flow"))
                .getFirstVisibleCell().getIndex();
    }

    private static void click(Node node) {
        click(node, false);
    }

    private static void click(Node node, boolean controlDown) {
        Point2D point = node.localToScene(5.0d, 5.0d);
        for (var eventType : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED)) {
            Event.fireEvent(node, new MouseEvent(eventType, point.getX(), point.getY(), point.getX(),
                    point.getY(), MouseButton.PRIMARY, 1, false, controlDown, false, false,
                    eventType == MouseEvent.MOUSE_PRESSED, false, false, false, false, true, null));
        }
    }

    @Test
    void testConstructor() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();

            assertAll(
                    () -> assertFalse(fixture.view().titledPane().isExpanded()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_AGENTS),
                            fixture.view().titledPane().getText()),
                    () -> assertEquals(AppLocalization.getText(AppLocalizationKeys.SIMULATION_SECTION_ROLE),
                            fixture.view().titledPane().getAccessibleRoleDescription()),
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_SECTION_AGENTS),
                            fixture.view().table().getAccessibleText()),
                    () -> assertEquals(List.of("ID", "Status", "Age", "Energy"),
                            fixture.view().table().getColumns().stream().map(TableColumn::getText).toList())
            );
        });
    }

    @Test
    void testConstructorBindsExpandedState() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();

            fixture.view().titledPane().setExpanded(true);

            assertTrue(fixture.viewModel().isAgentOverviewExpanded());
        });
    }

    @Test
    void testFormatAgentId() {
        assertEquals("#12345", AgentOverviewView.formatAgentId(12_345L));
    }

    @Test
    void testShutdownReleasesRowsAndListeners() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));

            fixture.view().shutdown();
            fixture.viewModel().setAgentRows(createRows(600));

            assertEquals(List.of(), ids(fixture));
        });
    }

    @Test
    void testHandleSelectedAgentChangedMarksRowWithoutSelectingCell() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.viewModel().setAgentSelectionEnabled(true);
            var selectionModel = fixture.view().table().getSelectionModel();

            fixture.viewModel().setSelectedAgentId(60L);
            layout(fixture);
            AgentOverviewRow markedRow = selectionModel.getSelectedItem();
            double scrollValueAfterMark = verticalScrollBar(fixture).getValue();
            fixture.viewModel().setAgentRows(createRows(700));
            AgentOverviewRow markedRowAfterUpdate = selectionModel.getSelectedItem();
            fixture.viewModel().setSelectedAgentId(null);

            assertAll(
                    () -> assertEquals(createRow(60, 60, 440), markedRow),
                    () -> assertTrue(scrollValueAfterMark > 0.0d),
                    () -> assertEquals(createRow(60, 60, 640), markedRowAfterUpdate),
                    () -> assertTrue(selectionModel.isEmpty()),
                    () -> assertEquals(List.of(), fixture.selections())
            );
        });
    }

    @Test
    void testCreateRowHandlesClickOnMarkedRow() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.viewModel().setAgentSelectionEnabled(true);
            fixture.viewModel().setSelectedAgentId(1L);
            layout(fixture);

            click(tableRow(fixture, 0));
            fixture.viewModel().setAgentSelectionEnabled(false);
            click(tableRow(fixture, 0));

            assertEquals(List.of(new GridCoordinate(1, 0)), fixture.selections());
        });
    }

    @Test
    void testRegisterSelectionFiltersBlocksMouseAndKeyboard() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));

            click(tableCell(fixture, 1));
            Event.fireEvent(fixture.view().table(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.DOWN, false, false, false, false));
            List<GridCoordinate> selectionsWhileDisabled = List.copyOf(fixture.selections());
            fixture.view().table().getSortOrder().setAll(List.of(fixture.view().table().getColumns().getLast()));
            long firstIdAfterSort = ids(fixture).getFirst();
            fixture.viewModel().setAgentSelectionEnabled(true);
            layout(fixture);
            click(tableCell(fixture, 1));

            assertAll(
                    () -> assertEquals(List.of(), selectionsWhileDisabled),
                    () -> assertEquals(ROW_COUNT, firstIdAfterSort),
                    () -> assertEquals(new GridCoordinate(ROW_COUNT - 1, 0), fixture.selections().getFirst())
            );
        });
    }

    @Test
    void testHandleRowSelected() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.viewModel().setAgentSelectionEnabled(true);

            fixture.view().table().getSelectionModel().select(2);

            assertEquals(List.of(new GridCoordinate(3, 0)), fixture.selections());
        });
    }

    @Test
    void testHandleRowSelectedIgnoresSorting() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.viewModel().setAgentSelectionEnabled(true);
            fixture.viewModel().setSelectedAgentId(3L);

            fixture.view().table().getSortOrder().setAll(List.of(fixture.view().table().getColumns().getLast()));

            assertAll(
                    () -> assertEquals(3L, fixture.view().table().getSelectionModel().getSelectedItem().id()),
                    () -> assertEquals(List.of(), fixture.selections())
            );
        });
    }

    @Test
    void testHandleRowSelectedRestoresMarkAfterControlClick() {
        Fixture fixture = FXTestSupport.supplyAndWaitNonNull(() -> createExpandedFixture(createRows(500)));
        var selectionModel = fixture.view().table().getSelectionModel();

        FXTestSupport.runAndWait(() -> {
            fixture.viewModel().setAgentSelectionEnabled(true);
            fixture.viewModel().setSelectedAgentId(1L);
            layout(fixture);
            click(tableCell(fixture, 0), true);
            assertTrue(selectionModel.isEmpty());
        });

        FXTestSupport.runAndWait(() -> assertAll(
                () -> assertEquals(createRow(1, 1, 499), selectionModel.getSelectedItem()),
                () -> assertEquals(List.of(), fixture.selections())
        ));
    }

    @Test
    void testUpdateRowsShowsFormattedValues() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(List.of(createRow(1, 1_234, 5), createRow(2, null, null)));

            List<String> texts = fixture.view().table().lookupAll(".table-cell").stream()
                    .map(node -> assertInstanceOf(TableCell.class, node))
                    .filter(cell -> !cell.isEmpty())
                    .map(Labeled::getText)
                    .toList();

            assertAll(
                    () -> assertEquals(8, texts.size()),
                    () -> assertTrue(texts.containsAll(List.of("#1", "#2", "Alive", "1,234", "5", "-")),
                            texts::toString)
            );
        });
    }

    @Test
    void testUpdateRowsKeepsSortOrder() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(
                    List.of(createRow(1, 1, 20), createRow(2, 1, null), createRow(3, 1, 30)));
            List<Long> initialIds = ids(fixture);
            var energyColumn = fixture.view().table().getColumns().getLast();
            energyColumn.setSortType(TableColumn.SortType.DESCENDING);
            fixture.view().table().getSortOrder().setAll(List.of(energyColumn));
            List<Long> sortedIds = ids(fixture);

            fixture.viewModel().setAgentRows(List.of(createRow(1, 2, 40), createRow(2, 2, null), createRow(3, 2, 30)));

            assertAll(
                    () -> assertEquals(List.of(1L, 2L, 3L), initialIds),
                    () -> assertEquals(List.of(3L, 1L, 2L), sortedIds),
                    () -> assertEquals(List.of(1L, 3L, 2L), ids(fixture)),
                    () -> assertEquals(List.of(energyColumn), fixture.view().table().getSortOrder())
            );
        });
    }

    @Test
    void testUpdateRowsKeepsScrollPosition() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.view().table().scrollTo(50);
            layout(fixture);
            double valueBefore = verticalScrollBar(fixture).getValue();

            fixture.viewModel().setAgentSelectionEnabled(true);
            fixture.viewModel().setAgentRows(createRows(600));
            fixture.viewModel().setAgentSelectionEnabled(false);
            layout(fixture);

            assertAll(
                    () -> assertTrue(valueBefore > 0.0d),
                    () -> assertEquals(valueBefore, verticalScrollBar(fixture).getValue(), 1.0e-6)
            );
        });
    }

    @Test
    void testUpdateRowsKeepsMarkAndScrollPositionWhenAgentMoves() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.viewModel().setSelectedAgentId(2L);
            fixture.view().table().scrollTo(50);
            layout(fixture);
            List<AgentOverviewRow> movedRows = createRows(500).stream()
                    .map(row -> new AgentOverviewRow(row.id(), new GridCoordinate(row.coordinate().x() + 1, 0),
                            row.statusKey(), row.values()))
                    .toList();

            fixture.viewModel().setAgentRows(movedRows);
            layout(fixture);

            assertAll(
                    () -> assertEquals(movedRows.get(1), fixture.view().table().getSelectionModel().getSelectedItem()),
                    () -> assertEquals(50, firstVisibleRowIndex(fixture))
            );
        });
    }

    @Test
    void testUpdateRowsKeepsFirstVisibleRowWhenRowCountChanges() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(createRows(500));
            fixture.view().table().scrollTo(50);
            layout(fixture);
            int indexBefore = firstVisibleRowIndex(fixture);

            fixture.viewModel().setAgentRows(createRows(500).subList(0, ROW_COUNT - 20));
            layout(fixture);
            int indexWithFewerRows = firstVisibleRowIndex(fixture);
            fixture.viewModel().setAgentRows(createRows(500));
            layout(fixture);

            assertAll(
                    () -> assertEquals(50, indexBefore),
                    () -> assertEquals(50, indexWithFewerRows),
                    () -> assertEquals(50, firstVisibleRowIndex(fixture))
            );
        });
    }

    @Test
    void testUpdateRowsKeepsOrderOfEqualValues() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createExpandedFixture(
                    List.of(createRow(1, 1, 30), createRow(2, 1, 10), createRow(3, 1, 20)));
            var columns = fixture.view().table().getColumns();
            fixture.view().table().getSortOrder().setAll(List.of(columns.getLast()));
            fixture.view().table().getSortOrder().setAll(List.of(columns.get(1)));
            List<Long> idsSortedByStatus = ids(fixture);
            fixture.view().table().getSortOrder().setAll(List.of(columns.getLast()));
            fixture.view().table().getSortOrder().setAll(List.of(columns.get(2)));
            List<Long> idsSortedByAge = ids(fixture);

            fixture.viewModel().setAgentRows(
                    List.of(createRow(1, 2, 30), createRow(2, 2, 10), createRow(3, 2, 20)));

            assertAll(
                    () -> assertEquals(List.of(1L, 2L, 3L), idsSortedByStatus),
                    () -> assertEquals(List.of(1L, 2L, 3L), idsSortedByAge),
                    () -> assertEquals(List.of(1L, 2L, 3L), ids(fixture))
            );
        });
    }

    @Test
    void testUpdateRowsScrollsToRowMarkedOnExpanding() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();
            fixture.viewModel().setAgentSelectionEnabled(true);
            fixture.viewModel().setSelectedAgentId(60L);

            fixture.view().titledPane().setExpanded(true);
            fixture.viewModel().setAgentRows(createRows(500));
            layout(fixture);
            int firstVisibleIndex = firstVisibleRowIndex(fixture);

            assertAll(
                    () -> assertEquals(60L, fixture.view().table().getSelectionModel().getSelectedItem().id()),
                    () -> assertTrue((firstVisibleIndex <= 59) && (59 < (firstVisibleIndex + VISIBLE_ROW_COUNT)),
                            () -> "First visible row: " + firstVisibleIndex),
                    () -> assertEquals(List.of(), fixture.selections())
            );
        });
    }

    @Test
    void testUpdatePlaceholderShowsHintWhileRowsArePending() {
        FXTestSupport.runAndWait(() -> {
            Fixture fixture = createFixture();

            fixture.viewModel().setAgentRowsPending(true);
            Node pendingPlaceholder = fixture.view().table().getPlaceholder();
            fixture.viewModel().setAgentRows(List.of());

            assertAll(
                    () -> assertEquals(AppLocalization.getText(SimulationLocalizationKeys.OBSERVATION_AGENTS_HINT),
                            assertInstanceOf(Label.class, pendingPlaceholder).getText()),
                    () -> assertFalse(fixture.view().table().getPlaceholder() instanceof Label)
            );
        });
    }

    private record Fixture(
            ObservationViewModel<ConwayEntity, GridCell<ConwayEntity>, ConwayStatistics> viewModel,
            AgentOverviewView view,
            List<GridCoordinate> selections) {
    }

}
