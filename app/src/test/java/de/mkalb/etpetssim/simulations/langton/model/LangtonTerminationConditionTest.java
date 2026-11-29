package de.mkalb.etpetssim.simulations.langton.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.ArrayGridModel;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.simulations.langton.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class LangtonTerminationConditionTest {

    @ParameterizedTest
    @CsvSource({
            "0, 1, true",
            "1, 1, false",
            "2, 63, false",
            "1, 64, true",
            "0, 64, true"
    })
    void testIsFinished(int antCells, int visitedCells, boolean expected) {
        GridStructure structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY),
                new GridSize(GridSize.MIN_SIZE, GridSize.MIN_SIZE));
        var model = new LangtonGridModel(structure,
                new ArrayGridModel<>(structure, TerrainConstant.UNVISITED),
                new SparseGridModel<>(structure, NoAgent.NO_AGENT));
        var statistics = new LangtonStatistics(structure);
        statistics.initializeStartupCellCounts(antCells);
        statistics.adjustCellCounts(0, visitedCells - antCells);

        assertEquals(expected, new LangtonTerminationCondition().isFinished(model, 1, statistics));
    }

}
