package de.mkalb.etpetssim.simulations.langton.model;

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

final class LangtonStatisticsTest {

    private static final double DELTA = 1.0e-9d;

    private static LangtonStatistics createStatistics() {
        return new LangtonStatistics(new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE * 2)));
    }

    @Test
    void testConstructor() {
        LangtonStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertEquals(0, statistics.antCells()),
                () -> assertEquals(0, statistics.visitedCells())
        );
    }

    @Test
    void testMetrics() {
        LangtonStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(2);
        statistics.adjustVisitedCells(3);

        List<StatisticsMetric<LangtonStatistics>> metrics = LangtonStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(LangtonStatistics.KEY_ANT_CELLS, LangtonStatistics.KEY_VISITED_CELLS),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(2.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(5.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        LangtonStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(3);

        assertAll(
                () -> assertEquals(3, statistics.antCells()),
                () -> assertEquals(3, statistics.visitedCells())
        );
    }

    @Test
    void testAdjustAntCells() {
        LangtonStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(3);

        statistics.adjustAntCells(2);
        statistics.adjustAntCells(-1);

        assertAll(
                () -> assertEquals(4, statistics.antCells()),
                () -> assertEquals(3, statistics.visitedCells())
        );
    }

    @Test
    void testAdjustVisitedCells() {
        LangtonStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(3);

        statistics.adjustVisitedCells(4);
        statistics.adjustVisitedCells(-1);

        assertAll(
                () -> assertEquals(3, statistics.antCells()),
                () -> assertEquals(6, statistics.visitedCells())
        );
    }

    @Test
    void testToString() {
        LangtonStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(2);
        statistics.adjustVisitedCells(3);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("LangtonStatistics{")),
                () -> assertTrue(text.contains("antCells=2")),
                () -> assertTrue(text.contains("visitedCells=5"))
        );
    }

}
