package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.executor.SimulationStepRunner;

import java.util.Random;

/**
 * Step runner of Extraterrestrial pets that applies the agent, resource, and terrain phases in this order.
 */
public final class EtpetsStepRunner implements SimulationStepRunner<EtpetsStatistics> {

    private final EtpetsGridModel model;
    private final EtpetsConfig config;
    private final Random random;
    private final EtpetsIdSequence idSequence;

    public EtpetsStepRunner(EtpetsGridModel model,
                            EtpetsConfig config,
                            Random random,
                            EtpetsIdSequence idSequence) {
        this.model = model;
        this.config = config;
        this.random = random;
        this.idSequence = idSequence;
    }

    public EtpetsGridModel model() {
        return model;
    }

    @Override
    public void performStep(int stepIndex, EtpetsStatistics statistics) {
        EtpetsAgentLogic.apply(model, config, random, idSequence, stepIndex, statistics);
        EtpetsResourceLogic.apply(model);
        EtpetsTerrainLogic.apply(model);
    }

}
