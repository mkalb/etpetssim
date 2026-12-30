package de.mkalb.etpetssim.simulations.snake.model.strategy;

import java.util.Optional;

/**
 * Strategy contract of Snake for selecting the next move of a snake.
 */
public sealed interface SnakeMoveStrategy permits AnonymousMoveStrategy, NamedMoveStrategy {

    /**
     * Computes the next move decision for the given simulation context.
     *
     * @param context current snake move context
     * @return next move decision, or empty when no valid move is found
     */
    Optional<MoveDecision> decideMove(MoveContext context);

    /**
     * Returns the code of this strategy.
     *
     * <p>The code is a technical identifier of abbreviations (see {@link SnakeMoveStrategies}) and is not shown in the
     * user interface.
     *
     * @return strategy code
     */
    String code();

    /**
     * Returns the localization key of the name that the user interface shows for this strategy.
     *
     * @return localization key of the strategy name
     */
    String labelKey();

}
