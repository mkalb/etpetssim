package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.AgentStepLogic;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborWithEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.Rebounder;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;

import java.util.List;

/**
 * Agent step logic of the Rebound Arena for the rebounders.
 */
public final class ReboundingStepLogic implements AgentStepLogic<ReboundingEntity, ReboundingStatistics> {

    private final GridStructure structure;
    private final ReboundingConfig config;

    public ReboundingStepLogic(GridStructure structure, ReboundingConfig config) {
        this.structure = structure;
        this.config = config;
    }

    private static CompassDirection mirrorAtVerticalWall(CompassDirection direction) {
        return switch (direction) {
            case NE -> CompassDirection.NW;
            case SE -> CompassDirection.SW;
            case SW -> CompassDirection.SE;
            case NW -> CompassDirection.NE;
            default -> throw new IllegalStateException("direction must be NE, SE, SW, or NW, but was: " + direction);
        };
    }

    private static CompassDirection mirrorAtHorizontalWall(CompassDirection direction) {
        return switch (direction) {
            case NE -> CompassDirection.SE;
            case SE -> CompassDirection.NE;
            case SW -> CompassDirection.NW;
            case NW -> CompassDirection.SW;
            default -> throw new IllegalStateException("direction must be NE, SE, SW, or NW, but was: " + direction);
        };
    }

    @Override
    public void performAgentStep(GridCell<ReboundingEntity> agentCell,
                                 WritableGridModel<ReboundingEntity> model,
                                 int stepIndex,
                                 ReboundingStatistics statistics) {
        if (!(agentCell.entity() instanceof Rebounder rebounder)) {
            throw new IllegalArgumentException("agentCell must contain a Rebounder, but was: " + agentCell);
        }
        GridCoordinate currentCoordinate = agentCell.coordinate();

        // Check if the entity is still at its original coordinate. It may already have been removed.
        if (model.getEntity(currentCoordinate) != rebounder) {
            return;
        }

        CompassDirection direction = rebounder.direction();
        var neighbor = findNeighbor(currentCoordinate, direction);
        if (!neighbor.edgeBehaviorAction().isWithinGrid()) {
            rebounder.changeDirection(computeBounceDirection(currentCoordinate, direction, model));
            return;
        }

        GridCoordinate neighborCoordinate = neighbor.mappedNeighborCoordinate();
        var neighborEntity = model.getEntity(neighborCoordinate);
        if (neighborEntity.isGround()) {
            model.setEntity(neighborCoordinate, rebounder);
            model.setEntityToDefault(currentCoordinate);
        } else if (neighborEntity.isWall()) {
            // Bounce off the wall and break it; only the wall in the target cell breaks
            rebounder.changeDirection(computeBounceDirection(currentCoordinate, direction, model));
            model.setEntityToDefault(neighborCoordinate);

            statistics.adjustWallCells(-1);
            statistics.adjustCumulativeBrokenWallCount(1);
        } else if (neighborEntity.isRebounder()) {
            // Move into the neighbor cell and knock out the other rebounder
            model.setEntity(neighborCoordinate, rebounder);
            model.setEntityToDefault(currentCoordinate);

            statistics.adjustRebounderCells(-1);
            statistics.adjustCumulativeKnockedOutRebounderCount(1);
        }
    }

    private CellNeighborWithEdgeBehavior findNeighbor(GridCoordinate coordinate, CompassDirection direction) {
        return CellNeighborhoods.cellNeighborWithEdgeBehavior(coordinate, config.neighborhoodMode(), structure,
                        direction)
                .orElseThrow(() -> new IllegalStateException("Unable to find neighbor: coordinate=" + coordinate
                        + ", direction=" + direction));
    }

    /**
     * Returns whether the neighbor cell in the given direction blocks a rebounder: it lies outside the grid or holds
     * a wall. A rebounder in the neighbor cell does not block.
     *
     * @param coordinate the coordinate of the rebounder
     * @param direction  the direction of the neighbor cell
     * @param model      the grid model
     * @return {@code true} if the neighbor cell is outside the grid or holds a wall, otherwise {@code false}
     */
    private boolean isBlocked(GridCoordinate coordinate,
                              CompassDirection direction,
                              ReadableGridModel<ReboundingEntity> model) {
        var neighbor = findNeighbor(coordinate, direction);
        return !neighbor.edgeBehaviorAction().isWithinGrid()
                || model.getEntity(neighbor.mappedNeighborCoordinate()).isWall();
    }

    /**
     * Computes the new direction of a rebounder whose target cell is blocked, with one rule for walls and the grid
     * edge.
     *
     * <p>A straight rebounder reverses its direction. A diagonal rebounder checks its two side neighbors, the
     * directions next to its direction in the direction ring: if only the horizontal side is blocked, it is mirrored
     * at a vertical wall ({@code NE} to {@code NW}); if only the vertical side ({@code N} or {@code S}) is blocked, it
     * is mirrored at a horizontal wall ({@code NE} to {@code SE}); otherwise, it reverses its direction.
     *
     * @param coordinate the coordinate of the rebounder
     * @param direction  the current direction of the rebounder
     * @param model      the grid model
     * @return the new direction of the rebounder
     */
    private CompassDirection computeBounceDirection(GridCoordinate coordinate,
                                                    CompassDirection direction,
                                                    ReadableGridModel<ReboundingEntity> model) {
        if (direction.level() == 0) {
            return direction.opposite();
        }
        List<CompassDirection> ring = CellNeighborhoods.directionRing(config.neighborhoodMode(),
                structure.cellShape());
        // The direction is part of the ring, because its neighbor was found
        int index = ring.indexOf(direction);
        CompassDirection counterClockwiseSide = ring.get(((index + ring.size()) - 1) % ring.size());
        CompassDirection clockwiseSide = ring.get((index + 1) % ring.size());
        boolean counterClockwiseSideVertical = (counterClockwiseSide == CompassDirection.N)
                || (counterClockwiseSide == CompassDirection.S);
        CompassDirection verticalSide = counterClockwiseSideVertical ? counterClockwiseSide : clockwiseSide;
        CompassDirection horizontalSide = counterClockwiseSideVertical ? clockwiseSide : counterClockwiseSide;

        boolean verticalSideBlocked = isBlocked(coordinate, verticalSide, model);
        boolean horizontalSideBlocked = isBlocked(coordinate, horizontalSide, model);
        if (horizontalSideBlocked && !verticalSideBlocked) {
            return mirrorAtVerticalWall(direction);
        }
        if (verticalSideBlocked && !horizontalSideBlocked) {
            return mirrorAtHorizontalWall(direction);
        }
        return direction.opposite();
    }

}
