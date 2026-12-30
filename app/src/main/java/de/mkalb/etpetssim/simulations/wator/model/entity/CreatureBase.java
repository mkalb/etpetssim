package de.mkalb.etpetssim.simulations.wator.model.entity;

import org.jspecify.annotations.Nullable;

import java.util.OptionalInt;

/**
 * Base class of the Wa-Tor creatures.
 */
public abstract sealed class CreatureBase implements WatorEntity
        permits Fish, Shark {

    private final String descriptorId;
    private final long sequenceId;
    private final int stepIndexOfBirth;
    private int reproductionCount;
    private @Nullable Integer stepIndexOfLastReproduction;

    protected CreatureBase(String descriptorId, long sequenceId, int stepIndexOfBirth) {
        this.descriptorId = descriptorId;
        this.sequenceId = sequenceId;
        this.stepIndexOfBirth = stepIndexOfBirth;
    }

    @Override
    public final String descriptorId() {
        return descriptorId;
    }

    public final long sequenceId() {
        return sequenceId;
    }

    public final int stepIndexOfBirth() {
        return stepIndexOfBirth;
    }

    public final int ageAtStepIndex(int stepIndex) {
        return stepIndex - stepIndexOfBirth;
    }

    public final int ageAtStepCount(int stepCount) {
        return ageAtStepIndex(stepCount - 1);
    }

    public final int reproductionCount() {
        return reproductionCount;
    }

    /**
     * Returns the step index of the last reproduction, which can lie before the first step.
     *
     * <p>An initial creature can have a last reproduction although its {@link #reproductionCount()} is 0, because its
     * earlier children were never on the grid.
     *
     * @return the step index of the last reproduction, or an empty result if the creature has not reproduced yet
     */
    public final OptionalInt stepIndexOfLastReproduction() {
        return (stepIndexOfLastReproduction == null)
                ? OptionalInt.empty()
                : OptionalInt.of(stepIndexOfLastReproduction);
    }

    /**
     * Sets the step index of the last reproduction of an initial creature without counting a reproduction.
     *
     * @param stepIndexOfLastReproduction the step index of the last reproduction, negative for a reproduction before
     *                                    the first step
     */
    public final void setStepIndexOfLastReproduction(int stepIndexOfLastReproduction) {
        this.stepIndexOfLastReproduction = stepIndexOfLastReproduction;
    }

    /**
     * Counts a reproduction and records it at the step of birth of the given child.
     *
     * @param child the newly created child
     */
    public final void reproduce(CreatureBase child) {
        reproductionCount++;
        stepIndexOfLastReproduction = child.stepIndexOfBirth;
    }

    @Override
    public final boolean isAgent() {
        return true;
    }

    @Override
    public final boolean isWater() {
        return false;
    }

}
