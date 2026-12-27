package de.mkalb.etpetssim.simulations.forest.view;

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
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.ControlViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.forest.model.ForestConfig;
import de.mkalb.etpetssim.simulations.forest.model.ForestSimulationManager;
import de.mkalb.etpetssim.simulations.forest.model.ForestStatistics;
import de.mkalb.etpetssim.simulations.forest.model.ForestUserAction;
import de.mkalb.etpetssim.simulations.forest.model.entity.ForestEntity;
import de.mkalb.etpetssim.simulations.forest.viewmodel.ForestConfigViewModel;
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
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class ForestMainViewTest {

    private static final double CANVAS_SIZE = 500.0d;
    private static final int CELL_EDGE_LENGTH = 50;
    private static final GridCoordinate TREE_COORDINATE = new GridCoordinate(1, 1);
    private static final GridCoordinate NEIGHBOR_TREE_COORDINATE = new GridCoordinate(2, 1);
    private static final GridCoordinate BURNING_COORDINATE = new GridCoordinate(1, 2);
    private static final Color TREE_COLOR = Color.web("#2e8b57");
    private static final Color TRUNK_COLOR = Color.web("#8b5a2b");
    private static final Color INNER_FLAMES_COLOR = Color.web("#ffd700");
    private static final Color OUTER_FLAMES_COLOR = Color.web("#ff4500");
    private static final Color GROUND_COLOR = Color.rgb(30, 20, 10);

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static ForestMainView createMainView() {
        var simulationState = new SimpleObjectProperty<>(SimulationState.READY);
        var entityDescriptorRegistry = GridEntityDescriptorRegistry.of(ForestEntity.values());
        var configViewModel = new ForestConfigViewModel(simulationState);
        var controlViewModel = new ControlViewModel(simulationState);
        var observationViewModel = new ObservationViewModel<ForestEntity, GridCell<ForestEntity>, ForestStatistics>();
        var viewModel = new MainViewModel<>(simulationState, configViewModel, controlViewModel, observationViewModel,
                ForestSimulationManager::new, ReadableGridModel::getGridCell, new ForestUserAction());
        return new ForestMainView(viewModel, entityDescriptorRegistry, new ForestConfigView(configViewModel),
                new ControlView(controlViewModel),
                new ForestObservationView(observationViewModel, entityDescriptorRegistry));
    }

    private static CanvasPainters createPainters(GridStructure structure) {
        return new CanvasPainters(createPainter(structure), createPainter(structure), createPainter(structure));
    }

    private static FXGridCanvasPainter createPainter(GridStructure structure) {
        return new FXGridCanvasPainter(new Canvas(CANVAS_SIZE, CANVAS_SIZE), structure, CELL_EDGE_LENGTH);
    }

    private static Color colorInCell(PixelReader pixelReader, FXGridCanvasPainter painter, GridCoordinate coordinate,
                                     double normalizedX, double normalizedY) {
        Point2D center = GridCanvasGeometry.computeCellCenter(coordinate, painter.cellDimension(),
                painter.gridStructure().cellShape());
        double innerRadius = painter.cellDimension().innerRadius();
        return pixelReader.getColor(
                Math.toIntExact(Math.round(center.getX() + (normalizedX * innerRadius))),
                Math.toIntExact(Math.round(center.getY() + (normalizedY * innerRadius))));
    }

    @ParameterizedTest
    @EnumSource(CellShape.class)
    void testDrawSimulationDrawsUprightSymbols(CellShape cellShape) {
        FXTestSupport.runAndWait(() -> {
            GridSize size = GridSize.square(GridSize.MIN_SIZE);
            GridStructure structure = new GridStructure(new GridTopology(cellShape, GridEdgeBehavior.BLOCK_XY), size);
            ForestConfig config = new ForestConfig(cellShape, GridEdgeBehavior.BLOCK_XY, size.width(), size.height(),
                    CELL_EDGE_LENGTH, CellDisplayMode.SYMBOL, 1L, 0.0d, NeighborhoodMode.EDGES_ONLY, 0.0d, 0.0d);
            var gridModel = new ArrayGridModel<>(structure, ForestEntity.EMPTY);
            gridModel.setEntity(TREE_COORDINATE, ForestEntity.TREE);
            gridModel.setEntity(NEIGHBOR_TREE_COORDINATE, ForestEntity.TREE);
            gridModel.setEntity(BURNING_COORDINATE, ForestEntity.BURNING);
            CanvasPainters painters = createPainters(structure);
            FXGridCanvasPainter painter = painters.dynamic();
            ForestMainView view = createMainView();

            view.initializeSimulation(painters, config, painter.cellDimension());
            view.drawSimulation(painters, gridModel, 0, Integer.MIN_VALUE);

            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);
            PixelReader reader = painter.canvas().snapshot(parameters, null).getPixelReader();
            assertAll(
                    () -> assertEquals(TREE_COLOR, colorInCell(reader, painter, TREE_COORDINATE, 0.0d, -0.3d)),
                    () -> assertEquals(TRUNK_COLOR, colorInCell(reader, painter, TREE_COORDINATE, 0.0d, 0.7d)),
                    () -> assertEquals(TREE_COLOR,
                            colorInCell(reader, painter, NEIGHBOR_TREE_COORDINATE, 0.0d, -0.3d)),
                    () -> assertEquals(TRUNK_COLOR,
                            colorInCell(reader, painter, NEIGHBOR_TREE_COORDINATE, 0.0d, 0.7d)),
                    () -> assertEquals(OUTER_FLAMES_COLOR,
                            colorInCell(reader, painter, BURNING_COORDINATE, 0.0d, -0.75d)),
                    () -> assertEquals(INNER_FLAMES_COLOR,
                            colorInCell(reader, painter, BURNING_COORDINATE, 0.3d, 0.5d)),
                    () -> assertEquals(GROUND_COLOR, colorInCell(reader, painter, BURNING_COORDINATE, 0.0d, 0.6d))
            );
            view.shutdownSimulation();
        });
    }

}
