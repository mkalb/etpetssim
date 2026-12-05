package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.executor.SimulationTerminationCondition;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;

/**
 * Termination condition of Sugarscape that ends the simulation when no agent is left.
 *
 * <p>With the death mode {@code PERMADEATH}, dead agents are not replaced, so the run ends when the last agent has
 * starved. With {@code REPLACEMENT}, {@link SugarAgentLogic} spawns a replacement for every agent that dies, so the
 * condition is triggered only when the simulation is started without agents.
 */
public final class SugarTerminationCondition implements SimulationTerminationCondition<SugarEntity,
        SugarGridModel, SugarStatistics> {

    @Override
    public boolean isFinished(SugarGridModel model, int stepCount, SugarStatistics statistics) {
        return statistics.agentCells() == 0;
    }

}
