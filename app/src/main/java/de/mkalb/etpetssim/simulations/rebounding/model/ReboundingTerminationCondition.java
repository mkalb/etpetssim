package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.executor.SimulationTerminationCondition;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;

/**
 * Termination condition of Rebounding Entities that ends the simulation when at most one rebounder is left.
 *
 * <p>A run may never end: a rebounder keeps its kind of direction, because reversing and mirroring turn a straight
 * direction into a straight one and a diagonal direction into a diagonal one. A straight rebounder therefore stays in
 * its column or row forever, and rebounders whose paths never cross are never knocked out.
 */
public final class ReboundingTerminationCondition implements SimulationTerminationCondition<ReboundingEntity,
        ReadableGridModel<ReboundingEntity>, ReboundingStatistics> {

    @Override
    public boolean isFinished(ReadableGridModel<ReboundingEntity> model,
                              int stepCount,
                              ReboundingStatistics statistics) {
        return statistics.rebounderCells() <= 1;
    }

}
