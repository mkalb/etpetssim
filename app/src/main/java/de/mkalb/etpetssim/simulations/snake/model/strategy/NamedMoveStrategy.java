package de.mkalb.etpetssim.simulations.snake.model.strategy;

import java.util.Optional;

/**
 * Move strategy that gives an anonymous strategy a code and a localized name.
 *
 * @param code     the technical identifier of the strategy
 * @param labelKey the localization key of the strategy name
 * @param strategy the strategy that decides the moves
 */
record NamedMoveStrategy(
        String code,
        String labelKey,
        AnonymousMoveStrategy strategy) implements SnakeMoveStrategy {

    @Override
    public Optional<MoveDecision> decideMove(MoveContext context) {
        return strategy.decideMove(context);
    }

}
