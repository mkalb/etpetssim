package de.mkalb.etpetssim.simulations.core.viewmodel;

import de.mkalb.etpetssim.engine.executor.StepTimingStatistics;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SimulationStepEventTest {

    @Test
    void testRecord() {
        var timing = new StepTimingStatistics(20, 10, 30, 140, 20);
        var event = new SimulationStepEvent(true, 7, timing, false);
        var eventAtZero = new SimulationStepEvent(false, 0, StepTimingStatistics.empty(), true);

        assertAll(
                () -> assertTrue(event.batchModeRunning()),
                () -> assertEquals(7, event.stepCount()),
                () -> assertEquals(timing, event.stepTimingStatistics()),
                () -> assertFalse(event.finalStep()),
                () -> assertEquals(0, eventAtZero.stepCount())
        );
    }

    @Test
    void testConstructorRejectsNegativeStepCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new SimulationStepEvent(false, -1, StepTimingStatistics.empty(), false));
    }

}
