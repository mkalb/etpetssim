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

    private static final double DELTA = 1.0e-9d;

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
                () -> assertEquals(0, statistics.agentCells())
        );
    }

    @Test
    void testMetrics() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        List<StatisticsMetric<SugarStatistics>> metrics = SugarStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(SugarStatistics.KEY_RESOURCE_CELLS, SugarStatistics.KEY_AGENT_CELLS),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(5.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        SugarStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(5, 2);

        assertAll(
                () -> assertEquals(5, statistics.resourceCells()),
                () -> assertEquals(2, statistics.agentCells())
        );
    }

    @Test
    void testAdjustResourceCells() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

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
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustAgentCells(3);
        statistics.adjustAgentCells(-1);

        assertAll(
                () -> assertEquals(5, statistics.resourceCells()),
                () -> assertEquals(4, statistics.agentCells())
        );
    }

    @Test
    void testToString() {
        SugarStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("SugarStatistics{")),
                () -> assertTrue(text.contains("resourceCells=5")),
                () -> assertTrue(text.contains("agentCells=2"))
        );
    }

}
