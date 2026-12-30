package de.mkalb.etpetssim.simulations.wator.model.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class CreatureBaseTest {

    @ParameterizedTest
    @CsvSource({
            "3,  3,  0",
            "3,  10, 7",
            "-5, 0,  5"
    })
    void testAgeAtStepIndex(int stepIndexOfBirth, int stepIndex, int expectedAge) {
        CreatureBase creature = new Fish(1L, stepIndexOfBirth);

        assertEquals(expectedAge, creature.ageAtStepIndex(stepIndex));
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
    void testSetStepIndexOfLastReproduction() {
        CreatureBase creature = new Fish(1L, -13);

        creature.setStepIndexOfLastReproduction(-2);

        assertAll(
                () -> assertEquals(0, creature.reproductionCount()),
                () -> assertEquals(OptionalInt.of(-2), creature.stepIndexOfLastReproduction())
        );
    }

    @Test
    void testReproduceReplacesInitialLastReproduction() {
        CreatureBase creature = new Fish(1L, -13);
        creature.setStepIndexOfLastReproduction(-2);

        creature.reproduce(new Fish(2L, 1));

        assertAll(
                () -> assertEquals(1, creature.reproductionCount()),
                () -> assertEquals(OptionalInt.of(1), creature.stepIndexOfLastReproduction())
        );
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
