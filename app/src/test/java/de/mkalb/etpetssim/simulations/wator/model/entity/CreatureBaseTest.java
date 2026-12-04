package de.mkalb.etpetssim.simulations.wator.model.entity;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class CreatureBaseTest {

    @Test
    void testAgeAtStepIndex() {
        CreatureBase creature = new Fish(1L, 3);

        assertAll(
                () -> assertEquals(0, creature.ageAtStepIndex(3)),
                () -> assertEquals(7, creature.ageAtStepIndex(10))
        );
    }

    @Test
    void testAgeAtStepIndexForInitialCreature() {
        CreatureBase creature = new Shark(1L, -5, 8);

        assertEquals(5, creature.ageAtStepIndex(0));
    }

    @Test
    void testAgeAtStepCount() {
        CreatureBase creature = new Fish(1L, 3);

        assertAll(
                () -> assertEquals(0, creature.ageAtStepCount(4)),
                () -> assertEquals(7, creature.ageAtStepCount(11))
        );
    }

    @Test
    void testReproductionCount() {
        CreatureBase creature = new Fish(1L, 0);

        assertEquals(0, creature.reproductionCount());
    }

    @Test
    void testStepIndexOfLastReproduction() {
        CreatureBase creature = new Fish(1L, 0);

        assertEquals(OptionalInt.empty(), creature.stepIndexOfLastReproduction());
    }

    @Test
    void testReproduce() {
        CreatureBase creature = new Shark(1L, 0, 8);

        creature.reproduce(new Shark(2L, 5, 8));
        creature.reproduce(new Shark(3L, 9, 8));

        assertAll(
                () -> assertEquals(2, creature.reproductionCount()),
                () -> assertEquals(OptionalInt.of(9), creature.stepIndexOfLastReproduction())
        );
    }

}
