package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.executor.SimulationTerminationCondition;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;

/**
 * Termination condition of Extraterrestrial pets that ends the simulation when neither an active pet nor an egg is
 * left.
 */
public final class EtpetsTerminationCondition
        implements SimulationTerminationCondition<EtpetsEntity, EtpetsGridModel, EtpetsStatistics> {

    @Override
    public boolean isFinished(EtpetsGridModel model, int stepCount, EtpetsStatistics statistics) {
        return (statistics.activePetCells() <= 0) && (statistics.eggCells() <= 0);
    }

}
