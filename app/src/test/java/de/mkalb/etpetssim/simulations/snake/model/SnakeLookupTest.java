package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class SnakeLookupTest {

    private static final GridCoordinate LIVING_TAIL = new GridCoordinate(1, 1);
    private static final GridCoordinate LIVING_SEGMENT = new GridCoordinate(2, 1);
    private static final GridCoordinate LIVING_HEAD = new GridCoordinate(3, 1);
    private static final GridCoordinate DEAD_TAIL = new GridCoordinate(1, 2);
    private static final GridCoordinate DEAD_SEGMENT = new GridCoordinate(2, 2);
    private static final GridCoordinate DEAD_HEAD = new GridCoordinate(3, 2);
    private static final GridCoordinate WALL = new GridCoordinate(5, 5);
    private static final GridCoordinate GROUND = new GridCoordinate(6, 6);

    private static SparseGridModel<SnakeEntity> createModel(SnakeHead livingHead, SnakeHead deadHead) {
        GridStructure structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(8, 8));
        SparseGridModel<SnakeEntity> model = new SparseGridModel<>(structure, TerrainConstant.GROUND);
        placeSnake(model, livingHead, LIVING_TAIL, LIVING_SEGMENT, LIVING_HEAD);
        placeSnake(model, deadHead, DEAD_TAIL, DEAD_SEGMENT, DEAD_HEAD);
        deadHead.die();
        model.setEntity(WALL, TerrainConstant.WALL);
        return model;
    }

    private static SnakeHead createSnakeHead(int id) {
        return new SnakeHead(id, SnakeMoveStrategies.strategies().getFirst(), 2, 0);
    }

    private static void placeSnake(SparseGridModel<SnakeEntity> model, SnakeHead head,
                                   GridCoordinate tail, GridCoordinate segment, GridCoordinate headCoordinate) {
        head.move(tail, CompassDirection.E, 0, 0);
        head.move(segment, CompassDirection.E, 0, 0);
        model.setEntity(tail, TerrainConstant.SNAKE_SEGMENT);
        model.setEntity(segment, TerrainConstant.SNAKE_SEGMENT);
        model.setEntity(headCoordinate, head);
    }

    @Test
    void testFindHeadCellBySegment() {
        SnakeHead livingHead = createSnakeHead(1);
        SnakeHead deadHead = createSnakeHead(2);
        SparseGridModel<SnakeEntity> model = createModel(livingHead, deadHead);
        Optional<GridCell<SnakeHead>> livingHeadCell = Optional.of(new GridCell<>(LIVING_HEAD, livingHead));
        Optional<GridCell<SnakeHead>> deadHeadCell = Optional.of(new GridCell<>(DEAD_HEAD, deadHead));

        assertAll(
                () -> assertEquals(livingHeadCell, SnakeLookup.findHeadCellBySegment(model, LIVING_TAIL)),
                () -> assertEquals(livingHeadCell, SnakeLookup.findHeadCellBySegment(model, LIVING_SEGMENT)),
                () -> assertEquals(deadHeadCell, SnakeLookup.findHeadCellBySegment(model, DEAD_TAIL)),
                () -> assertEquals(deadHeadCell, SnakeLookup.findHeadCellBySegment(model, DEAD_SEGMENT))
        );
    }

    @Test
    void testFindHeadCellBySegmentReturnsEmptyForCellWithoutSegment() {
        SparseGridModel<SnakeEntity> model = createModel(createSnakeHead(1), createSnakeHead(2));

        assertAll(
                () -> assertEquals(Optional.empty(), SnakeLookup.findHeadCellBySegment(model, GROUND)),
                () -> assertEquals(Optional.empty(), SnakeLookup.findHeadCellBySegment(model, WALL)),
                () -> assertEquals(Optional.empty(), SnakeLookup.findHeadCellBySegment(model, LIVING_HEAD))
        );
    }

}
