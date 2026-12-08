package de.mkalb.etpetssim.simulations.core.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class BaseSimulationStatisticsTest {

    private static final GridStructure STRUCTURE = new GridStructure(
            new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
            new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE));

    @Test
    void testConstructor() {
        var statistics = new BaseSimulationStatistics(STRUCTURE);

        assertAll(
                () -> assertEquals(0, statistics.stepCount()),
                () -> assertSame(STRUCTURE, statistics.gridStructure())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0,          0,          0",
            "0,          5,          5",
            "2147483646, 1,          2147483647",
            "2147483646, 2,          2147483647",
            "2147483647, 1,          2147483647",
            "2147483647, 2147483647, 2147483647"
    })
    void testAdjustCumulativeCount(int cumulativeCount, int delta, int expected) {
        assertEquals(expected, BaseSimulationStatistics.adjustCumulativeCount(cumulativeCount, delta));
    }

    @Test
    void testAdjustCumulativeCountRejectsNegativeDelta() {
        assertThrows(IllegalArgumentException.class, () -> BaseSimulationStatistics.adjustCumulativeCount(5, -1));
    }

    @Test
    void testSetStepCount() {
        var statistics = new BaseSimulationStatistics(STRUCTURE);

        statistics.setStepCount(3);

        assertEquals(3, statistics.stepCount());
    }

    @Test
    void testSetStepCountRejectsNegativeStepCount() {
        var statistics = new BaseSimulationStatistics(STRUCTURE);

        assertThrows(IllegalArgumentException.class, () -> statistics.setStepCount(-1));
    }

    @Test
    void testBaseToString() {
        var statistics = new BaseSimulationStatistics(STRUCTURE);
        statistics.setStepCount(3);

        assertEquals("gridStructure=" + STRUCTURE + ", stepCount=3", statistics.baseToString());
    }

}
