package de.mkalb.etpetssim.simulations.core.viewmodel;

import de.mkalb.etpetssim.engine.executor.StepTimingStatistics;

/**
 * Represents a UI-facing event emitted after simulation step processing.
 *
 * @param batchModeRunning     whether the simulation is currently running in batch mode
 * @param stepCount            the total step count after processing
 * @param stepTimingStatistics the calculation times of the steps after processing
 * @param finalStep            whether this event represents the final step before stopping
 */
public record SimulationStepEvent(
        boolean batchModeRunning,
        int stepCount,
        StepTimingStatistics stepTimingStatistics,
        boolean finalStep) {

    /**
     * Creates a step event.
     *
     * @throws IllegalArgumentException if {@code stepCount} is negative
     */
    public SimulationStepEvent {
        if (stepCount < 0) {
            throw new IllegalArgumentException("stepCount must be >= 0, but was: " + stepCount);
        }
    }

}
