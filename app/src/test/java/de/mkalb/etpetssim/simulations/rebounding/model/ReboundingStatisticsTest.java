package de.mkalb.etpetssim.simulations.rebounding.model;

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

final class ReboundingStatisticsTest {

    private static final double DELTA = 1.0e-9d;

    private static ReboundingStatistics createStatistics() {
        return new ReboundingStatistics(new GridStructure(
                new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE * 2)));
    }

    @Test
    void testConstructor() {
        ReboundingStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertEquals(0, statistics.wallCells()),
                () -> assertEquals(0, statistics.rebounderCells()),
                () -> assertEquals(0, statistics.cumulativeBrokenWallCount()),
                () -> assertEquals(0, statistics.cumulativeKnockedOutRebounderCount())
        );
    }

    @Test
    void testMetrics() {
        ReboundingStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);
        statistics.adjustCumulativeBrokenWallCount(3);
        statistics.adjustCumulativeKnockedOutRebounderCount(1);

        List<StatisticsMetric<ReboundingStatistics>> metrics = ReboundingStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(ReboundingStatistics.KEY_WALL_CELLS,
                                ReboundingStatistics.KEY_REBOUNDER_CELLS,
                                ReboundingStatistics.KEY_CUMULATIVE_BROKEN_WALL_COUNT,
                                ReboundingStatistics.KEY_CUMULATIVE_KNOCKED_OUT_REBOUNDER_COUNT),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(5.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(3.0d, metrics.get(2).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(1.0d, metrics.get(3).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        ReboundingStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(5, 2);

        assertAll(
                () -> assertEquals(5, statistics.wallCells()),
                () -> assertEquals(2, statistics.rebounderCells())
        );
    }

    @Test
    void testAdjustWallCells() {
        ReboundingStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustWallCells(3);
        statistics.adjustWallCells(-1);

        assertAll(
                () -> assertEquals(7, statistics.wallCells()),
                () -> assertEquals(2, statistics.rebounderCells())
        );
    }

    @Test
    void testAdjustRebounderCells() {
        ReboundingStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustRebounderCells(3);
        statistics.adjustRebounderCells(-1);

        assertAll(
                () -> assertEquals(5, statistics.wallCells()),
                () -> assertEquals(4, statistics.rebounderCells())
        );
    }

    @Test
    void testAdjustCumulativeBrokenWallCount() {
        ReboundingStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustCumulativeBrokenWallCount(1);
        statistics.adjustCumulativeBrokenWallCount(2);

        assertAll(
                () -> assertEquals(3, statistics.cumulativeBrokenWallCount()),
                () -> assertEquals(5, statistics.wallCells()),
                () -> assertEquals(0, statistics.cumulativeKnockedOutRebounderCount())
        );
    }

    @Test
    void testAdjustCumulativeBrokenWallCountStopsAtMaxValue() {
        ReboundingStatistics statistics = createStatistics();

        statistics.adjustCumulativeBrokenWallCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeBrokenWallCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeBrokenWallCount());
    }

    @Test
    void testAdjustCumulativeKnockedOutRebounderCount() {
        ReboundingStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustCumulativeKnockedOutRebounderCount(1);
        statistics.adjustCumulativeKnockedOutRebounderCount(2);

        assertAll(
                () -> assertEquals(3, statistics.cumulativeKnockedOutRebounderCount()),
                () -> assertEquals(2, statistics.rebounderCells()),
                () -> assertEquals(0, statistics.cumulativeBrokenWallCount())
        );
    }

    @Test
    void testAdjustCumulativeKnockedOutRebounderCountStopsAtMaxValue() {
        ReboundingStatistics statistics = createStatistics();

        statistics.adjustCumulativeKnockedOutRebounderCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeKnockedOutRebounderCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeKnockedOutRebounderCount());
    }

    @Test
    void testToString() {
        ReboundingStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);
        statistics.adjustCumulativeBrokenWallCount(3);
        statistics.adjustCumulativeKnockedOutRebounderCount(1);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("ReboundingStatistics{")),
                () -> assertTrue(text.contains("wallCells=5")),
                () -> assertTrue(text.contains("rebounderCells=2")),
                () -> assertTrue(text.contains("cumulativeBrokenWallCount=3")),
                () -> assertTrue(text.contains("cumulativeKnockedOutRebounderCount=1"))
        );
    }

}
