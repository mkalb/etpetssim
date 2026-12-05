package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.executor.SimulationStepRunner;

import java.util.Random;

/**
 * Step runner of Sugarscape that applies the resource phase and then the agent phase.
 *
 * <p>The order follows the rules G, M, and R of Epstein and Axtell: the sugar grows back first, so that a cell
 * harvested in the agent phase shows no sugar at the end of the step. After both phases, the statistics recount the
 * cell counts, the total sugar, and the Gini coefficient from the whole grid model.
 */
public final class SugarStepRunner implements SimulationStepRunner<SugarStatistics> {

    private final SugarGridModel model;
    private final SugarConfig config;
    private final Random random;

    public SugarStepRunner(SugarGridModel model,
                           SugarConfig config,
                           Random random) {
        this.model = model;
        this.config = config;
        this.random = random;
    }

    public SugarGridModel model() {
        return model;
    }

    @Override
    public void performStep(int stepIndex, SugarStatistics statistics) {
        SugarResourceLogic.apply(model, config);
        SugarAgentLogic.apply(model, config, random, stepIndex, statistics);
        statistics.setCellCounts(SugarCensus.from(model));
    }

}
