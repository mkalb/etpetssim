package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

final class SnakeTerminationConditionTest {

    private static final GridStructure STRUCTURE = createConfig(SnakeDeathMode.RESPAWN).createGridStructure();

    private static SnakeConfig createConfig(SnakeDeathMode deathMode) {
        return new SnakeConfig(
                CellShape.SQUARE,
                GridEdgeBehavior.BLOCK_XY,
                GridSize.MIN_SIZE,
                GridSize.MIN_SIZE,
                SnakeConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SnakeConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0,
                0,
                0,
                0,
                NeighborhoodMode.EDGES_ONLY,
                deathMode,
                SnakeConstraints.GROWTH_PER_FOOD_DEFAULT,
                SnakeConstraints.BASE_POINTS_PER_FOOD_DEFAULT,
                SnakeConstraints.SEGMENT_LENGTH_MULTIPLIER_DEFAULT
        );
    }

    private static SnakeStatistics createStatistics(int snakeHeadCells, int livingSnakeHeadCells) {
        var statistics = new SnakeStatistics(STRUCTURE);
        statistics.initializeStartupCellCounts(snakeHeadCells, 0, 0);
        statistics.adjustLivingSnakeHeadCells(livingSnakeHeadCells - snakeHeadCells);
        return statistics;
    }

    private static boolean isFinished(SnakeDeathMode deathMode, SnakeStatistics statistics) {
        return new SnakeTerminationCondition(deathMode)
                .isFinished(new SparseGridModel<>(STRUCTURE, TerrainConstant.GROUND), 1, statistics);
    }

    @ParameterizedTest
    @CsvSource({
            "RESPAWN,    3, 3, false",
            "RESPAWN,    3, 0, false",
            "RESPAWN,    0, 0, true",
            "PERMADEATH, 3, 3, false",
            "PERMADEATH, 3, 1, false",
            "PERMADEATH, 3, 0, true",
            "PERMADEATH, 0, 0, true"
    })
    void testIsFinished(SnakeDeathMode deathMode, int snakeHeadCells, int livingSnakeHeadCells, boolean expected) {
        assertEquals(expected, isFinished(deathMode, createStatistics(snakeHeadCells, livingSnakeHeadCells)));
    }

    @ParameterizedTest
    @EnumSource(SnakeDeathMode.class)
    void testIsFinishedDependsOnDeathModeWhenAllSnakesDie(SnakeDeathMode deathMode) {
        var config = createConfig(deathMode);
        var model = new SparseGridModel<SnakeEntity>(STRUCTURE, TerrainConstant.GROUND);
        model.fill(TerrainConstant.WALL);
        List<GridCoordinate> headCoordinates = List.of(new GridCoordinate(1, 1), new GridCoordinate(5, 5));
        for (int id = 0; id < headCoordinates.size(); id++) {
            model.setEntity(headCoordinates.get(id),
                    new SnakeHead(id, SnakeMoveStrategies.strategies().getFirst(), 0, -1));
        }
        var statistics = createStatistics(headCoordinates.size(), headCoordinates.size());
        var stepLogic = new SnakeStepLogic(STRUCTURE, config, new Random(1L));

        for (GridCoordinate headCoordinate : headCoordinates) {
            stepLogic.performAgentStep(model.getGridCell(headCoordinate), model, 0, statistics);
        }

        // With respawn, the dead snakes stay on the grid and start again in the next step.
        assertAll(
                () -> assertEquals(0, statistics.livingSnakeHeadCells()),
                () -> assertEquals(deathMode == SnakeDeathMode.PERMADEATH,
                        new SnakeTerminationCondition(deathMode).isFinished(model, 1, statistics))
        );
    }

    @ParameterizedTest
    @EnumSource(SnakeDeathMode.class)
    void testIsFinishedIgnoresSaturatedDeathCount(SnakeDeathMode deathMode) {
        var statistics = createStatistics(3, 3);
        statistics.adjustCumulativeSnakeDeathCount(Integer.MAX_VALUE);
        statistics.adjustCumulativeSnakeDeathCount(1);

        assertFalse(isFinished(deathMode, statistics));
    }

}
