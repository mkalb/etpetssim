package de.mkalb.etpetssim.simulations.snake.model.strategy;

/**
 * Helper contract for creating snake move strategies from lambdas.
 *
 * <p>Its {@link #code()} and {@link #labelKey()} defaults only keep the interface functional;
 * {@link NamedMoveStrategy} wraps every instance and supplies the real values.
 */
@FunctionalInterface
non-sealed interface AnonymousMoveStrategy extends SnakeMoveStrategy {

    @Override
    default String code() {
        return toString();
    }

    @Override
    default String labelKey() {
        return toString();
    }

}
