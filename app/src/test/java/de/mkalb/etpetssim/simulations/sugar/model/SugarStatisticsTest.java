package de.mkalb.etpetssim.simulations.sugar.model;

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

final class SugarStatisticsTest {

    private static final SugarCensus CENSUS = new SugarCensus(5, 2, 30, 40);

    private static SugarStatistics createStatistics() {
        return new SugarStatistics(new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE * 2)));
    }

    @Test
    void testConstructor() {
        SugarStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertEquals(0, statistics.resourceCells()),
                () -> assertEquals(0, statistics.agentCells()),
                () -> assertEquals(0, statistics.totalSugar()),
                () -> assertEquals(0, statistics.agentEnergyGiniPercent()),
                () -> assertEquals(0, statistics.cumulativeStarvationDeathCount()),
                () -> assertEquals(0, statistics.cumulativeAgeDeathCount())
        );
    }

    @Test
    void testMetrics() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(CENSUS);
        statistics.adjustCumulativeStarvationDeathCount(3);
        statistics.adjustCumulativeAgeDeathCount(4);

        List<StatisticsMetric<SugarStatistics>> metrics = SugarStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(SugarStatistics.KEY_RESOURCE_CELLS, SugarStatistics.KEY_AGENT_CELLS,
                                SugarStatistics.KEY_TOTAL_SUGAR, SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT,
                                SugarStatistics.KEY_CUMULATIVE_STARVATION_DEATH_COUNT,
                                SugarStatistics.KEY_CUMULATIVE_AGE_DEATH_COUNT),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(List.of(5.0d, 2.0d, 30.0d, 40.0d, 3.0d, 4.0d),
                        metrics.stream().map(metric -> metric.extractor().applyAsDouble(statistics)).toList())
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        SugarStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(CENSUS);

        assertAll(
                () -> assertEquals(5, statistics.resourceCells()),
                () -> assertEquals(2, statistics.agentCells()),
                () -> assertEquals(30, statistics.totalSugar()),
                () -> assertEquals(40, statistics.agentEnergyGiniPercent())
        );
    }

    @Test
    void testSetCellCounts() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(CENSUS);
        statistics.adjustCumulativeStarvationDeathCount(3);

        statistics.setCellCounts(new SugarCensus(6, 1, 12, 0));

        assertAll(
                () -> assertEquals(6, statistics.resourceCells()),
                () -> assertEquals(1, statistics.agentCells()),
                () -> assertEquals(12, statistics.totalSugar()),
                () -> assertEquals(0, statistics.agentEnergyGiniPercent()),
                () -> assertEquals(3, statistics.cumulativeStarvationDeathCount())
        );
    }

    @Test
    void testAdjustResourceCells() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(CENSUS);

        statistics.adjustResourceCells(3);
        statistics.adjustResourceCells(-1);

        assertAll(
                () -> assertEquals(7, statistics.resourceCells()),
                () -> assertEquals(2, statistics.agentCells())
        );
    }

    @Test
    void testAdjustAgentCells() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(CENSUS);

        statistics.adjustAgentCells(3);
        statistics.adjustAgentCells(-1);

        assertAll(
                () -> assertEquals(5, statistics.resourceCells()),
                () -> assertEquals(4, statistics.agentCells())
        );
    }

    @Test
    void testAdjustTotalSugar() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(CENSUS);

        statistics.adjustTotalSugar(4);
        statistics.adjustTotalSugar(-6);

        assertAll(
                () -> assertEquals(28, statistics.totalSugar()),
                () -> assertEquals(5, statistics.resourceCells())
        );
    }

    @Test
    void testAdjustCumulativeStarvationDeathCount() {
        SugarStatistics statistics = createStatistics();

        statistics.adjustCumulativeStarvationDeathCount(1);
        statistics.adjustCumulativeStarvationDeathCount(2);

        assertAll(
                () -> assertEquals(3, statistics.cumulativeStarvationDeathCount()),
                () -> assertEquals(0, statistics.cumulativeAgeDeathCount())
        );
    }

    @Test
    void testAdjustCumulativeStarvationDeathCountStopsAtMaxValue() {
        SugarStatistics statistics = createStatistics();

        statistics.adjustCumulativeStarvationDeathCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeStarvationDeathCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeStarvationDeathCount());
    }

    @Test
    void testAdjustCumulativeAgeDeathCount() {
        SugarStatistics statistics = createStatistics();

        statistics.adjustCumulativeAgeDeathCount(1);
        statistics.adjustCumulativeAgeDeathCount(2);

        assertAll(
                () -> assertEquals(3, statistics.cumulativeAgeDeathCount()),
                () -> assertEquals(0, statistics.cumulativeStarvationDeathCount())
        );
    }

    @Test
    void testAdjustCumulativeAgeDeathCountStopsAtMaxValue() {
        SugarStatistics statistics = createStatistics();

        statistics.adjustCumulativeAgeDeathCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativeAgeDeathCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativeAgeDeathCount());
    }

    @Test
    void testToString() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(CENSUS);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("SugarStatistics{")),
                () -> assertTrue(text.contains("resourceCells=5")),
                () -> assertTrue(text.contains("agentCells=2")),
                () -> assertTrue(text.contains("totalSugar=30")),
                () -> assertTrue(text.contains("agentEnergyGiniPercent=40"))
        );
    }

}
