package de.mkalb.etpetssim.engine.executor;

import de.mkalb.etpetssim.engine.model.GridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntity;

/**
 * Executes simulation steps for a given model until a specified termination condition is met.
 *
 * <p>Defines the contract for managing the simulation lifecycle,
 * including stepwise and batch execution. It also provides access to the current model state
 * and the simulation step count.
 *
 * @param <ENT> the type of {@link GridEntity} in the simulation
 * @param <GM>  the type of {@link GridModel} in the simulation
 */
public interface SimulationExecutor<
        ENT extends GridEntity,
        GM extends GridModel<ENT>> {

    /**
     * Returns the current simulation model.
     *
     * @return the current model instance
     */
    GM currentGridModel();

    /**
     * Returns the number of simulation steps completed so far.
     * This value represents the next step to be executed (starting from 0).
     *
     * @return the number of completed simulation steps
     */
    int stepCount();

    /**
     * Checks whether the simulation has finished.
     *
     * <p>Returns {@code true} if the simulation has reached its termination condition;
     * further calls to {@code executeStep} or {@code executeSteps} may still be possible.
     *
     * @return {@code true} if the simulation is finished, {@code false} otherwise
     */
    boolean isFinished();

    /**
     * Executes a single simulation step and increments the step counter.
     *
     * @throws IllegalStateException if the executor has reached its technical limit ({@link #isExecutorFinished()})
     */
    void executeStep();

    /**
     * Checks whether the executor has reached its technical termination condition.
     *
     * <p>Returns {@code true} if the number of executed steps equals {@link Integer#MAX_VALUE}.
     * This is independent of the simulation's logical termination condition ({@link #isFinished()}).
     *
     * <p>This method can be used to detect overflow or to prevent further execution
     * when the step counter has reached its maximum value.
     *
     * @return {@code true} if the executor is finished due to step count overflow, {@code false} otherwise
     */
    default boolean isExecutorFinished() {
        return stepCount() == Integer.MAX_VALUE;
    }

    /**
     * Executes up to the specified number of simulation steps.
     *
     * <p>Execution stops early if the thread is interrupted, if the executor has reached its technical limit
     * ({@link #isExecutorFinished()}, checked before each step), or, if {@code checkTermination} is {@code true}, when
     * {@link #isFinished()} becomes {@code true} (checked after each step). A call on an already finished simulation
     * therefore still executes one step, which allows stepping beyond a final state. A {@code count} of zero or less
     * executes no step.
     *
     * <p>After each executed step, the provided {@code onStep} callback is invoked. This allows external code to track
     * progress, update the UI, or perform other actions after each step.
     *
     * @param count            the maximum number of steps to execute
     * @param checkTermination if {@code true}, the method will terminate early when the simulation is finished
     * @param onStep           a {@link Runnable} to be called after each executed step
     * @return a {@link StepExecutionResult} containing:
     * <ul>
     *   <li>the current step count</li>
     *   <li>the number of steps executed in this call</li>
     *   <li>whether execution finished due to reaching a finished state (logical or technical)</li>
     *   <li>whether the thread was interrupted</li>
     * </ul>
     */
    default StepExecutionResult executeSteps(int count, boolean checkTermination, Runnable onStep) {
        int stepBefore = stepCount();
        for (int i = 0; i < count; i++) {
            if (Thread.currentThread().isInterrupted()) {
                return createInterruptedResult(stepBefore);
            }
            if (isExecutorFinished()) {
                return createResult(stepBefore, true, false);
            }
            executeStep();
            onStep.run();
            if (Thread.currentThread().isInterrupted()) {
                return createInterruptedResult(stepBefore);
            }
            if ((checkTermination && isFinished()) || isExecutorFinished()) {
                return createResult(stepBefore, true, false);
            }
        }
        return createResult(stepBefore, isExecutorFinished(), false);
    }

    private StepExecutionResult createInterruptedResult(int stepBefore) {
        // isFinished is not evaluated when interrupted; the caller handles interruption independently.
        return createResult(stepBefore, isExecutorFinished(), true);
    }

    private StepExecutionResult createResult(int stepBefore, boolean finished, boolean interrupted) {
        int stepAfter = stepCount();
        return new StepExecutionResult(stepAfter, stepAfter - stepBefore, finished, interrupted);
    }

}
