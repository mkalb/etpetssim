package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.executor.SimulationTerminationCondition;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;

/**
 * Termination condition of Snake that ends the simulation when no snake is left or the cumulative death count reaches
 * {@code Integer.MAX_VALUE}.
 *
 * <p>With {@link SnakeDeathMode#RESPAWN}, a snake is left as long as it is on the grid, alive or dead, because a dead
 * snake respawns in its next turn. With {@link SnakeDeathMode#PERMADEATH}, only living snakes count, so the final
 * state still shows the dead snakes.
 */
public final class SnakeTerminationCondition implements SimulationTerminationCondition<SnakeEntity,
        ReadableGridModel<SnakeEntity>, SnakeStatistics> {

    private final SnakeDeathMode deathMode;

    public SnakeTerminationCondition(SnakeDeathMode deathMode) {
        this.deathMode = deathMode;
    }

    @Override
    public boolean isFinished(ReadableGridModel<SnakeEntity> model, int stepCount, SnakeStatistics statistics) {
        int snakesLeft = switch (deathMode) {
            case RESPAWN -> statistics.snakeHeadCells();
            case PERMADEATH -> statistics.livingSnakeHeadCells();
        };
        return (snakesLeft <= 0)
                || (statistics.cumulativeSnakeDeathCount() == Integer.MAX_VALUE);
    }

}
