package de.mkalb.etpetssim.simulations.etpets.model.entity;

import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class PetGenomeTest {

    private static final double TOLERANCE = 1.0e-9d;

    private static PetGenome createGenome(int maxEnergy,
                                          double movementCostModifier,
                                          int reproductionMinEnergy,
                                          int reproductionCooldown) {
        return new PetGenome(new PetTraits(maxEnergy, movementCostModifier, reproductionMinEnergy,
                reproductionCooldown));
    }

    private static void assertTraits(PetTraits expected, PetTraits actual) {
        assertAll(
                () -> assertEquals(expected.maxEnergy(), actual.maxEnergy()),
                () -> assertEquals(expected.movementCostModifier(), actual.movementCostModifier(), TOLERANCE),
                () -> assertEquals(expected.reproductionMinEnergy(), actual.reproductionMinEnergy()),
                () -> assertEquals(expected.reproductionCooldown(), actual.reproductionCooldown())
        );
    }

    @Test
    void testFromParents() {
        PetGenome parentA = createGenome(80, 0.6d, 40, 120);
        PetGenome parentB = createGenome(91, 1.0d, 51, 181);

        PetGenome childOfA = PetGenome.fromParents(parentA, parentB, new StubRandom(0.0d, true), 0.0d, 0.1d);
        PetGenome childOfB = PetGenome.fromParents(parentA, parentB, new StubRandom(0.0d, false), 0.0d, 0.1d);

        assertAll(
                () -> assertTraits(parentA.traits(), childOfA.traits()),
                () -> assertTraits(parentB.traits(), childOfB.traits())
        );
    }

    @Test
    void testFromParentsTakesEachTraitFromOneParent() {
        PetGenome parentA = createGenome(80, 0.6d, 40, 120);
        PetGenome parentB = createGenome(91, 1.0d, 51, 181);

        PetGenome child = PetGenome.fromParents(parentA, parentB,
                new StubRandom(0.0d, true, false, true, false), 0.0d, 0.1d);

        assertTraits(new PetTraits(80, 1.0d, 40, 181), child.traits());
    }

    @Test
    void testFromParentsAppliesMutation() {
        PetGenome parentA = createGenome(100, 1.0d, 50, 200);
        PetGenome parentB = createGenome(100, 1.0d, 50, 200);

        PetGenome increased = PetGenome.fromParents(parentA, parentB, new StubRandom(0.0d, true), 1.0d, 0.1d);
        PetGenome decreased = PetGenome.fromParents(parentA, parentB, new StubRandom(0.0d, false), 1.0d, 0.1d);

        assertAll(
                () -> assertTraits(new PetTraits(110, 1.1d, 55, 220), increased.traits()),
                () -> assertTraits(new PetTraits(90, 0.9d, 45, 180), decreased.traits())
        );
    }

    @Test
    void testFromParentsClampsToTraitRanges() {
        PetGenome maxParent = createGenome(
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX);
        PetGenome minParent = createGenome(
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN);

        PetGenome aboveMax = PetGenome.fromParents(maxParent, maxParent, new StubRandom(0.0d, true), 1.0d, 0.5d);
        PetGenome belowMin = PetGenome.fromParents(minParent, minParent, new StubRandom(0.0d, false), 1.0d, 0.5d);

        assertAll(
                () -> assertTraits(maxParent.traits(), aboveMax.traits()),
                () -> assertTraits(minParent.traits(), belowMin.traits())
        );
    }

    private static final class StubRandom extends Random {

        private final double nextDoubleValue;
        private final boolean[] nextBooleanValues;
        private int nextBooleanIndex;

        private StubRandom(double nextDoubleValue, boolean... nextBooleanValues) {
            this.nextDoubleValue = nextDoubleValue;
            this.nextBooleanValues = nextBooleanValues.clone();
        }

        @Override
        public double nextDouble() {
            return nextDoubleValue;
        }

        @Override
        public boolean nextBoolean() {
            boolean value = nextBooleanValues[nextBooleanIndex % nextBooleanValues.length];
            nextBooleanIndex++;
            return value;
        }

    }

}
