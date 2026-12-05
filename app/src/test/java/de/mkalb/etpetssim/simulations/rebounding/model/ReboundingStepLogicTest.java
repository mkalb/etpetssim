package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.Rebounder;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.TerrainConstant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReboundingStepLogicTest {

    private static final int STEP_INDEX = 3;

    private static ReboundingConfig createConfig(CellShape cellShape, NeighborhoodMode neighborhoodMode) {
        return new ReboundingConfig(
                cellShape,
                GridEdgeBehavior.BLOCK_XY,
                GridSize.MIN_SIZE,
                GridSize.MIN_SIZE,
                ReboundingConstraints.CELL_EDGE_LENGTH_DEFAULT,
                ReboundingConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0,
                0.0d,
                neighborhoodMode
        );
    }

    private static ReboundingConfig createConfig(CellShape cellShape) {
        return createConfig(cellShape, NeighborhoodMode.EDGES_AND_VERTICES);
    }

    private static WritableGridModel<ReboundingEntity> createModel(ReboundingConfig config) {
        return new SparseGridModel<>(config.createGridStructure(), TerrainConstant.GROUND);
    }

    private static List<GridCoordinate> parseCoordinates(String coordinates) {
        List<GridCoordinate> result = new ArrayList<>();
        if (coordinates.isBlank()) {
            return result;
        }
        for (String coordinate : coordinates.split(" ")) {
            String[] parts = coordinate.split(":");
            result.add(new GridCoordinate(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
        }
        return result;
    }

    private static ReboundingStatistics createStatistics(WritableGridModel<ReboundingEntity> model) {
        var statistics = new ReboundingStatistics(model.structure());
        statistics.initializeStartupCellCounts(
                Math.toIntExact(model.countEntities(ReboundingEntity::isWall)),
                Math.toIntExact(model.countEntities(ReboundingEntity::isRebounder)));
        return statistics;
    }

    private static void performAgentStep(ReboundingConfig config,
                                         WritableGridModel<ReboundingEntity> model,
                                         GridCoordinate coordinate,
                                         ReboundingStatistics statistics) {
        new ReboundingStepLogic(model.structure(), config)
                .performAgentStep(model.getGridCell(coordinate), model, STEP_INDEX, statistics);
    }

    @Test
    void testPerformAgentStepMovesToGround() {
        ReboundingConfig config = createConfig(CellShape.SQUARE);
        var model = createModel(config);
        var start = new GridCoordinate(3, 3);
        var rebounder = new Rebounder(CompassDirection.NE);
        model.setEntity(start, rebounder);
        var statistics = createStatistics(model);

        performAgentStep(config, model, start, statistics);

        assertAll(
                () -> assertSame(rebounder, model.getEntity(new GridCoordinate(4, 2))),
                () -> assertTrue(model.getEntity(start).isGround()),
                () -> assertEquals(CompassDirection.NE, rebounder.direction()),
                () -> assertEquals(1, statistics.rebounderCells())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE, 3:3, E, 4:3, '', W",
            "SQUARE, 7:3, E, '', '', W",
            "SQUARE, 3:0, N, '', '', S",
            "SQUARE, 3:3, NE, 4:2, 4:3 4:4, NW",
            "SQUARE, 3:3, NE, 4:2, 2:2 3:2, SE",
            "SQUARE, 3:3, NE, 4:2, 3:2 4:3, SW",
            "SQUARE, 3:3, NE, 4:2, '', SW",
            "SQUARE, 3:3, SW, 2:4, 2:3 2:2, SE",
            "SQUARE, 3:0, NE, '', '', SE",
            "SQUARE, 7:3, NE, '', '', NW",
            "SQUARE, 3:7, SW, '', '', NW",
            "SQUARE, 0:3, NW, '', '', NE",
            "SQUARE, 7:0, NE, '', '', SW",
            "SQUARE, 0:7, SW, '', '', NE",
            "SQUARE, 3:0, NE, '', 4:0, SW",
            "HEXAGON, 2:3, N, 2:2, '', S",
            "HEXAGON, 2:0, N, '', '', S",
            "HEXAGON, 2:3, NE, 3:2, 3:3, NW",
            "HEXAGON, 2:3, NE, 3:2, 2:2, SE",
            "HEXAGON, 2:3, NE, 3:2, '', SW",
            "HEXAGON, 2:3, NE, 3:2, 2:2 3:3, SW",
            "HEXAGON, 3:3, SE, 4:4, 4:3, SW",
            "HEXAGON, 3:3, SE, 4:4, 3:4, NE",
            "HEXAGON, 2:0, NE, '', '', SE",
            "HEXAGON, 7:3, NE, '', '', NW",
            "HEXAGON, 3:7, SE, '', '', NE",
            "HEXAGON, 0:3, SW, '', '', SE",
            "HEXAGON, 7:0, NE, '', '', SW",
            "HEXAGON, 0:7, SW, '', '', NE",
            "HEXAGON, 7:3, NE, '', 7:2, SW"
    })
    void testPerformAgentStepBouncesOffBlockedTarget(CellShape cellShape,
                                                     String start,
                                                     CompassDirection direction,
                                                     String targetWall,
                                                     String sideWalls,
                                                     CompassDirection expectedDirection) {
        ReboundingConfig config = createConfig(cellShape);
        var model = createModel(config);
        GridCoordinate startCoordinate = parseCoordinates(start).getFirst();
        List<GridCoordinate> targetWallCoordinates = parseCoordinates(targetWall);
        List<GridCoordinate> sideWallCoordinates = parseCoordinates(sideWalls);
        targetWallCoordinates.forEach(coordinate -> model.setEntity(coordinate, TerrainConstant.WALL));
        sideWallCoordinates.forEach(coordinate -> model.setEntity(coordinate, TerrainConstant.WALL));
        var rebounder = new Rebounder(direction);
        model.setEntity(startCoordinate, rebounder);
        var statistics = createStatistics(model);

        performAgentStep(config, model, startCoordinate, statistics);

        assertAll(
                () -> assertEquals(expectedDirection, rebounder.direction()),
                () -> assertSame(rebounder, model.getEntity(startCoordinate)),
                () -> assertTrue(targetWallCoordinates.stream().allMatch(c -> model.getEntity(c).isGround())),
                () -> assertTrue(sideWallCoordinates.stream().allMatch(c -> model.getEntity(c).isWall())),
                () -> assertEquals(sideWallCoordinates.size(), statistics.wallCells()),
                () -> assertEquals(targetWallCoordinates.size(), statistics.cumulativeBrokenWallCount())
        );
    }

    @Test
    void testPerformAgentStepTreatsRebounderInSideCellAsFree() {
        ReboundingConfig config = createConfig(CellShape.SQUARE);
        var model = createModel(config);
        var start = new GridCoordinate(3, 3);
        model.setEntity(new GridCoordinate(4, 2), TerrainConstant.WALL);
        model.setEntity(new GridCoordinate(3, 2), TerrainConstant.WALL);
        model.setEntity(new GridCoordinate(4, 3), new Rebounder(CompassDirection.W));
        var rebounder = new Rebounder(CompassDirection.NE);
        model.setEntity(start, rebounder);
        var statistics = createStatistics(model);

        performAgentStep(config, model, start, statistics);

        assertEquals(CompassDirection.SE, rebounder.direction());
    }

    @Test
    void testPerformAgentStepReversesStraightRebounderWithEdgesOnly() {
        ReboundingConfig config = createConfig(CellShape.SQUARE, NeighborhoodMode.EDGES_ONLY);
        var model = createModel(config);
        var start = new GridCoordinate(0, 3);
        var rebounder = new Rebounder(CompassDirection.W);
        model.setEntity(start, rebounder);
        var statistics = createStatistics(model);

        performAgentStep(config, model, start, statistics);

        assertAll(
                () -> assertEquals(CompassDirection.E, rebounder.direction()),
                () -> assertSame(rebounder, model.getEntity(start))
        );
    }

    @Test
    void testPerformAgentStepKnocksOutRebounder() {
        ReboundingConfig config = createConfig(CellShape.HEXAGON);
        var model = createModel(config);
        var start = new GridCoordinate(2, 3);
        var target = new GridCoordinate(2, 2);
        var rebounder = new Rebounder(CompassDirection.N);
        model.setEntity(start, rebounder);
        model.setEntity(target, new Rebounder(CompassDirection.S));
        var statistics = createStatistics(model);

        performAgentStep(config, model, start, statistics);

        assertAll(
                () -> assertSame(rebounder, model.getEntity(target)),
                () -> assertTrue(model.getEntity(start).isGround()),
                () -> assertEquals(CompassDirection.N, rebounder.direction()),
                () -> assertEquals(1, model.countEntities(ReboundingEntity::isRebounder)),
                () -> assertEquals(1, statistics.rebounderCells()),
                () -> assertEquals(1, statistics.cumulativeKnockedOutRebounderCount())
        );
    }

    @Test
    void testPerformAgentStepIgnoresKnockedOutRebounder() {
        ReboundingConfig config = createConfig(CellShape.SQUARE);
        var model = createModel(config);
        var start = new GridCoordinate(3, 3);
        var knockedOut = new Rebounder(CompassDirection.E);
        var otherRebounder = new Rebounder(CompassDirection.W);
        model.setEntity(start, otherRebounder);
        var statistics = createStatistics(model);

        new ReboundingStepLogic(model.structure(), config)
                .performAgentStep(new GridCell<>(start, knockedOut), model, STEP_INDEX, statistics);

        assertAll(
                () -> assertSame(otherRebounder, model.getEntity(start)),
                () -> assertEquals(CompassDirection.E, knockedOut.direction()),
                () -> assertEquals(CompassDirection.W, otherRebounder.direction()),
                () -> assertEquals(1, statistics.rebounderCells())
        );
    }

    @Test
    void testPerformAgentStepThrowsForNonRebounder() {
        ReboundingConfig config = createConfig(CellShape.SQUARE);
        var model = createModel(config);
        var coordinate = new GridCoordinate(3, 3);
        model.setEntity(coordinate, TerrainConstant.WALL);
        var statistics = createStatistics(model);
        var stepLogic = new ReboundingStepLogic(model.structure(), config);
        var wallCell = model.getGridCell(coordinate);

        assertThrows(IllegalArgumentException.class,
                () -> stepLogic.performAgentStep(wallCell, model, STEP_INDEX, statistics));
    }

}
