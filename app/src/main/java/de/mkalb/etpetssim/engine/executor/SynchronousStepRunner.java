package de.mkalb.etpetssim.engine.executor;

import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntity;

/**
 * Executes synchronous simulation steps on a {@link WritableGridModel}.
 *
 * <p>Applies synchronous step logic to the simulation model:
 * it reads from the current model (as a {@link ReadableGridModel}) and writes results
 * to the next model. After each step, the models are swapped, and the next model is cleared
 * for the following step.
 *
 * @param <ENT> the type of {@link GridEntity} contained in the grid model
 * @param <C>   the type of the context object provided to each simulation step
 */
public final class SynchronousStepRunner<ENT extends GridEntity, C> implements SimulationStepRunner<C> {

    private final SynchronousStepLogic<ENT, C> stepLogic;
    private WritableGridModel<ENT> currentGridModel;
    private WritableGridModel<ENT> nextGridModel;

    /**
     * Creates a runner that starts with the given model as current model and an empty copy of it as next model.
     *
     * <p>The step logic must not modify the {@code ReadableGridModel} parameter.
     *
     * @param initialModel the initial grid model
     * @param stepLogic    the logic to apply for each synchronous simulation step
     */
    public SynchronousStepRunner(WritableGridModel<ENT> initialModel,
                                 SynchronousStepLogic<ENT, C> stepLogic) {
        this.stepLogic = stepLogic;
        currentGridModel = initialModel;
        nextGridModel = currentGridModel.copyWithDefaultEntity();
    }

    /**
     * Performs a single synchronous step and makes its result the current model.
     *
     * <p>If the step logic throws an exception, the current model is kept and the partial result is discarded; changes
     * to the context are not undone.
     *
     * @param stepIndex the index of the current simulation step
     * @param context   the context object used to share or accumulate state during the simulation
     */
    @Override
    public void performStep(int stepIndex, C context) {
        try {
            stepLogic.performSynchronousStep(currentGridModel, nextGridModel, stepIndex, context);
            WritableGridModel<ENT> tempModel = currentGridModel;
            currentGridModel = nextGridModel;
            nextGridModel = tempModel;
        } finally {
            nextGridModel.clear();
        }
    }

    /**
     * Returns the current grid model representing the latest simulation state.
     *
     * @return the current {@link WritableGridModel}
     */
    public WritableGridModel<ENT> currentGridModel() {
        return currentGridModel;
    }

}
