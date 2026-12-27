package de.mkalb.etpetssim.simulations.snake.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.ArrayGridModel;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.snake.model.SnakeAgentOverview;
import de.mkalb.etpetssim.simulations.snake.model.SnakeSimulationManager;
import de.mkalb.etpetssim.simulations.snake.model.SnakeStatistics;
import de.mkalb.etpetssim.simulations.snake.model.SnakeUserAction;
import de.mkalb.etpetssim.simulations.snake.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.viewmodel.SnakeConfigViewModel;
import de.mkalb.etpetssim.simulations.snake.viewmodel.SnakeEditToolBarViewModel;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;

import static de.mkalb.etpetssim.testsupport.CanvasTestSupport.snapshotColorInCell;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class SnakeMainViewTest {

    private static final double CANVAS_SIZE = 400.0d;
    private static final double LARGE_EDGE_LENGTH = 50.0d;
    private static final GridCoordinate SEGMENT_COORDINATE = new GridCoordinate(3, 3);
    private static final GridCoordinate HEAD_COORDINATE = new GridCoordinate(1, 1);
    private static final Color HEAD_COLOR = Color.web("#00838f");
    private static final Color HEAD_BORDER_COLOR = Color.web("#006064");
    private static final Color EYE_COLOR = Color.web("#0b1220");

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static SnakeMainView createMainView() {
        var simulationState = new SimpleObjectProperty<>(SimulationState.READY);
        var entityDescriptorRegistry = GridEntityDescriptorRegistry.of(EntityDescriptors.values());
        var configViewModel = new SnakeConfigViewModel(simulationState);
        var controlViewModel = new ControlViewModel(simulationState);
        var observationViewModel = new ObservationViewModel<SnakeEntity, GridCell<SnakeEntity>, SnakeStatistics>();
        var viewModel = new MainViewModel<>(simulationState, configViewModel, controlViewModel, observationViewModel,
                SnakeSimulationManager::new, ReadableGridModel::getGridCell, new SnakeUserAction(),
                (model, _) -> SnakeAgentOverview.createRows(model));
        return new SnakeMainView(viewModel, new SnakeEditToolBarViewModel(), entityDescriptorRegistry,
                new SnakeConfigView(configViewModel), new ControlView(controlViewModel),
                new SnakeObservationView(observationViewModel, entityDescriptorRegistry));
    }

    private static SnakeHead createHead() {
        return new SnakeHead(1, SnakeMoveStrategies.strategies().getFirst(), 1, 0);
    }

    private static SnakeHead createMovedHead(CompassDirection direction) {
        SnakeHead head = createHead();
        head.move(SEGMENT_COORDINATE, direction, 0, 0);
        return head;
    }

    private static FXGridCanvasPainter createPainter(GridStructure structure, double edgeLength) {
        return new FXGridCanvasPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE), structure, edgeLength);
    }

    private static FXGridCanvasPainter drawHead(CellShape cellShape, double edgeLength, SnakeHead head) {
        GridStructure structure = new GridStructure(new GridTopology(cellShape, GridEdgeBehavior.BLOCK_XY),
                GridSize.square(GridSize.MIN_SIZE));
        var gridModel = new ArrayGridModel<SnakeEntity>(structure, TerrainConstant.GROUND);
        gridModel.setEntity(HEAD_COORDINATE, head);
        CanvasPainters painters = new CanvasPainters(createPainter(structure, edgeLength),
                createPainter(structure, edgeLength), createPainter(structure, edgeLength));
        createMainView().drawSimulation(painters, gridModel, 0, Integer.MIN_VALUE);
        return painters.dynamic();
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, N, 0.4, -0.34",
            "SQUARE, E, 0.34, 0.4",
            "SQUARE, S, -0.4, 0.34",
            "SQUARE, W, -0.34, -0.4",
            "HEXAGON, N, 0.4, -0.34",
            "HEXAGON, NE, 0.49, 0.18"
    })
    void testDrawSimulationDrawsHeadInDirection(CellShape cellShape, CompassDirection direction,
                                                double rightEyeX, double rightEyeY) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawHead(cellShape, LARGE_EDGE_LENGTH, createMovedHead(direction));

            assertAll(
                    () -> assertEquals(EYE_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, rightEyeX, rightEyeY)),
                    () -> assertEquals(HEAD_COLOR,
                            snapshotColorInCell(painter, HEAD_COORDINATE, -rightEyeX, -rightEyeY)),
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.0d, 0.0d))
            );
        });
    }

    @Test
    void testDrawSimulationDrawsDeadHeadInDirection() {
        FXTestSupport.runAndWait(() -> {
            SnakeHead head = createMovedHead(CompassDirection.N);
            head.die();

            FXGridCanvasPainter painter = drawHead(CellShape.SQUARE, LARGE_EDGE_LENGTH, head);

            assertAll(
                    () -> assertEquals(EYE_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.4d, -0.34d)),
                    () -> assertNotEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.0d, 0.0d)),
                    () -> assertEquals(1.0d,
                            snapshotColorInCell(painter, HEAD_COORDINATE, 0.0d, 0.0d).getOpacity(), 0.000_1d)
            );
        });
    }

    @Test
    void testDrawSimulationDrawsHeadWithoutDirectionAsCircle() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawHead(CellShape.SQUARE, LARGE_EDGE_LENGTH, createHead());

            assertAll(
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.4d, -0.34d)),
                    () -> assertEquals(HEAD_BORDER_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, -1.08d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, HEAD_COORDINATE, -0.95d, -0.95d))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, 10",
            "HEXAGON, 6"
    })
    void testDrawSimulationDrawsHeadShapeFromMinEdgeLength(CellShape cellShape, double minEdgeLength) {
        FXTestSupport.runAndWait(() -> {
            SnakeHead head = createMovedHead(CompassDirection.N);
            FXGridCanvasPainter shapePainter = drawHead(cellShape, minEdgeLength, head);
            FXGridCanvasPainter circlePainter = drawHead(cellShape, minEdgeLength - 1.0d, head);

            assertAll(
                    () -> assertNotEquals(HEAD_COLOR, snapshotColorInCell(shapePainter, HEAD_COORDINATE, 0.4d, -0.34d)),
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(circlePainter, HEAD_COORDINATE, 0.4d, -0.34d))
            );
        });
    }

    @Test
    void testDrawSimulationFillsCellOfHeadInVerySmallCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawHead(CellShape.SQUARE, 4.0d, createMovedHead(CompassDirection.N));

            assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, -0.95d, -0.95d));
        });
    }

}
