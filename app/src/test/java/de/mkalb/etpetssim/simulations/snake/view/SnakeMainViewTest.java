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
import de.mkalb.etpetssim.ui.GridCanvasGeometry;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Point2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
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
import java.util.Map;

import static de.mkalb.etpetssim.testsupport.CanvasTestSupport.snapshotColorInCell;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class SnakeMainViewTest {

    private static final double CANVAS_SIZE = 400.0d;
    private static final double LARGE_EDGE_LENGTH = 50.0d;
    private static final double PIXEL_HALF_DIAGONAL = Math.sqrt(0.5d);
    private static final GridCoordinate SEGMENT_COORDINATE = new GridCoordinate(3, 3);
    private static final GridCoordinate HEAD_COORDINATE = new GridCoordinate(1, 1);
    private static final Color HEAD_COLOR = Color.web("#00838f");
    private static final Color EYE_COLOR = Color.web("#0b1220");
    private static final Color SEGMENT_COLOR = Color.web("#4caf50");
    private static final Color SEGMENT_BORDER_COLOR = Color.web("#2e7d32");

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
        return drawHeads(cellShape, edgeLength, Map.of(HEAD_COORDINATE, head));
    }

    private static FXGridCanvasPainter drawHeads(CellShape cellShape, double edgeLength,
                                                 Map<GridCoordinate, SnakeHead> heads) {
        GridStructure structure = new GridStructure(new GridTopology(cellShape, GridEdgeBehavior.BLOCK_XY),
                GridSize.square(GridSize.MIN_SIZE));
        var gridModel = new ArrayGridModel<SnakeEntity>(structure, TerrainConstant.GROUND);
        heads.forEach(gridModel::setEntity);
        CanvasPainters painters = new CanvasPainters(createPainter(structure, edgeLength),
                createPainter(structure, edgeLength), createPainter(structure, edgeLength));
        createMainView().drawSimulation(painters, gridModel, 0, Integer.MIN_VALUE);
        return painters.dynamic();
    }

    private static double computeDistanceInSideDirection(CellShape cellShape, double offsetX, double offsetY) {
        double x = Math.abs(offsetX);
        double y = Math.abs(offsetY);
        return (cellShape == CellShape.SQUARE)
                ? Math.max(x, y)
                : Math.max(y, ((x * Math.sqrt(3.0d)) + y) / 2.0d);
    }

    private static List<Point2D> findColoredPixelsAroundHeadCell(FXGridCanvasPainter painter) {
        CellShape cellShape = painter.gridStructure().cellShape();
        double innerRadius = painter.cellDimension().innerRadius();
        Point2D center = GridCanvasGeometry.computeCellCenter(HEAD_COORDINATE, painter.cellDimension(), cellShape);
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        PixelReader pixelReader = painter.canvas().snapshot(parameters, null).getPixelReader();

        List<Point2D> coloredPixels = new ArrayList<>();
        int centerX = Math.toIntExact(Math.round(center.getX()));
        int centerY = Math.toIntExact(Math.round(center.getY()));
        int range = Math.toIntExact(Math.round(2.0d * innerRadius));
        for (int y = centerY - range; y <= (centerY + range); y++) {
            for (int x = centerX - range; x <= (centerX + range); x++) {
                double distance = computeDistanceInSideDirection(cellShape,
                        (x + 0.5d) - center.getX(), (y + 0.5d) - center.getY());
                if ((distance > (innerRadius + PIXEL_HALF_DIAGONAL))
                        && !Color.TRANSPARENT.equals(pixelReader.getColor(x, y))) {
                    coloredPixels.add(new Point2D(x, y));
                }
            }
        }
        return coloredPixels;
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, N, 0.45, -0.35",
            "SQUARE, E, 0.35, 0.45",
            "SQUARE, S, -0.45, 0.35",
            "SQUARE, W, -0.35, -0.45",
            "HEXAGON, N, 0.45, -0.35",
            "HEXAGON, NE, 0.53, 0.21"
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
                    () -> assertEquals(EYE_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.45d, -0.35d)),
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
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.45d, -0.35d)),
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, -0.9d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, HEAD_COORDINATE, -1.08d, 0.0d)),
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
            FXGridCanvasPainter filledCellPainter = drawHead(cellShape, minEdgeLength - 1.0d, head);

            assertAll(
                    () -> assertNotEquals(HEAD_COLOR,
                            snapshotColorInCell(shapePainter, HEAD_COORDINATE, 0.45d, -0.35d)),
                    () -> assertEquals(HEAD_COLOR,
                            snapshotColorInCell(filledCellPainter, HEAD_COORDINATE, 0.45d, -0.35d))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, N",
            "SQUARE, E",
            "SQUARE, S",
            "SQUARE, W",
            "HEXAGON, N",
            "HEXAGON, NE",
            "HEXAGON, SE",
            "HEXAGON, S",
            "HEXAGON, SW",
            "HEXAGON, NW"
    })
    void testDrawSimulationKeepsHeadInsideCell(CellShape cellShape, CompassDirection direction) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawHead(cellShape, LARGE_EDGE_LENGTH, createMovedHead(direction));

            assertEquals(List.of(), findColoredPixelsAroundHeadCell(painter));
        });
    }

    @ParameterizedTest
    @EnumSource(value = CellShape.class, names = {"SQUARE", "HEXAGON"})
    void testDrawSimulationDrawsHeadAsWideAsCell(CellShape cellShape) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawHead(cellShape, LARGE_EDGE_LENGTH, createMovedHead(CompassDirection.N));

            assertAll(
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, -0.9d, 0.0d)),
                    () -> assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.9d, 0.0d))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, 0.88",
            "HEXAGON, 0.92"
    })
    void testDrawSimulationDrawsSegmentBorderInsideCell(CellShape cellShape, double lastFillY) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawHead(cellShape, LARGE_EDGE_LENGTH, createMovedHead(CompassDirection.N));

            assertAll(
                    () -> assertEquals(SEGMENT_COLOR,
                            snapshotColorInCell(painter, SEGMENT_COORDINATE, 0.0d, lastFillY)),
                    () -> assertEquals(SEGMENT_BORDER_COLOR,
                            snapshotColorInCell(painter, SEGMENT_COORDINATE, 0.0d, 0.97d)),
                    () -> assertEquals(Color.TRANSPARENT,
                            snapshotColorInCell(painter, SEGMENT_COORDINATE, 0.0d, 1.03d))
            );
        });
    }

    @Test
    void testDrawSimulationDrawsHeadAboveSegmentsOfOtherSnake() {
        FXTestSupport.runAndWait(() -> {
            SnakeHead otherHead = createHead();
            otherHead.move(new GridCoordinate(1, 2), CompassDirection.S, 0, 0);

            FXGridCanvasPainter painter = drawHeads(CellShape.HEXAGON, 5.0d,
                    Map.of(HEAD_COORDINATE, createHead(), new GridCoordinate(1, 3), otherHead));

            // The head slightly exceeds its cell here, so the pixel on the cell edge shows the draw order.
            assertEquals(HEAD_COLOR, snapshotColorInCell(painter, HEAD_COORDINATE, 0.0d, 0.9d));
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, 4, -0.95, -0.95",
            "SQUARE, 9, -0.95, -0.95",
            "HEXAGON, 5, 0.8, 0.2"
    })
    void testDrawSimulationFillsCellOfHeadInSmallCell(CellShape cellShape, double edgeLength,
                                                      double cornerX, double cornerY) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter movedPainter = drawHead(cellShape, edgeLength, createMovedHead(CompassDirection.N));
            FXGridCanvasPainter unmovedPainter = drawHead(cellShape, edgeLength, createHead());

            assertAll(
                    () -> assertEquals(HEAD_COLOR,
                            snapshotColorInCell(movedPainter, HEAD_COORDINATE, cornerX, cornerY)),
                    () -> assertEquals(HEAD_COLOR,
                            snapshotColorInCell(unmovedPainter, HEAD_COORDINATE, cornerX, cornerY))
            );
        });
    }

}
