package de.mkalb.etpetssim.simulations.etpets.model;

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

final class EtpetsStatisticsTest {

    private static final double DELTA = 1.0e-9d;

    private static EtpetsStatistics createStatistics() {
        return new EtpetsStatistics(new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE * 2)));
    }

    @Test
    void testConstructor() {
        EtpetsStatistics statistics = createStatistics();

        assertAll(
                () -> assertEquals(GridSize.MIN_SIZE * GridSize.MIN_SIZE * 2, statistics.totalCells()),
                () -> assertEquals(0, statistics.activePetCells()),
                () -> assertEquals(0, statistics.eggCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testMetrics() {
        EtpetsStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);
        statistics.adjustCumulativePetDeathCount(3);

        List<StatisticsMetric<EtpetsStatistics>> metrics = EtpetsStatistics.metrics();

        assertAll(
                () -> assertEquals(List.of(EtpetsStatistics.KEY_ACTIVE_PET_CELLS, EtpetsStatistics.KEY_EGG_CELLS,
                                EtpetsStatistics.KEY_CUMULATIVE_PET_DEATH_COUNT),
                        metrics.stream().map(StatisticsMetric::key).toList()),
                () -> assertEquals(5.0d, metrics.getFirst().extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(2.0d, metrics.get(1).extractor().applyAsDouble(statistics), DELTA),
                () -> assertEquals(3.0d, metrics.get(2).extractor().applyAsDouble(statistics), DELTA)
        );
    }

    @Test
    void testInitializeStartupCellCounts() {
        EtpetsStatistics statistics = createStatistics();

        statistics.initializeStartupCellCounts(5, 2);

        assertAll(
                () -> assertEquals(5, statistics.activePetCells()),
                () -> assertEquals(2, statistics.eggCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testAdjustActivePetCells() {
        EtpetsStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustActivePetCells(3);
        statistics.adjustActivePetCells(-1);

        assertAll(
                () -> assertEquals(7, statistics.activePetCells()),
                () -> assertEquals(2, statistics.eggCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testAdjustEggCells() {
        EtpetsStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustEggCells(3);
        statistics.adjustEggCells(-1);

        assertAll(
                () -> assertEquals(5, statistics.activePetCells()),
                () -> assertEquals(4, statistics.eggCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testAdjustCumulativePetDeathCount() {
        EtpetsStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);

        statistics.adjustCumulativePetDeathCount(3);
        statistics.adjustCumulativePetDeathCount(1);

        assertAll(
                () -> assertEquals(5, statistics.activePetCells()),
                () -> assertEquals(2, statistics.eggCells()),
                () -> assertEquals(4, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testAdjustCumulativePetDeathCountStopsAtMaxValue() {
        EtpetsStatistics statistics = createStatistics();

        statistics.adjustCumulativePetDeathCount(Integer.MAX_VALUE - 1);
        statistics.adjustCumulativePetDeathCount(2);

        assertEquals(Integer.MAX_VALUE, statistics.cumulativePetDeathCount());
    }

    @Test
    void testToString() {
        EtpetsStatistics statistics = createStatistics();
        statistics.initializeStartupCellCounts(5, 2);
        statistics.adjustCumulativePetDeathCount(3);

        String text = statistics.toString();

        assertAll(
                () -> assertTrue(text.startsWith("EtpetsStatistics{")),
                () -> assertTrue(text.contains("activePetCells=5")),
                () -> assertTrue(text.contains("eggCells=2")),
                () -> assertTrue(text.contains("cumulativePetDeathCount=3"))
        );
    }

}
