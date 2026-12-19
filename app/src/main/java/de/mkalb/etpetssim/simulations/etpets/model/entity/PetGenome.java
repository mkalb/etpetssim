package de.mkalb.etpetssim.simulations.etpets.model.entity;

import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;

import java.util.Random;

/**
 * Immutable genome wrapper for Extraterrestrial pets.
 *
 * @param traits the encoded pet traits used for gameplay behavior
 */
public record PetGenome(PetTraits traits) {

    /**
     * Creates a child genome that takes each trait from one of its parents and applies optional mutation.
     *
     * <p>The traits are processed in the order of the {@link PetTraits} components. For each trait, a random choice
     * first selects the parent that passes it on; then the trait mutates with {@code mutationChancePerTrait} by
     * {@code mutationDelta} times its inherited value, in a random direction. The result is rounded for integer traits
     * and clamped to the trait ranges in {@link EtpetsBalance}.
     *
     * @param parentA                the first parent genome
     * @param parentB                the second parent genome
     * @param random                 the random source for the choice of the parents and the mutation
     * @param mutationChancePerTrait the mutation probability per trait
     * @param mutationDelta          the relative mutation strength
     * @return the derived child genome
     */
    public static PetGenome fromParents(PetGenome parentA,
                                        PetGenome parentB,
                                        Random random,
                                        double mutationChancePerTrait,
                                        double mutationDelta) {
        PetTraits traitsA = parentA.traits();
        PetTraits traitsB = parentB.traits();

        double inheritedMaxEnergy = pickParentTraits(traitsA, traitsB, random).maxEnergy();
        int maxEnergy = Math.clamp(
                Math.round(mutate(inheritedMaxEnergy, random, mutationChancePerTrait, mutationDelta)),
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX);

        double inheritedMovementCostModifier = pickParentTraits(traitsA, traitsB, random).movementCostModifier();
        double movementCostModifier = Math.clamp(
                mutate(inheritedMovementCostModifier, random, mutationChancePerTrait, mutationDelta),
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX);

        double inheritedReproductionMinEnergy = pickParentTraits(traitsA, traitsB, random).reproductionMinEnergy();
        int reproductionMinEnergy = Math.clamp(
                Math.round(mutate(inheritedReproductionMinEnergy, random, mutationChancePerTrait, mutationDelta)),
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MAX);

        double inheritedReproductionCooldown = pickParentTraits(traitsA, traitsB, random).reproductionCooldown();
        int reproductionCooldown = Math.clamp(
                Math.round(mutate(inheritedReproductionCooldown, random, mutationChancePerTrait, mutationDelta)),
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX);

        return new PetGenome(new PetTraits(maxEnergy, movementCostModifier, reproductionMinEnergy,
                reproductionCooldown));
    }

    private static PetTraits pickParentTraits(PetTraits traitsA, PetTraits traitsB, Random random) {
        return random.nextBoolean() ? traitsA : traitsB;
    }

    private static double mutate(double inheritedValue, Random random, double mutationChance, double mutationDelta) {
        if (random.nextDouble() < mutationChance) {
            double sign = random.nextBoolean() ? 1.0d : -1.0d;
            return inheritedValue + (sign * mutationDelta * inheritedValue);
        }
        return inheritedValue;
    }

}
