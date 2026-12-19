package de.mkalb.etpetssim.simulations.etpets.model.entity;

import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;

/**
 * Immutable trait bundle of Extraterrestrial pets describing a pet genome.
 *
 * <p>Each trait lies within its {@code PET_TRAITS_*_MIN} and {@code PET_TRAITS_*_MAX} bounds in
 * {@link EtpetsBalance}.
 *
 * @param maxEnergy             the maximum energy capacity
 * @param movementCostModifier  the movement energy cost modifier
 * @param reproductionMinEnergy the minimum energy required for reproduction
 * @param reproductionCooldown  the minimum number of steps between two reproductions
 */
public record PetTraits(
        int maxEnergy,
        double movementCostModifier,
        int reproductionMinEnergy,
        int reproductionCooldown) {

    /**
     * Creates a trait bundle.
     *
     * @throws IllegalArgumentException if a trait lies outside its range in {@link EtpetsBalance}
     */
    public PetTraits {
        if ((maxEnergy < EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN)
                || (maxEnergy > EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX)) {
            throw new IllegalArgumentException("maxEnergy must be in [" + EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN + ", "
                    + EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX + "], but was: " + maxEnergy);
        }
        if (!(movementCostModifier >= EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN)
                || !(movementCostModifier <= EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX)) {
            throw new IllegalArgumentException("movementCostModifier must be in ["
                    + EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN + ", "
                    + EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX + "], but was: " + movementCostModifier);
        }
        if ((reproductionMinEnergy < EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN)
                || (reproductionMinEnergy > EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MAX)) {
            throw new IllegalArgumentException("reproductionMinEnergy must be in ["
                    + EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN + ", "
                    + EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MAX + "], but was: " + reproductionMinEnergy);
        }
        if ((reproductionCooldown < EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN)
                || (reproductionCooldown > EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX)) {
            throw new IllegalArgumentException("reproductionCooldown must be in ["
                    + EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN + ", "
                    + EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX + "], but was: " + reproductionCooldown);
        }
    }

    private static double normalize(double value, double min, double max) {
        return (value - min) / (max - min);
    }

    /**
     * Computes a normalized aggregate quality score of the advantageous trait values.
     *
     * <p>A higher {@code maxEnergy}, a lower {@code movementCostModifier}, and a shorter {@code reproductionCooldown}
     * raise the score with equal weight. {@code reproductionMinEnergy} is a threshold, not a quality, and does not
     * count.
     *
     * @return the average of the normalized trait terms, from {@code 0.0} (all three traits at their least
     * advantageous value) to {@code 1.0} (all three traits at their most advantageous value)
     */
    public double genomeQualityScore() {
        double normalizedMaxEnergy = normalize(maxEnergy,
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX);
        double normalizedMovementCostModifier = normalize(movementCostModifier,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX);
        double normalizedReproductionCooldown = normalize(reproductionCooldown,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX);
        return (normalizedMaxEnergy + (1.0d - normalizedMovementCostModifier) + (1.0d - normalizedReproductionCooldown))
                / 3.0d;
    }

}
