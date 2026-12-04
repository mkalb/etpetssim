package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SnakeTerminationConditionTest {

    private static final GridStructure STRUCTURE = new GridStructure(
            new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
            new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE));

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
    void testIsFinishedWhenCumulativeSnakeDeathCountReachesMaximum(SnakeDeathMode deathMode) {
        var statistics = createStatistics(3, 3);
        statistics.adjustCumulativeSnakeDeathCount(Integer.MAX_VALUE);

        assertTrue(isFinished(deathMode, statistics));
    }

}
