package de.mkalb.etpetssim.simulations.etpets.model.entity;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * Pet of ET Pets, the agent that waits, moves, eats, and reproduces by the best-scored action.
 */
public final class Pet implements AgentEntity {

    private final int id;
    private final @Nullable Integer parentAId;
    private final @Nullable Integer parentBId;
    private final int stepIndexOfBirth;
    private final PetTraits traits;
    private final Deque<GridCoordinate> movementHistory;
    private int currentEnergy;
    private @Nullable Integer stepIndexOfLastReproduction;
    private @Nullable PetLastAction lastAction;
    private boolean dead;

    public Pet(int id,
               @Nullable Integer parentAId,
               @Nullable Integer parentBId,
               int stepIndexOfBirth,
               int initialEnergy,
               PetTraits traits) {
        this.id = id;
        this.parentAId = parentAId;
        this.parentBId = parentBId;
        this.stepIndexOfBirth = stepIndexOfBirth;
        currentEnergy = initialEnergy;
        this.traits = traits;
        movementHistory = new ArrayDeque<>();
    }

    @Override
    public String descriptorId() {
        return EtpetsEntity.DESCRIPTOR_ID_PET;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public int id() {
        return id;
    }

    public @Nullable Integer parentAId() {
        return parentAId;
    }

    public @Nullable Integer parentBId() {
        return parentBId;
    }

    public int stepIndexOfBirth() {
        return stepIndexOfBirth;
    }

    public PetTraits traits() {
        return traits;
    }

    public PetGenome traitsGenome() {
        return new PetGenome(traits);
    }

    public int currentEnergy() {
        return currentEnergy;
    }

    public boolean canEat() {
        return currentEnergy < traits.maxEnergy();
    }

    public int ageAtStepIndex(int stepIndex) {
        return stepIndex - stepIndexOfBirth;
    }

    public int ageAtStepCount(int stepCount) {
        return ageAtStepIndex(stepCount - 1);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean hasReachedAgingEffectsAge(int stepIndex, int agingEffectsAge) {
        return ageAtStepIndex(stepIndex) >= agingEffectsAge;
    }

    public int agingStepsAtStepIndex(int stepIndex, int agingEffectsAge) {
        return Math.max(0, ageAtStepIndex(stepIndex) - agingEffectsAge);
    }

    public void adjustEnergy(int delta) {
        currentEnergy = Math.min(currentEnergy + delta, traits.maxEnergy());
    }

    public boolean hasCoordinateInMovementHistory(GridCoordinate coordinate) {
        return movementHistory.contains(coordinate);
    }

    public @Nullable PetLastAction lastAction() {
        return lastAction;
    }

    public void recordLastAction(PetActionType type, int score) {
        lastAction = new PetLastAction(type, score);
    }

    public void recordMoveFrom(GridCoordinate fromCoordinate) {
        movementHistory.addFirst(fromCoordinate);
        if (movementHistory.size() > EtpetsBalance.PET_MOVE_HISTORY_LENGTH) {
            movementHistory.removeLast();
        }
    }

    public boolean isReproductionEligibleByState(int stepIndex, int fertilityAge) {
        return !dead
                && (currentEnergy >= traits.reproductionMinEnergy())
                && hasReproductionIntervalPassed(stepIndex)
                && (ageAtStepIndex(stepIndex) >= fertilityAge);
    }

    public void recordReproduction(int stepIndex) {
        stepIndexOfLastReproduction = stepIndex;
    }

    public boolean isDead() {
        return dead;
    }

    public void die() {
        dead = true;
    }

    @Override
    public String toDisplayString() {
        String lastActionDisplay = (lastAction != null)
                ? (lastAction.type().name() + "@" + lastAction.score())
                : "-";
        String lastReproductionDisplay = (stepIndexOfLastReproduction != null)
                ? String.valueOf(stepIndexOfLastReproduction)
                : "-";
        return String.format(Locale.ROOT, "[PET #%d *%d E=%d R=%s A=%s%s]",
                id,
                stepIndexOfBirth,
                currentEnergy,
                lastReproductionDisplay,
                lastActionDisplay,
                dead ? " †" : "");
    }

    @Override
    public String toString() {
        return "Pet{" +
                "id=" + id +
                ", parentAId=" + parentAId +
                ", parentBId=" + parentBId +
                ", stepIndexOfBirth=" + stepIndexOfBirth +
                ", traits=" + traits +
                ", currentEnergy=" + currentEnergy +
                ", stepIndexOfLastReproduction=" + stepIndexOfLastReproduction +
                ", movementHistory=" + movementHistory +
                ", lastAction=" + lastAction +
                ", dead=" + dead +
                '}';
    }

    /**
     * Returns whether the minimum reproduction interval of the traits has passed since the last reproduction.
     *
     * @param stepIndex the index of the current step
     * @return {@code true} if the pet has not reproduced yet, or if at least {@code reproductionCooldown} steps have
     * passed since its last reproduction
     */
    private boolean hasReproductionIntervalPassed(int stepIndex) {
        return (stepIndexOfLastReproduction == null)
                || ((stepIndex - stepIndexOfLastReproduction) >= traits.reproductionCooldown());
    }

    /**
     * Last action that a pet chose, with the score that decided the choice.
     *
     * @param type  the type of the chosen action
     * @param score the score of the chosen action
     */
    public record PetLastAction(PetActionType type, int score) {
    }

}
