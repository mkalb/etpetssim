package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Random;

import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.METABOLISM_RATE;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createAgent;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createConfig;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createGridModel;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class SugarTerminationConditionTest {

    @ParameterizedTest
    @CsvSource({
            "0, true",
            "1, false",
            "5, false"
    })
    void testIsFinished(int agentCells, boolean expected) {
        SugarGridModel model = createGridModel(createConfig(1, 1));
        SugarStatistics statistics = new SugarStatistics(model.structure());
        statistics.adjustAgentCells(agentCells);

        assertEquals(expected, new SugarTerminationCondition().isFinished(model, 1, statistics));
    }

    @ParameterizedTest
    @EnumSource(SugarDeathMode.class)
    void testIsFinishedDependsOnDeathModeWhenLastAgentStarves(SugarDeathMode deathMode) {
        SugarConfig config = createConfig(1, 1, deathMode);
        SugarGridModel model = createGridModel(config);
        model.agentModel().setEntity(new GridCoordinate(3, 3), createAgent(config, METABOLISM_RATE, 0));
        SugarStatistics statistics = new SugarStatistics(model.structure());
        statistics.adjustAgentCells(1);

        new SugarStepRunner(model, config, new Random(1L)).performStep(1, statistics);

        assertEquals(deathMode == SugarDeathMode.PERMADEATH,
                new SugarTerminationCondition().isFinished(model, 2, statistics));
    }

}
