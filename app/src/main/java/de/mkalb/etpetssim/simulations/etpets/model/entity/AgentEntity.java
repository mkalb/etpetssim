package de.mkalb.etpetssim.simulations.etpets.model.entity;

/**
 * Contract for agent entities in the Extraterrestrial pets simulation.
 */
public sealed interface AgentEntity extends EtpetsEntity
        permits NoAgent, Pet, PetEgg {

    /**
     * Returns the identifier of this agent.
     *
     * <p>The default is {@code 0}, used by agents without an identity such as {@link NoAgent}.
     *
     * @return the agent identifier
     */
    default long id() {
        return 0;
    }

}
