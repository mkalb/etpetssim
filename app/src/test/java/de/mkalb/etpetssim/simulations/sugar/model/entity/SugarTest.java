package de.mkalb.etpetssim.simulations.sugar.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class SugarTest {

    @Test
    void testConstructor() {
        Sugar sugar = new Sugar(4, 3);

        assertAll(
                () -> assertEquals(4, sugar.maxAmount()),
                () -> assertEquals(3, sugar.currentAmount())
        );
    }

    @Test
    void testAdjustAmount() {
        Sugar sugar = new Sugar(4, 3);

        sugar.adjustAmount(5);
        int raised = sugar.currentAmount();
        sugar.adjustAmount(-9);

        assertAll(
                () -> assertEquals(4, raised),
                () -> assertEquals(0, sugar.currentAmount())
        );
    }

    @Test
    void testToDisplayString() {
        Sugar sugar = new Sugar(4, 3);

        assertEquals("[SUGAR A=3/4]", sugar.toDisplayString());
    }

}
