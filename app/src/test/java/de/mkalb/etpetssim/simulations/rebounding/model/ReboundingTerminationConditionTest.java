package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.TerrainConstant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class ReboundingTerminationConditionTest {

    private static final GridStructure STRUCTURE = new GridStructure(
            new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
            new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE));

    private static ReboundingStatistics createStatistics(int wallCells, int rebounderCells) {
        var statistics = new ReboundingStatistics(STRUCTURE);
        statistics.initializeStartupCellCounts(wallCells, rebounderCells);
        return statistics;
    }

    @ParameterizedTest
    @CsvSource({
            "0,  0, true",
            "0,  1, true",
            "10, 1, true",
            "0,  2, false",
            "10, 5, false"
    })
    void testIsFinished(int wallCells, int rebounderCells, boolean expected) {
        var model = new SparseGridModel<ReboundingEntity>(STRUCTURE, TerrainConstant.GROUND);

        assertEquals(expected,
                new ReboundingTerminationCondition().isFinished(model, 1, createStatistics(wallCells, rebounderCells)));
    }

}
