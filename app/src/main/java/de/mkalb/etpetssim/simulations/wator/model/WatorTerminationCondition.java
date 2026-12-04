package de.mkalb.etpetssim.simulations.wator.model;

import de.mkalb.etpetssim.engine.executor.SimulationTerminationCondition;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;

/**
 * Termination condition of Wa-Tor that ends the simulation when no shark is left and the fish have either died out
 * or fill more than {@link WatorBalance#TERMINATION_FISH_MAX_SHARE} of all cells.
 *
 * <p>As long as sharks are left, the simulation continues, even without fish.
 */
public final class WatorTerminationCondition implements SimulationTerminationCondition<WatorEntity,
        ReadableGridModel<WatorEntity>, WatorStatistics> {

    @Override
    public boolean isFinished(ReadableGridModel<WatorEntity> model, int stepCount, WatorStatistics statistics) {
        return (statistics.sharkCells() == 0)
                && ((statistics.fishCells() == 0)
                || (statistics.fishCells() > (statistics.totalCells() * WatorBalance.TERMINATION_FISH_MAX_SHARE)));
    }

}
