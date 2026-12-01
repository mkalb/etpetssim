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

    @Test
    void testConstructor() {
        WatorStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertEquals(0, statistics.fishCells()),
                () -> assertEquals(0, statistics.sharkCells())
        );
    }

    @Test
    void testMetrics() {
        WatorStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        List<StatisticsMetric<WatorStatistics>> metrics = WatorStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(WatorStatistics.KEY_FISH_CELLS, WatorStatistics.KEY_SHARK_CELLS),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(5.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        WatorStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(5, 2);

        assertAll(
                () -> assertEquals(5, statistics.fishCells()),
                () -> assertEquals(2, statistics.sharkCells())
        );
    }

    @Test
    void testAdjustFishCells() {
        WatorStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustFishCells(3);
        statistics.adjustFishCells(-1);

        assertAll(
                () -> assertEquals(7, statistics.fishCells()),
                () -> assertEquals(2, statistics.sharkCells())
        );
    }

    @Test
    void testAdjustSharkCells() {
        WatorStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustSharkCells(3);
        statistics.adjustSharkCells(-1);

        assertAll(
                () -> assertEquals(5, statistics.fishCells()),
                () -> assertEquals(4, statistics.sharkCells())
        );
    }

    @Test
    void testToString() {
        WatorStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("WatorStatistics{")),
                () -> assertTrue(text.contains("fishCells=5")),
                () -> assertTrue(text.contains("sharkCells=2"))
        );
    }

}
