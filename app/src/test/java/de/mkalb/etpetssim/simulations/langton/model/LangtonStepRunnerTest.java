package de.mkalb.etpetssim.simulations.langton.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.ArrayGridModel;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.langton.model.entity.Ant;
import de.mkalb.etpetssim.simulations.langton.model.entity.LangtonEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class LangtonStepRunnerTest {

    private static final int GRID_SIZE = GridSize.MIN_SIZE;
    private static final GridCoordinate START = new GridCoordinate(4, 4);

    private static LangtonStepRunner createRunner(CellShape cellShape, GridEdgeBehavior gridEdgeBehavior,
                                                  String ruleString) {
        var config = new LangtonConfig(cellShape, gridEdgeBehavior, GRID_SIZE, GRID_SIZE,
                LangtonConstraints.CELL_EDGE_LENGTH_DEFAULT, LangtonConstraints.CELL_DISPLAY_MODE_DEFAULT, 1L,
                LangtonConstraints.NEIGHBORHOOD_MODE_DEFAULT, LangtonMovementRules.parse(ruleString));
        GridStructure structure = config.createGridStructure();
        var model = new LangtonGridModel(structure,
                new ArrayGridModel<>(structure, TerrainConstant.UNVISITED),
                new SparseGridModel<>(structure, NoAgent.NO_AGENT));
        return new LangtonStepRunner(model, config);
    }

    private static LangtonStatistics createStatistics(LangtonStepRunner runner) {
        var statistics = new LangtonStatistics(runner.model().structure());
        statistics.initializeStartupCellCounts(
                Math.toIntExact(runner.model().antModel().countEntities(LangtonEntity::isAgent)));
        return statistics;
    }

    private static List<GridCoordinate> antCoordinates(LangtonStepRunner runner) {
        return runner.model().antModel().filteredCoordinates(LangtonEntity::isAgent);
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE,   LR,  W",
            "SQUARE,   RR,  E",
            "SQUARE,   L2R, S",
            "SQUARE,   R2R, S",
            "SQUARE,   NR,  N",
            "SQUARE,   UR,  S",
            "HEXAGON,  LR,  NW",
            "HEXAGON,  RR,  NE",
            "HEXAGON,  L2R, SW",
            "HEXAGON,  R2R, SE",
            "HEXAGON,  NR,  N",
            "HEXAGON,  UR,  S",
            "TRIANGLE, LR,  NW",
            "TRIANGLE, RR,  NE",
            "TRIANGLE, UR,  S"
    })
    void testPerformStepTurnsAnt(CellShape cellShape, String ruleString, CompassDirection expectedDirection) {
        LangtonStepRunner runner = createRunner(cellShape, GridEdgeBehavior.WRAP_XY, ruleString);
        Ant ant = new Ant(CompassDirection.N);
        runner.model().antModel().setEntity(START, ant);
        LangtonStatistics statistics = createStatistics(runner);

        runner.performStep(1, statistics);

        List<GridCoordinate> antCoordinates = antCoordinates(runner);
        assertAll(
                () -> assertEquals(1, antCoordinates.size()),
                () -> assertEquals(expectedDirection, ant.direction()),
                () -> assertEquals(TerrainConstant.COLOR_1,
                        runner.model().terrainModel().getEntity(antCoordinates.getFirst())),
                () -> assertEquals(1, statistics.antCells()),
                () -> assertEquals(2, statistics.visitedCells())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "UNVISITED, COLOR_1, E, 2",
            "COLOR_0,   COLOR_1, E, 1",
            "COLOR_1,   COLOR_2, W, 1",
            "COLOR_2,   COLOR_0, E, 1"
    })
    void testPerformStepAdvancesCellStateCyclically(TerrainConstant initialTerrain, TerrainConstant expectedTerrain,
                                                    CompassDirection expectedDirection, int expectedVisitedCells) {
        LangtonStepRunner runner = createRunner(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY, "RLR");
        GridCoordinate target = new GridCoordinate(START.x(), START.y() - 1);
        Ant ant = new Ant(CompassDirection.N);
        runner.model().antModel().setEntity(START, ant);
        runner.model().terrainModel().setEntity(target, initialTerrain);
        LangtonStatistics statistics = createStatistics(runner);

        runner.performStep(1, statistics);

        assertAll(
                () -> assertEquals(List.of(target), antCoordinates(runner)),
                () -> assertEquals(expectedTerrain, runner.model().terrainModel().getEntity(target)),
                () -> assertEquals(expectedDirection, ant.direction()),
                () -> assertEquals(expectedVisitedCells, statistics.visitedCells())
        );
    }

    @Test
    void testPerformStepWrapsAntWithWrapXY() {
        LangtonStepRunner runner = createRunner(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY, "RL");
        runner.model().antModel().setEntity(new GridCoordinate(3, 0), new Ant(CompassDirection.N));
        LangtonStatistics statistics = createStatistics(runner);

        runner.performStep(1, statistics);

        assertAll(
                () -> assertEquals(List.of(new GridCoordinate(3, GRID_SIZE - 1)), antCoordinates(runner)),
                () -> assertEquals(1, statistics.antCells())
        );
    }

    @Test
    void testPerformStepRemovesAntWithAbsorbXY() {
        LangtonStepRunner runner = createRunner(CellShape.SQUARE, GridEdgeBehavior.ABSORB_XY, "RL");
        runner.model().antModel().setEntity(new GridCoordinate(3, 0), new Ant(CompassDirection.N));
        LangtonStatistics statistics = createStatistics(runner);

        runner.performStep(1, statistics);

        assertAll(
                () -> assertEquals(List.of(), antCoordinates(runner)),
                () -> assertEquals(0, statistics.antCells()),
                () -> assertEquals(1, statistics.visitedCells())
        );
    }

    @Test
    void testPerformStepRemovesAntMovingOntoOccupiedCell() {
        LangtonStepRunner runner = createRunner(CellShape.SQUARE, GridEdgeBehavior.WRAP_XY, "RL");
        GridCoordinate collision = new GridCoordinate(5, 4);
        runner.model().antModel().setEntity(new GridCoordinate(4, 4), new Ant(CompassDirection.E));
        runner.model().antModel().setEntity(new GridCoordinate(5, 5), new Ant(CompassDirection.N));
        LangtonStatistics statistics = createStatistics(runner);

        runner.performStep(1, statistics);

        // The ants move in row order: the first ant enters the cell before the second ant tries to.
        assertAll(
                () -> assertEquals(List.of(collision), antCoordinates(runner)),
                () -> assertEquals(1, statistics.antCells()),
                () -> assertEquals(3, statistics.visitedCells()),
                () -> assertEquals(TerrainConstant.COLOR_1, runner.model().terrainModel().getEntity(collision))
        );
    }

}
