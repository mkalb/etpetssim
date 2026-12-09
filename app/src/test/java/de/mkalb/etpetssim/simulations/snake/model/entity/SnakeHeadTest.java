package de.mkalb.etpetssim.simulations.snake.model.entity;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class SnakeHeadTest {

    private static final SnakeMoveStrategy STRATEGY = SnakeMoveStrategies.strategies().getFirst();

    private static SnakeHead createSnakeHead() {
        return new SnakeHead(1, STRATEGY, 2, 5);
    }

    @Test
    void testMoveStopsPointsAtMaxValue() {
        SnakeHead snakeHead = createSnakeHead();

        snakeHead.move(new GridCoordinate(1, 2), CompassDirection.N, 0, Integer.MAX_VALUE - 1);
        snakeHead.move(new GridCoordinate(1, 1), CompassDirection.N, 0, 2);

        assertEquals(Integer.MAX_VALUE, snakeHead.points());
    }

    @Test
    void testMoveRejectsNegativeAddedPoints() {
        SnakeHead snakeHead = createSnakeHead();

        assertThrows(IllegalArgumentException.class,
                () -> snakeHead.move(new GridCoordinate(1, 2), CompassDirection.N, 0, -1));
    }

    @Test
    void testToDisplayString() {
        String strategyName = STRATEGY.displayName();
        String arrow = CompassDirection.N.arrow();
        SnakeHead newSnake = createSnakeHead();
        SnakeHead growingSnake = createSnakeHead();
        growingSnake.move(new GridCoordinate(1, 2), CompassDirection.N, 0, 10);
        SnakeHead grownSnake = createSnakeHead();
        grownSnake.move(new GridCoordinate(1, 3), CompassDirection.N, 0, 10);
        grownSnake.move(new GridCoordinate(1, 2), CompassDirection.N, 0, 10);
        grownSnake.move(new GridCoordinate(1, 1), CompassDirection.N, 0, 10);
        SnakeHead deadSnake = createSnakeHead();
        deadSnake.move(new GridCoordinate(1, 2), CompassDirection.N, 0, 10);
        deadSnake.die();

        assertAll(
                () -> assertEquals("[SNAKE #1 + *5 L=0+2 P=0 " + strategyName + "]",
                        newSnake.toDisplayString()),
                () -> assertEquals("[SNAKE #1 " + arrow + " *5 L=1+1 P=10 " + strategyName + "]",
                        growingSnake.toDisplayString()),
                () -> assertEquals("[SNAKE #1 " + arrow + " *5 L=2 P=30 " + strategyName + "]",
                        grownSnake.toDisplayString()),
                () -> assertEquals("[SNAKE #1 " + arrow + " †1 L=1+1 P=10 " + strategyName + "]",
                        deadSnake.toDisplayString())
        );
    }

}
