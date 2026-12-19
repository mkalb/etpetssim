package de.mkalb.etpetssim.simulations.etpets.shared;

import de.mkalb.etpetssim.simulations.core.shared.SimulationUserActionContext;

/**
 * Identifies which Extraterrestrial pets edit action should be applied.
 */
public sealed interface EtpetsUserActionContext extends SimulationUserActionContext
        permits EtpetsUserActionContext.FixedAction, EtpetsUserActionContext.SetTerrain,
        EtpetsUserActionContext.SetResource {

    /**
     * Fixed actions that do not require additional parameters.
     */
    enum FixedAction implements EtpetsUserActionContext {
        REMOVE_AGENT
    }

    /**
     * Parameterized context for setting terrain.
     *
     * @param terrainChoice selected terrain
     */
    record SetTerrain(EtpetsTerrainChoice terrainChoice) implements EtpetsUserActionContext {
    }

    /**
     * Parameterized context for setting resources.
     *
     * @param resourceChoice selected resource
     */
    record SetResource(EtpetsResourceChoice resourceChoice) implements EtpetsUserActionContext {
    }

}
