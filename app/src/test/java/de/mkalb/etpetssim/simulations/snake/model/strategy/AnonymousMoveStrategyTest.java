package de.mkalb.etpetssim.simulations.snake.model.strategy;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class AnonymousMoveStrategyTest {

    @Test
    void testCode() {
        AnonymousMoveStrategy strategy = _ -> Optional.empty();

        assertEquals(strategy.toString(), strategy.code());
    }

    @Test
    void testLabelKey() {
        AnonymousMoveStrategy strategy = _ -> Optional.empty();

        assertEquals(strategy.toString(), strategy.labelKey());
    }

}
