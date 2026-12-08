package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SnakeStatisticsTest {

    private static final double DELTA = 1.0e-9d;

    private static SnakeStatistics createStatistics() {
        return new SnakeStatistics(new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE * 2)));
    }

    private static SnakeStatistics createInitializedStatistics() {
        SnakeStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(3, 5, 2);
        return statistics;
    }

    private static void assertCounts(int snakeHeadCells, int livingSnakeHeadCells, int wallCells, int foodCells,
                                     int cumulativeSnakeDeathCount, int cumulativeFoodEatenCount,
                                     SnakeStatistics statistics) {
        assertAll(
                () -> assertEquals(snakeHeadCells, statistics.snakeHeadCells()),
                () -> assertEquals(livingSnakeHeadCells, statistics.livingSnakeHeadCells()),
                () -> assertEquals(wallCells, statistics.wallCells()),
                () -> assertEquals(foodCells, statistics.foodCells()),
                () -> assertEquals(cumulativeSnakeDeathCount, statistics.cumulativeSnakeDeathCount()),
                () -> assertEquals(cumulativeFoodEatenCount, statistics.cumulativeFoodEatenCount())
        );
    }

    @Test
    void testConstructor() {
        SnakeStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertCounts(0, 0, 0, 0, 0, 0, statistics)
        );
    }

    @Test
    void testMetrics() {
        SnakeStatistics statistics = createInitializedStatistics();
        statistics.adjustLivingSnakeHeadCells(-1);
        statistics.adjustCumulativeSnakeDeathCount(4);
        statistics.adjustCumulativeFoodEatenCount(7);

        List<StatisticsMetric<SnakeStatistics>> metrics = SnakeStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(SnakeStatistics.KEY_SNAKE_HEAD_CELLS,
                                SnakeStatistics.KEY_LIVING_SNAKE_HEAD_CELLS, SnakeStatistics.KEY_WALL_CELLS,
                                SnakeStatistics.KEY_FOOD_CELLS, SnakeStatistics.KEY_CUMULATIVE_SNAKE_DEATH_COUNT,
                                SnakeStatistics.KEY_CUMULATIVE_FOOD_EATEN_COUNT),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(3.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(5.0d, metrics.get(2).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(3).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(4.0d, metrics.get(4).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(7.0d, metrics.get(5).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        SnakeStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(3, 5, 2);

        assertCounts(3, 3, 5, 2, 0, 0, statistics);
    }

    @Test
    void testAdjustSnakeHeadCells() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustSnakeHeadCells(2);
        statistics.adjustSnakeHeadCells(-1);

        assertCounts(4, 3, 5, 2, 0, 0, statistics);
    }

    @Test
    void testAdjustLivingSnakeHeadCells() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustLivingSnakeHeadCells(-2);
        statistics.adjustLivingSnakeHeadCells(1);

        assertCounts(3, 2, 5, 2, 0, 0, statistics);
    }

    @Test
    void testAdjustWallCells() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustWallCells(3);
        statistics.adjustWallCells(-1);

        assertCounts(3, 3, 7, 2, 0, 0, statistics);
    }

    @Test
    void testAdjustFoodCells() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustFoodCells(3);
        statistics.adjustFoodCells(-1);

        assertCounts(3, 3, 5, 4, 0, 0, statistics);
    }

    @Test
    void testAdjustCumulativeSnakeDeathCount() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustCumulativeSnakeDeathCount(3);
        statistics.adjustCumulativeSnakeDeathCount(1);

        assertCounts(3, 3, 5, 2, 4, 0, statistics);
    }

    @Test
    void testAdjustCumulativeSnakeDeathCountStopsAtMaxValue() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustCumulativeSnakeDeathCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeSnakeDeathCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeSnakeDeathCount());
    }

    @Test
    void testAdjustCumulativeFoodEatenCount() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustCumulativeFoodEatenCount(5);
        statistics.adjustCumulativeFoodEatenCount(2);

        assertCounts(3, 3, 5, 2, 0, 7, statistics);
    }

    @Test
    void testAdjustCumulativeFoodEatenCountStopsAtMaxValue() {
        SnakeStatistics statistics = createInitializedStatistics();

        statistics.adjustCumulativeFoodEatenCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeFoodEatenCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeFoodEatenCount());
    }

    @Test
    void testToString() {
        SnakeStatistics statistics = createInitializedStatistics();
        statistics.adjustLivingSnakeHeadCells(-1);
        statistics.adjustCumulativeSnakeDeathCount(4);
        statistics.adjustCumulativeFoodEatenCount(7);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("SnakeStatistics{")),
                () -> assertTrue(text.contains("snakeHeadCells=3")),
                () -> assertTrue(text.contains("livingSnakeHeadCells=2")),
                () -> assertTrue(text.contains("wallCells=5")),
                () -> assertTrue(text.contains("foodCells=2")),
                () -> assertTrue(text.contains("cumulativeSnakeDeathCount=4")),
                () -> assertTrue(text.contains("cumulativeFoodEatenCount=7"))
        );
    }

}
