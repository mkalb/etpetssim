package de.mkalb.etpetssim.simulations.sugar.model.entity;

import java.util.Locale;

/**
 * Agent of Sugarscape that moves to sugar, harvests it, and consumes energy by its metabolism.
 *
 * <p>Each agent has its own vision range, metabolism rate, and maximum age, which stay fixed for its life.
 */
public final class Agent implements AgentEntity {

    private final int visionRange;
    private final int metabolismRate;
    private final int maxAge;
    private final int stepIndexOfSpawn;
    private int currentEnergy;

    public Agent(int visionRange, int metabolismRate, int maxAge, int initialEnergy, int stepIndexOfSpawn) {
        this.visionRange = visionRange;
        this.metabolismRate = metabolismRate;
        this.maxAge = maxAge;
        currentEnergy = initialEnergy;
        this.stepIndexOfSpawn = stepIndexOfSpawn;
    }

    @Override
    public String descriptorId() {
        return SugarEntity.DESCRIPTOR_ID_AGENT;
    }

    public int visionRange() {
        return visionRange;
    }

    public int metabolismRate() {
        return metabolismRate;
    }

    public int maxAge() {
        return maxAge;
    }

    public int currentEnergy() {
        return currentEnergy;
    }

    public void adjustEnergy(int delta) {
        currentEnergy += delta;
    }

    public int stepIndexOfSpawn() {
        return stepIndexOfSpawn;
    }

    public int ageAtStepIndex(int stepIndex) {
        return stepIndex - stepIndexOfSpawn;
    }

    public int ageAtStepCount(int stepCount) {
        return ageAtStepIndex(stepCount - 1);
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public String toDisplayString() {
        return String.format(Locale.ROOT, "[AGENT *%d E=%d V=%d M=%d A=%d]",
                stepIndexOfSpawn,
                currentEnergy,
                visionRange,
                metabolismRate,
                maxAge);
    }

    @Override
    public String toString() {
        return "Agent{" +
                "visionRange=" + visionRange +
                ", metabolismRate=" + metabolismRate +
                ", maxAge=" + maxAge +
                ", stepIndexOfSpawn=" + stepIndexOfSpawn +
                ", currentEnergy=" + currentEnergy +
                '}';
    }

}
