package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeUserActionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SnakeUserActionTest {

    private static SnakeConfig createConfig() {
        return new SnakeConfig(
                SnakeConstraints.CELL_SHAPE_DEFAULT,
                SnakeConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                SnakeConstraints.GRID_WIDTH_DEFAULT,
                SnakeConstraints.GRID_HEIGHT_DEFAULT,
                SnakeConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SnakeConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0,
                0,
                0,
                SnakeConstraints.INITIAL_PENDING_GROWTH_DEFAULT,
                SnakeConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                SnakeDeathMode.PERMADEATH,
                SnakeConstraints.GROWTH_PER_FOOD_DEFAULT,
                SnakeConstraints.BASE_POINTS_PER_FOOD_DEFAULT,
                SnakeConstraints.SEGMENT_LENGTH_MULTIPLIER_DEFAULT
        );
    }

    private static GridCell<SnakeEntity> createSelectedCell(SnakeSimulationManager manager, GridCoordinate coordinate) {
        return new GridCell<>(coordinate, manager.currentGridModel().getEntity(coordinate));
    }

    @Test
    void testApplyIgnoresMissingSelection() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();

        userAction.apply(manager, SnakeUserActionContext.FixedAction.ADD_WALL, null);

        assertAll(
                () -> assertEquals(0, manager.statistics().wallCells()),
                () -> assertTrue(manager.currentGridModel().nonDefaultCoordinates().isEmpty())
        );
    }

    @Test
    void testApplyAddWallAddsWallToSelectedGroundCell() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);

        userAction.apply(manager, SnakeUserActionContext.FixedAction.ADD_WALL, createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertTrue(manager.currentGridModel().getEntity(coordinate).isWall()),
                () -> assertEquals(1, manager.statistics().wallCells())
        );
    }

    @Test
    void testApplyRemoveWallRemovesSelectedWallCell() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().setEntity(coordinate, TerrainConstant.WALL);
        manager.statistics().adjustWallCells(1);

        userAction.apply(
                manager,
                SnakeUserActionContext.FixedAction.REMOVE_WALL,
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertTrue(manager.currentGridModel().getEntity(coordinate).isGround()),
                () -> assertEquals(0, manager.statistics().wallCells())
        );
    }

    @Test
    void testApplyAddFoodAddsFoodToSelectedGroundCell() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);

        userAction.apply(manager, SnakeUserActionContext.FixedAction.ADD_FOOD, createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertTrue(manager.currentGridModel().getEntity(coordinate).isFood()),
                () -> assertEquals(1, manager.statistics().foodCells())
        );
    }

    @Test
    void testApplyRemoveFoodRemovesSelectedFoodCell() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().setEntity(coordinate, TerrainConstant.GROWTH_FOOD);
        manager.statistics().adjustFoodCells(1);

        userAction.apply(
                manager,
                SnakeUserActionContext.FixedAction.REMOVE_FOOD,
                createSelectedCell(manager, coordinate));

        assertAll(
                () -> assertTrue(manager.currentGridModel().getEntity(coordinate).isGround()),
                () -> assertEquals(0, manager.statistics().foodCells())
        );
    }

    @Test
    void testApplyAddSnakeAddsSnakeHeadToSelectedGroundCell() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);

        userAction.apply(
                manager,
                new SnakeUserActionContext.AddSnake(SnakeMoveStrategies.strategies().getFirst()),
                createSelectedCell(manager, coordinate));

        SnakeEntity entity = manager.currentGridModel().getEntity(coordinate);
        assertAll(
                () -> assertEquals(1, assertInstanceOf(SnakeHead.class, entity).id()),
                () -> assertEquals(2, manager.nextSnakeId()),
                () -> assertEquals(1, manager.statistics().snakeHeadCells()),
                () -> assertEquals(1, manager.statistics().livingSnakeHeadCells())
        );
    }

    @Test
    void testApplyRemoveSnakeRemovesHeadAndSegmentsWhenSegmentIsSelected() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createConfig());
        SnakeUserAction userAction = new SnakeUserAction();
        GridCoordinate segmentCoordinate = new GridCoordinate(2, 2);
        GridCoordinate headCoordinate = new GridCoordinate(3, 2);

        SnakeHead head = new SnakeHead(
                42,
                SnakeMoveStrategies.strategies().getFirst(),
                1,
                0);
        head.move(segmentCoordinate, CompassDirection.E, 0, 0);

        manager.currentGridModel().setEntity(headCoordinate, head);
        manager.currentGridModel().setEntity(segmentCoordinate, TerrainConstant.SNAKE_SEGMENT);
        manager.statistics().adjustSnakeHeadCells(1);
        manager.statistics().adjustLivingSnakeHeadCells(1);

        userAction.apply(
                manager,
                SnakeUserActionContext.FixedAction.REMOVE_SNAKE,
                createSelectedCell(manager, segmentCoordinate));

        assertAll(
                () -> assertTrue(manager.currentGridModel().getEntity(headCoordinate).isGround()),
                () -> assertTrue(manager.currentGridModel().getEntity(segmentCoordinate).isGround()),
                () -> assertEquals(0, manager.statistics().snakeHeadCells()),
                () -> assertEquals(0, manager.statistics().livingSnakeHeadCells())
        );
    }

}
