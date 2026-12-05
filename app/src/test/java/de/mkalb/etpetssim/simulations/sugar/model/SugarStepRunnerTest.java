package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.INITIAL_ENERGY;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.METABOLISM_RATE;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createAgent;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createConfig;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createGridModel;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class SugarStepRunnerTest {

    private static final int REGENERATION_RATE = 1;

    @Test
    void testPerformStep() {
        SugarConfig config = createConfig(1, REGENERATION_RATE);
        SugarGridModel model = createGridModel(config);
        GridCoordinate agentCoordinate = new GridCoordinate(3, 3);
        Agent agent = createAgent(config, INITIAL_ENERGY, 0);
        model.agentModel().setEntity(agentCoordinate, agent);
        Sugar harvestedSugar = new Sugar(10, 4);
        Sugar untouchedSugar = new Sugar(10, 4);
        model.resourceModel().setEntity(agentCoordinate, harvestedSugar);
        model.resourceModel().setEntity(new GridCoordinate(7, 7), untouchedSugar);
        SugarStatistics statistics = new SugarStatistics(model.structure());
        SugarStepRunner runner = new SugarStepRunner(model, config, new Random(1L));

        runner.performStep(1, statistics);

        assertAll(
                () -> assertSame(agent, model.agentModel().getEntity(agentCoordinate)),
                () -> assertEquals(0, harvestedSugar.currentAmount()),
                () -> assertEquals(4 + REGENERATION_RATE, untouchedSugar.currentAmount()),
                () -> assertEquals((INITIAL_ENERGY + 4 + REGENERATION_RATE) - METABOLISM_RATE, agent.currentEnergy()),
                () -> assertEquals(2, statistics.resourceCells()),
                () -> assertEquals(1, statistics.agentCells()),
                () -> assertEquals(4 + REGENERATION_RATE, statistics.totalSugar()),
                () -> assertEquals(0, statistics.agentEnergyGiniPercent())
        );
    }

}
