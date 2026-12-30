package de.mkalb.etpetssim.simulations.snake.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.snake.model.SnakeStatistics;
import de.mkalb.etpetssim.simulations.snake.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategy;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class SnakeObservationViewTest {

    private static final GridCoordinate COORDINATE = new GridCoordinate(1, 2);
    private static final int STEP_COUNT = 11;

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static SnakeObservationView createView() {
        var structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(16, 16));
        var statistics = new SnakeStatistics(structure);
        statistics.setStepCount(STEP_COUNT);
        var viewModel = new ObservationViewModel<SnakeEntity, GridCell<SnakeEntity>, SnakeStatistics>();
        viewModel.setStatistics(statistics);
        return new SnakeObservationView(viewModel,
                GridEntityDescriptorRegistry.of(EntityDescriptors.values()));
    }

    @Test
    void testFormatCellTooltip() {
        FXTestSupport.runAndWait(() -> {
            SnakeObservationView view = createView();
            SnakeMoveStrategy strategy = SnakeMoveStrategies.strategies().getFirst();
            SnakeHead snakeHead = new SnakeHead(3, strategy, 2, 0);
            snakeHead.move(COORDINATE, CompassDirection.E, 0, 1_500);

            assertAll(
                    () -> assertEquals(Optional.of("Head\nSnake ID: #3\nStrategy: "
                                    + AppLocalization.getText(strategy.labelKey())
                                    + "\nSegment count: 1\nPoints: 1,500"),
                            view.formatCellTooltip(new GridCell<>(COORDINATE, snakeHead))),
                    () -> assertEquals(Optional.empty(),
                            view.formatCellTooltip(new GridCell<>(COORDINATE, TerrainConstant.SNAKE_SEGMENT)))
            );
        });
    }

}
