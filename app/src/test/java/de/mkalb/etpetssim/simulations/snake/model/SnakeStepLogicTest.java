package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SnakeStepLogicTest {

    private static final int STEP_INDEX = 5;
    private static final int GROWTH_PER_FOOD = 1;
    private static final int BASE_POINTS_PER_FOOD = 10;
    private static final double SEGMENT_LENGTH_MULTIPLIER = 0.5d;

    private static SnakeConfig createConfig(GridEdgeBehavior gridEdgeBehavior, SnakeDeathMode deathMode) {
        return new SnakeConfig(
                CellShape.SQUARE,
                gridEdgeBehavior,
                GridSize.MIN_SIZE,
                GridSize.MIN_SIZE,
                SnakeConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SnakeConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0,
                0,
                0,
                0,
                NeighborhoodMode.EDGES_ONLY,
                deathMode,
                GROWTH_PER_FOOD,
                BASE_POINTS_PER_FOOD,
                SEGMENT_LENGTH_MULTIPLIER
        );
    }

    private static SnakeConfig createConfig(SnakeDeathMode deathMode) {
        return createConfig(GridEdgeBehavior.BLOCK_XY, deathMode);
    }

    private static WritableGridModel<SnakeEntity> createWalledModel(GridStructure structure,
                                                                    GridCoordinate... groundCoordinates) {
        var model = new SparseGridModel<SnakeEntity>(structure, TerrainConstant.GROUND);
        model.fill(TerrainConstant.WALL);
        for (GridCoordinate coordinate : groundCoordinates) {
            model.setEntityToDefault(coordinate);
        }
        return model;
    }

    private static SnakeHead placeSnakeHead(WritableGridModel<SnakeEntity> model, GridCoordinate coordinate,
                                            int initialPendingGrowth) {
        var snakeHead = new SnakeHead(0, SnakeMoveStrategies.strategies().getFirst(), initialPendingGrowth, -1);
        model.setEntity(coordinate, snakeHead);
        return snakeHead;
    }

    private static SnakeStatistics createStatistics(WritableGridModel<SnakeEntity> model) {
        var statistics = new SnakeStatistics(model.structure());
        statistics.initializeStartupCellCounts(
                Math.toIntExact(model.countEntities(SnakeEntity::isAgent)),
                Math.toIntExact(model.countEntities(SnakeEntity::isWall)),
                Math.toIntExact(model.countEntities(SnakeEntity::isFood)));
        return statistics;
    }

    private static void performAgentStep(SnakeStepLogic stepLogic, WritableGridModel<SnakeEntity> model,
                                         GridCoordinate headCoordinate, SnakeStatistics statistics) {
        stepLogic.performAgentStep(model.getGridCell(headCoordinate), model, STEP_INDEX, statistics);
    }

    private static SnakeStepLogic createStepLogic(SnakeConfig config) {
        return new SnakeStepLogic(config.createGridStructure(), config, new Random(1L));
    }

    @Test
    void testPerformAgentStepMovesSnakeAndGrows() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var start = new GridCoordinate(3, 3);
        var target = new GridCoordinate(4, 3);
        var model = createWalledModel(config.createGridStructure(), start, target);
        SnakeHead snakeHead = placeSnakeHead(model, start, 1);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, start, statistics);

        assertAll(
                () -> assertSame(snakeHead, model.getEntity(target)),
                () -> assertEquals(TerrainConstant.SNAKE_SEGMENT, model.getEntity(start)),
                () -> assertEquals(List.of(start), snakeHead.currentSegments()),
                () -> assertEquals(Optional.of(CompassDirection.E), snakeHead.direction()),
                () -> assertEquals(0, snakeHead.points()),
                () -> assertEquals(1, statistics.livingSnakeHeadCells()),
                () -> assertEquals(0, statistics.cumulativeFoodEatenCount())
        );
    }

    @Test
    void testPerformAgentStepClearsTailWithoutPendingGrowth() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var start = new GridCoordinate(3, 3);
        var target = new GridCoordinate(4, 3);
        var model = createWalledModel(config.createGridStructure(), start, target);
        SnakeHead snakeHead = placeSnakeHead(model, start, 0);

        performAgentStep(createStepLogic(config), model, start, createStatistics(model));

        assertAll(
                () -> assertSame(snakeHead, model.getEntity(target)),
                () -> assertEquals(TerrainConstant.GROUND, model.getEntity(start)),
                () -> assertEquals(0, snakeHead.segmentCount())
        );
    }

    @Test
    void testPerformAgentStepEatsFoodAndPlacesNewFood() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var first = new GridCoordinate(3, 3);
        var second = new GridCoordinate(4, 3);
        var third = new GridCoordinate(5, 3);
        var food = new GridCoordinate(6, 3);
        var freeCoordinate = new GridCoordinate(1, 6);
        var model = createWalledModel(config.createGridStructure(), first, second, third, food, freeCoordinate);
        model.setEntity(food, TerrainConstant.GROWTH_FOOD);
        SnakeHead snakeHead = placeSnakeHead(model, first, 2);
        var statistics = createStatistics(model);
        SnakeStepLogic stepLogic = createStepLogic(config);

        performAgentStep(stepLogic, model, first, statistics);
        performAgentStep(stepLogic, model, second, statistics);
        performAgentStep(stepLogic, model, third, statistics);

        // With two segments before eating, the snake gets the base points plus 2 * 0.5 bonus points.
        assertAll(
                () -> assertSame(snakeHead, model.getEntity(food)),
                () -> assertEquals(List.of(third, second, first), snakeHead.currentSegments()),
                () -> assertEquals(BASE_POINTS_PER_FOOD + 1, snakeHead.points()),
                () -> assertEquals(TerrainConstant.GROWTH_FOOD, model.getEntity(freeCoordinate)),
                () -> assertEquals(1, statistics.foodCells()),
                () -> assertEquals(1, statistics.cumulativeFoodEatenCount())
        );
    }

    @Test
    void testPerformAgentStepRemovesFoodCellWithoutFreeCell() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var start = new GridCoordinate(3, 3);
        var food = new GridCoordinate(4, 3);
        var model = createWalledModel(config.createGridStructure(), start, food);
        model.setEntity(food, TerrainConstant.GROWTH_FOOD);
        SnakeHead snakeHead = placeSnakeHead(model, start, 0);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, start, statistics);

        assertAll(
                () -> assertSame(snakeHead, model.getEntity(food)),
                () -> assertEquals(TerrainConstant.SNAKE_SEGMENT, model.getEntity(start)),
                () -> assertEquals(0, model.countEntities(SnakeEntity::isFood)),
                () -> assertEquals(0, statistics.foodCells()),
                () -> assertEquals(1, statistics.cumulativeFoodEatenCount())
        );
    }

    @Test
    void testPerformAgentStepKillsTrappedSnake() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var start = new GridCoordinate(3, 3);
        var model = createWalledModel(config.createGridStructure(), start);
        SnakeHead snakeHead = placeSnakeHead(model, start, 0);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, start, statistics);

        assertAll(
                () -> assertTrue(snakeHead.isDead()),
                () -> assertEquals(1, snakeHead.deaths()),
                () -> assertSame(snakeHead, model.getEntity(start)),
                () -> assertEquals(1, statistics.snakeHeadCells()),
                () -> assertEquals(0, statistics.livingSnakeHeadCells()),
                () -> assertEquals(1, statistics.cumulativeSnakeDeathCount())
        );
    }

    @Test
    void testPerformAgentStepRespawnsDeadSnakeInFreedCells() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var start = new GridCoordinate(3, 3);
        var target = new GridCoordinate(4, 3);
        var model = createWalledModel(config.createGridStructure(), start, target);
        SnakeHead snakeHead = placeSnakeHead(model, start, 1);
        var statistics = createStatistics(model);
        SnakeStepLogic stepLogic = createStepLogic(config);

        performAgentStep(stepLogic, model, start, statistics);
        performAgentStep(stepLogic, model, target, statistics);
        performAgentStep(stepLogic, model, target, statistics);

        // The grid has no other free cell, so the snake respawns in one of the two cells it occupied.
        List<GridCoordinate> headCoordinates = model.filteredCoordinates(SnakeEntity::isAgent);
        assertAll(
                () -> assertFalse(snakeHead.isDead()),
                () -> assertEquals(1, snakeHead.deaths()),
                () -> assertEquals(0, snakeHead.segmentCount()),
                () -> assertTrue(snakeHead.direction().isEmpty()),
                () -> assertEquals(0, snakeHead.ageAtStepIndex(STEP_INDEX)),
                () -> assertEquals(1, headCoordinates.size()),
                () -> assertTrue(List.of(start, target).contains(headCoordinates.getFirst())),
                () -> assertEquals(1, model.countEntities(SnakeEntity::isGround)),
                () -> assertEquals(1, statistics.snakeHeadCells()),
                () -> assertEquals(1, statistics.livingSnakeHeadCells()),
                () -> assertEquals(1, statistics.cumulativeSnakeDeathCount())
        );
    }

    @Test
    void testPerformAgentStepRemovesDeadSnakeWithPermadeath() {
        SnakeConfig config = createConfig(SnakeDeathMode.PERMADEATH);
        var start = new GridCoordinate(3, 3);
        var target = new GridCoordinate(4, 3);
        var model = createWalledModel(config.createGridStructure(), start, target);
        placeSnakeHead(model, start, 1);
        var statistics = createStatistics(model);
        SnakeStepLogic stepLogic = createStepLogic(config);

        performAgentStep(stepLogic, model, start, statistics);
        performAgentStep(stepLogic, model, target, statistics);
        performAgentStep(stepLogic, model, target, statistics);

        assertAll(
                () -> assertEquals(0, model.countEntities(SnakeEntity::isAgent)),
                () -> assertEquals(TerrainConstant.GROUND, model.getEntity(start)),
                () -> assertEquals(TerrainConstant.GROUND, model.getEntity(target)),
                () -> assertEquals(0, statistics.snakeHeadCells()),
                () -> assertEquals(0, statistics.livingSnakeHeadCells()),
                () -> assertEquals(1, statistics.cumulativeSnakeDeathCount())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WRAP_XY,  false",
            "BLOCK_XY, true"
    })
    void testPerformAgentStepAppliesEdgeBehavior(GridEdgeBehavior gridEdgeBehavior, boolean expectedDead) {
        SnakeConfig config = createConfig(gridEdgeBehavior, SnakeDeathMode.RESPAWN);
        var start = new GridCoordinate(0, 3);
        var wrappedTarget = new GridCoordinate(GridSize.MIN_SIZE - 1, 3);
        var model = createWalledModel(config.createGridStructure(), start, wrappedTarget);
        SnakeHead snakeHead = placeSnakeHead(model, start, 0);

        performAgentStep(createStepLogic(config), model, start, createStatistics(model));

        assertAll(
                () -> assertEquals(expectedDead, snakeHead.isDead()),
                () -> assertEquals(expectedDead ? start : wrappedTarget,
                        model.filteredCoordinates(SnakeEntity::isAgent).getFirst())
        );
    }

    @Test
    void testPerformAgentStepRejectsCellWithoutSnakeHead() {
        SnakeConfig config = createConfig(SnakeDeathMode.RESPAWN);
        var coordinate = new GridCoordinate(3, 3);
        var model = createWalledModel(config.createGridStructure(), coordinate);
        var statistics = createStatistics(model);
        SnakeStepLogic stepLogic = createStepLogic(config);

        assertThrows(IllegalArgumentException.class,
                () -> performAgentStep(stepLogic, model, coordinate, statistics));
    }

}
