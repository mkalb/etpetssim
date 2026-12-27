package de.mkalb.etpetssim.simulations.rebounding.view;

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
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingSimulationManager;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingStatistics;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingUserAction;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.Rebounder;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.rebounding.viewmodel.ReboundingConfigViewModel;
import de.mkalb.etpetssim.simulations.rebounding.viewmodel.ReboundingEditToolBarViewModel;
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
final class ReboundingMainViewTest {

    private static final double CANVAS_SIZE = 300.0d;
    private static final double LARGE_EDGE_LENGTH = 50.0d;
    private static final GridCoordinate REBOUNDER_COORDINATE = new GridCoordinate(1, 1);
    private static final GridCoordinate WALL_COORDINATE = new GridCoordinate(2, 1);
    private static final Color REBOUNDER_COLOR = Color.web("#ffcc00");
    private static final Color CHEVRON_COLOR = Color.web("#0b1220");
    private static final Color WALL_COLOR = Color.web("#6b7280");

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static ReboundingMainView createMainView() {
        var simulationState = new SimpleObjectProperty<>(SimulationState.READY);
        var entityDescriptorRegistry = GridEntityDescriptorRegistry.of(EntityDescriptors.values());
        var configViewModel = new ReboundingConfigViewModel(simulationState);
        var controlViewModel = new ControlViewModel(simulationState);
        var observationViewModel =
                new ObservationViewModel<ReboundingEntity, GridCell<ReboundingEntity>, ReboundingStatistics>();
        var viewModel = new MainViewModel<>(simulationState, configViewModel, controlViewModel, observationViewModel,
                ReboundingSimulationManager::new, ReadableGridModel::getGridCell, new ReboundingUserAction());
        return new ReboundingMainView(viewModel, new ReboundingEditToolBarViewModel(), entityDescriptorRegistry,
                new ReboundingConfigView(configViewModel), new ControlView(controlViewModel),
                new ReboundingObservationView(observationViewModel, entityDescriptorRegistry));
    }

    private static FXGridCanvasPainter createPainter(GridStructure structure, double edgeLength) {
        return new FXGridCanvasPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE), structure, edgeLength);
    }

    private static FXGridCanvasPainter drawRebounderAndWall(CellShape cellShape, double edgeLength,
                                                            CompassDirection direction) {
        GridStructure structure = new GridStructure(new GridTopology(cellShape, GridEdgeBehavior.BLOCK_XY),
                GridSize.square(GridSize.MIN_SIZE));
        var gridModel = new ArrayGridModel<ReboundingEntity>(structure, TerrainConstant.GROUND);
        gridModel.setEntity(REBOUNDER_COORDINATE, new Rebounder(direction));
        gridModel.setEntity(WALL_COORDINATE, TerrainConstant.WALL);
        CanvasPainters painters = new CanvasPainters(createPainter(structure, edgeLength),
                createPainter(structure, edgeLength), createPainter(structure, edgeLength));
        createMainView().drawSimulation(painters, gridModel, 0, Integer.MIN_VALUE);
        return painters.dynamic();
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, N, 0.0, -0.43",
            "SQUARE, NE, 0.3, -0.3",
            "SQUARE, W, -0.43, 0.0",
            "HEXAGON, SE, 0.37, 0.22",
            "HEXAGON, S, 0.0, 0.43"
    })
    void testDrawSimulationDrawsBallWithChevronInDirection(CellShape cellShape, CompassDirection direction,
                                                           double frontX, double frontY) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawRebounderAndWall(cellShape, LARGE_EDGE_LENGTH, direction);

            assertAll(
                    () -> assertEquals(CHEVRON_COLOR,
                            snapshotColorInCell(painter, REBOUNDER_COORDINATE, frontX, frontY)),
                    () -> assertEquals(REBOUNDER_COLOR,
                            snapshotColorInCell(painter, REBOUNDER_COORDINATE, -frontX, -frontY))
            );
        });
    }

    @Test
    void testDrawSimulationFillsOnlyCellOfWall() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawRebounderAndWall(CellShape.SQUARE, LARGE_EDGE_LENGTH, CompassDirection.N);

            assertAll(
                    () -> assertEquals(Color.TRANSPARENT,
                            snapshotColorInCell(painter, REBOUNDER_COORDINATE, -0.9d, -0.9d)),
                    () -> assertEquals(WALL_COLOR, snapshotColorInCell(painter, WALL_COORDINATE, -0.9d, -0.9d))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, 8",
            "HEXAGON, 5"
    })
    void testDrawSimulationDrawsChevronFromMinEdgeLength(CellShape cellShape, double minEdgeLength) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter chevronPainter = drawRebounderAndWall(cellShape, minEdgeLength, CompassDirection.N);
            FXGridCanvasPainter ballPainter = drawRebounderAndWall(cellShape, minEdgeLength - 1.0d,
                    CompassDirection.N);

            assertAll(
                    () -> assertNotEquals(REBOUNDER_COLOR,
                            snapshotColorInCell(chevronPainter, REBOUNDER_COORDINATE, 0.0d, -0.43d)),
                    () -> assertEquals(REBOUNDER_COLOR,
                            snapshotColorInCell(ballPainter, REBOUNDER_COORDINATE, 0.0d, -0.43d))
            );
        });
    }

    @Test
    void testDrawSimulationDrawsBallWithoutChevronInSmallCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawRebounderAndWall(CellShape.SQUARE, 7.0d, CompassDirection.N);

            assertAll(
                    () -> assertEquals(REBOUNDER_COLOR, snapshotColorInCell(painter, REBOUNDER_COORDINATE, 0.0d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT,
                            snapshotColorInCell(painter, REBOUNDER_COORDINATE, -0.95d, -0.95d))
            );
        });
    }

    @Test
    void testDrawSimulationFillsCellOfRebounderInVerySmallCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawRebounderAndWall(CellShape.SQUARE, 1.0d, CompassDirection.N);

            assertEquals(REBOUNDER_COLOR, snapshotColorInCell(painter, REBOUNDER_COORDINATE, -0.95d, -0.95d));
        });
    }

}
