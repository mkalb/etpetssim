package de.mkalb.etpetssim.simulations.wator.model;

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

final class WatorStatisticsTest {

    private static final double DELTA = 1.0e-9d;

    private static WatorStatistics createStatistics() {
        return new WatorStatistics(new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE * 2)));
    }

    private static WatorStatistics createInitializedStatistics() {
        WatorStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);
        return statistics;
    }

    private static void assertCounts(int fishCells, int sharkCells, int cumulativeFishEatenCount,
                                     WatorStatistics statistics) {
        assertAll(
                () -> assertEquals(fishCells, statistics.fishCells()),
                () -> assertEquals(sharkCells, statistics.sharkCells()),
                () -> assertEquals(cumulativeFishEatenCount, statistics.cumulativeFishEatenCount())
        );
    }

    @Test
    void testConstructor() {
        WatorStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertCounts(0, 0, 0, statistics)
        );
    }

    @Test
    void testMetrics() {
        WatorStatistics statistics = createInitializedStatistics();
        statistics.adjustCumulativeFishEatenCount(7);

        List<StatisticsMetric<WatorStatistics>> metrics = WatorStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(WatorStatistics.KEY_FISH_CELLS, WatorStatistics.KEY_SHARK_CELLS,
                                WatorStatistics.KEY_CUMULATIVE_FISH_EATEN_COUNT),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(5.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(7.0d, metrics.get(2).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        WatorStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(5, 2);

        assertCounts(5, 2, 0, statistics);
    }

    @Test
    void testAdjustFishCells() {
        WatorStatistics statistics = createInitializedStatistics();

        statistics.adjustFishCells(3);
        statistics.adjustFishCells(-1);

        assertCounts(7, 2, 0, statistics);
    }

    @Test
    void testAdjustSharkCells() {
        WatorStatistics statistics = createInitializedStatistics();

        statistics.adjustSharkCells(3);
        statistics.adjustSharkCells(-1);

        assertCounts(5, 4, 0, statistics);
    }

    @Test
    void testAdjustCumulativeFishEatenCount() {
        WatorStatistics statistics = createInitializedStatistics();

        statistics.adjustCumulativeFishEatenCount(5);
        statistics.adjustCumulativeFishEatenCount(2);

        assertCounts(5, 2, 7, statistics);
    }

    @Test
    void testAdjustCumulativeFishEatenCountStopsAtMaxValue() {
        WatorStatistics statistics = createInitializedStatistics();

        statistics.adjustCumulativeFishEatenCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeFishEatenCount(1);
        statistics.adjustCumulativeFishEatenCount(1);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeFishEatenCount());
    }

    @Test
    void testToString() {
        WatorStatistics statistics = createInitializedStatistics();
        statistics.adjustCumulativeFishEatenCount(7);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("WatorStatistics{")),
                () -> assertTrue(text.contains("fishCells=5")),
                () -> assertTrue(text.contains("sharkCells=2")),
                () -> assertTrue(text.contains("cumulativeFishEatenCount=7"))
        );
    }

}
