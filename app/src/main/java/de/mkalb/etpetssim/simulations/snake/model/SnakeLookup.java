package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;

import java.util.Optional;

/**
 * Lookup of the snakes on the grid of Snake.
 */
public final class SnakeLookup {

    private SnakeLookup() {
    }

    /**
     * Finds the head of the snake, living or dead, that owns a segment.
     *
     * <p>The search checks the segments of all snakes, so call it only for a cell that holds a segment.
     *
     * @param model             the grid model to search
     * @param segmentCoordinate the coordinate of the segment
     * @return the cell of the head, or an empty result if no snake has a segment at the coordinate
     */
    public static Optional<GridCell<SnakeHead>> findHeadCellBySegment(ReadableGridModel<SnakeEntity> model,
                                                                      GridCoordinate segmentCoordinate) {
        for (GridCell<SnakeEntity> cell : model.filteredCells(SnakeEntity::isAgent)) {
            if ((cell.entity() instanceof SnakeHead head) && head.currentSegments().contains(segmentCoordinate)) {
                return Optional.of(new GridCell<>(cell.coordinate(), head));
            }
        }
        return Optional.empty();
    }

}
