package de.mkalb.etpetssim.simulations.wator.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.ArrayGridModel;
import de.mkalb.etpetssim.simulations.wator.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class WatorTerminationConditionTest {

    private static final GridStructure STRUCTURE = new GridStructure(
            new GridTopology(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY),
            new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE + 2));

    private static WatorStatistics createStatistics(int fishCells, int sharkCells) {
        var statistics = new WatorStatistics(STRUCTURE);
        statistics.initializeStartupCellCounts(fishCells, sharkCells);
        return statistics;
    }

    @ParameterizedTest
    @CsvSource({
            "10, 5,  false",
            "0,  5,  false",
            "79, 1,  false",
            "0,  0,  true",
            "10, 0,  false",
            "72, 0,  false",
            "73, 0,  true",
            "80, 0,  true"
    })
    void testIsFinished(int fishCells, int sharkCells, boolean expected) {
        var model = new ArrayGridModel<WatorEntity>(STRUCTURE, TerrainConstant.WATER);

        // The grid has 80 cells; the fish end the run above 90% of them, which are 72 cells.
        assertEquals(expected,
                new WatorTerminationCondition().isFinished(model, 1, createStatistics(fishCells, sharkCells)));
    }

}
