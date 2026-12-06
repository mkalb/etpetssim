package de.mkalb.etpetssim.simulations.etpets.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createGridModel;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class EtpetsTerminationConditionTest {

    @ParameterizedTest
    @CsvSource({
            "0, 0, true",
            "1, 0, false",
            "0, 1, false",
            "3, 2, false"
    })
    void testIsFinished(int activePetCells, int eggCells, boolean expected) {
        EtpetsGridModel model = createGridModel();
        EtpetsStatistics statistics = new EtpetsStatistics(model.structure());
        statistics.initializeStartupCellCounts(activePetCells, eggCells);

        assertEquals(expected, new EtpetsTerminationCondition().isFinished(model, 1, statistics));
    }

}
