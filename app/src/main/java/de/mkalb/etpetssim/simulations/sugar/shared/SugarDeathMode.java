package de.mkalb.etpetssim.simulations.sugar.shared;

/**
 * Death modes of the agents in Sugarscape.
 *
 * <p>Each mode determines whether agents age and whether a dead agent is replaced.
 */
public enum SugarDeathMode {

    /**
     * Agents do not die of old age, only by starvation; a dead agent is not replaced, so that the population shrinks
     * to the carrying capacity of the landscape (rules G and M of Epstein and Axtell).
     */
    PERMADEATH("sugardeathmode.permadeath"),

    /**
     * Agents die by starvation or at their maximum age; each dead agent is replaced by a new agent on a random free
     * cell (rule R of Epstein and Axtell).
     */
    REPLACEMENT("sugardeathmode.replacement");

    private final String resourceKey;

    SugarDeathMode(String resourceKey) {
        this.resourceKey = resourceKey;
    }

    /**
     * Returns the resource key of the label for this enum type as a whole.
     *
     * @return the resource key of the type label
     */
    public static String labelResourceKey() {
        return "sugardeathmode.label";
    }

    /**
     * Returns the resource key of the display text for this constant.
     *
     * @return the resource key of this constant
     */
    public String resourceKey() {
        return resourceKey;
    }

}
