package de.mkalb.etpetssim.simulations.langton.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.ArrayGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.langton.model.LangtonCell;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConfig;
import de.mkalb.etpetssim.simulations.langton.model.LangtonGridModel;
import de.mkalb.etpetssim.simulations.langton.model.LangtonSimulationManager;
import de.mkalb.etpetssim.simulations.langton.model.LangtonStatistics;
import de.mkalb.etpetssim.simulations.langton.model.LangtonUserAction;
import de.mkalb.etpetssim.simulations.langton.model.entity.Ant;
import de.mkalb.etpetssim.simulations.langton.model.entity.AntEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.LangtonEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import de.mkalb.etpetssim.simulations.langton.viewmodel.LangtonConfigViewModel;
import de.mkalb.etpetssim.simulations.langton.viewmodel.LangtonEditToolBarViewModel;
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
final class LangtonMainViewTest {

    private static final double CANVAS_SIZE = 300.0d;
    private static final double LARGE_EDGE_LENGTH = 50.0d;
    private static final GridCoordinate ANT_COORDINATE = new GridCoordinate(1, 1);
    private static final Color CELL_COLOR = Color.web("#ff0000");
    private static final Color BODY_COLOR = Color.web("#000000");

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static LangtonMainView createMainView() {
        var simulationState = new SimpleObjectProperty<>(SimulationState.READY);
        var entityDescriptorRegistry = GridEntityDescriptorRegistry
                .ofCollection(LangtonEntity.allEntityDescriptorProviders());
        var configViewModel = new LangtonConfigViewModel(simulationState);
        var controlViewModel = new ControlViewModel(simulationState);
        var observationViewModel = new ObservationViewModel<LangtonEntity, LangtonCell, LangtonStatistics>();
        var viewModel = new MainViewModel<>(simulationState, configViewModel, controlViewModel, observationViewModel,
                LangtonSimulationManager::new, LangtonCell::from, new LangtonUserAction());
        return new LangtonMainView(viewModel, new LangtonEditToolBarViewModel(), entityDescriptorRegistry,
                new LangtonConfigView(configViewModel), new ControlView(controlViewModel),
                new LangtonObservationView(observationViewModel, entityDescriptorRegistry));
    }

    private static FXGridCanvasPainter createPainter(GridStructure structure, double edgeLength) {
        return new FXGridCanvasPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE), structure, edgeLength);
    }

    private static FXGridCanvasPainter drawAnt(CellShape cellShape, double edgeLength, CompassDirection direction) {
        GridSize size = GridSize.square(GridSize.MIN_SIZE);
        GridStructure structure = new GridStructure(new GridTopology(cellShape, GridEdgeBehavior.ABSORB_XY), size);
        var terrainModel = new ArrayGridModel<>(structure, TerrainConstant.UNVISITED);
        var antModel = new ArrayGridModel<AntEntity>(structure, NoAgent.NO_AGENT);
        antModel.setEntity(ANT_COORDINATE, new Ant(direction));
        LangtonConfig config = new LangtonConfig(cellShape, GridEdgeBehavior.ABSORB_XY, size.width(), size.height(),
                edgeLength, CellDisplayMode.SHAPE, 0L, NeighborhoodMode.EDGES_ONLY, LangtonMovementRules.parse("RL"));
        CanvasPainters painters = new CanvasPainters(createPainter(structure, edgeLength),
                createPainter(structure, edgeLength), createPainter(structure, edgeLength));
        LangtonMainView view = createMainView();
        view.initializeSimulation(painters, config, painters.dynamic().cellDimension());
        view.drawSimulation(painters, new LangtonGridModel(structure, terrainModel, antModel), 0, Integer.MIN_VALUE);
        return painters.dynamic();
    }

    @ParameterizedTest
    @CsvSource({
            "TRIANGLE, N, 0.0, -1.0",
            "TRIANGLE, SE, 0.866, 0.5",
            "SQUARE, N, 0.0, -1.0",
            "SQUARE, E, 1.0, 0.0",
            "SQUARE, S, 0.0, 1.0",
            "HEXAGON, NE, 0.866, -0.5",
            "HEXAGON, SW, -0.866, 0.5"
    })
    void testDrawSimulationDrawsAntInDirection(CellShape cellShape, CompassDirection direction,
                                               double frontX, double frontY) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawAnt(cellShape, LARGE_EDGE_LENGTH, direction);

            assertAll(
                    () -> assertEquals(CELL_COLOR,
                            snapshotColorInCell(painter, ANT_COORDINATE, 0.85d * frontX, 0.85d * frontY)),
                    () -> assertEquals(BODY_COLOR,
                            snapshotColorInCell(painter, ANT_COORDINATE, 0.35d * frontX, 0.35d * frontY)),
                    () -> assertEquals(BODY_COLOR,
                            snapshotColorInCell(painter, ANT_COORDINATE, -0.6d * frontX, -0.6d * frontY))
            );
        });
    }

    @Test
    void testDrawSimulationFillsCellOfAntShape() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawAnt(CellShape.SQUARE, LARGE_EDGE_LENGTH, CompassDirection.N);

            assertAll(
                    () -> assertEquals(CELL_COLOR, snapshotColorInCell(painter, ANT_COORDINATE, -0.9d, -0.9d)),
                    () -> assertEquals(CELL_COLOR, snapshotColorInCell(painter, ANT_COORDINATE, 0.9d, 0.9d))
            );
        });
    }

    @ParameterizedTest
    @CsvSource({
            "TRIANGLE, 28",
            "SQUARE, 16",
            "HEXAGON, 10"
    })
    void testDrawSimulationDrawsAntShapeFromMinEdgeLength(CellShape cellShape, double minEdgeLength) {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter shapePainter = drawAnt(cellShape, minEdgeLength, CompassDirection.N);
            FXGridCanvasPainter circlePainter = drawAnt(cellShape, minEdgeLength - 1.0d, CompassDirection.N);

            assertAll(
                    () -> assertNotEquals(CELL_COLOR, snapshotColorInCell(shapePainter, ANT_COORDINATE, 0.0d, 0.6d)),
                    () -> assertEquals(CELL_COLOR, snapshotColorInCell(circlePainter, ANT_COORDINATE, 0.0d, 0.6d))
            );
        });
    }

    @Test
    void testDrawSimulationDrawsAntAsCircleInSmallCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawAnt(CellShape.SQUARE, 15.0d, CompassDirection.N);

            assertAll(
                    () -> assertEquals(CELL_COLOR, snapshotColorInCell(painter, ANT_COORDINATE, 0.0d, 0.0d)),
                    () -> assertEquals(Color.TRANSPARENT, snapshotColorInCell(painter, ANT_COORDINATE, -0.95d, -0.95d))
            );
        });
    }

    @Test
    void testDrawSimulationFillsCellOfAntInVerySmallCell() {
        FXTestSupport.runAndWait(() -> {
            FXGridCanvasPainter painter = drawAnt(CellShape.SQUARE, 4.0d, CompassDirection.N);

            assertEquals(CELL_COLOR, snapshotColorInCell(painter, ANT_COORDINATE, -0.95d, -0.95d));
        });
    }

}
