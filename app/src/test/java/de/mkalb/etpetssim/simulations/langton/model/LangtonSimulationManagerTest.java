package de.mkalb.etpetssim.simulations.langton.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.langton.model.entity.Ant;
import de.mkalb.etpetssim.simulations.langton.model.entity.LangtonEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class LangtonSimulationManagerTest {

    private static final int STEPS = 500;
    private static final int HIGHWAY_START_STEP = 11_000;
    private static final int HIGHWAY_PERIOD = 104;
    private static final int HIGHWAY_SHIFT = 2;

    private static LangtonSimulationManager createManager(CellShape cellShape, int gridWidth, int gridHeight,
                                                          long seed) {
        return new LangtonSimulationManager(new LangtonConfig(
                cellShape,
                LangtonConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                gridWidth,
                gridHeight,
                LangtonConstraints.CELL_EDGE_LENGTH_DEFAULT,
                LangtonConstraints.CELL_DISPLAY_MODE_DEFAULT,
                seed,
                LangtonConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                LangtonMovementRules.parse(LangtonConstraints.MOVEMENT_RULES_DEFAULT)
        ));
    }

    private static LangtonSimulationManager createDefaultManager(long seed) {
        return createManager(LangtonConstraints.CELL_SHAPE_DEFAULT, LangtonConstraints.GRID_WIDTH_DEFAULT,
                LangtonConstraints.GRID_HEIGHT_DEFAULT, seed);
    }

    private static GridCoordinate antCoordinate(LangtonSimulationManager manager) {
        List<GridCoordinate> coordinates = manager.currentGridModel().antModel()
                .filteredCoordinates(LangtonEntity::isAgent);
        assertEquals(1, coordinates.size());
        return coordinates.getFirst();
    }

    private static CompassDirection antDirection(LangtonSimulationManager manager) {
        GridCoordinate coordinate = antCoordinate(manager);
        return ((Ant) manager.currentGridModel().antModel().getEntity(coordinate)).direction();
    }

    private static void executeSteps(LangtonSimulationManager manager, int count) {
        manager.executeSteps(count, false, () -> {
        });
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE,   200, 200, 100, 100",
            "SQUARE,   102, 106,  50,  52",
            "HEXAGON,  102, 106,  50,  52",
            "TRIANGLE, 102, 106,  50,  52",
            "TRIANGLE, 100, 100,  50,  50"
    })
    void testConstructor(CellShape cellShape, int gridWidth, int gridHeight, int expectedX, int expectedY) {
        LangtonSimulationManager manager = createManager(cellShape, gridWidth, gridHeight, 1L);
        GridCoordinate expectedCoordinate = new GridCoordinate(expectedX, expectedY);
        LangtonGridModel model = manager.currentGridModel();

        assertAll(
                () -> assertEquals(expectedCoordinate, antCoordinate(manager)),
                () -> assertEquals(CompassDirection.N, antDirection(manager)),
                () -> assertEquals(TerrainConstant.COLOR_1, model.terrainModel().getEntity(expectedCoordinate)),
                () -> assertEquals(List.of(expectedCoordinate), model.terrainModel().nonDefaultCoordinates().stream()
                        .toList()),
                () -> assertEquals(1, manager.statistics().antCells()),
                () -> assertEquals(1, manager.statistics().visitedCells()),
                () -> assertEquals(0, manager.statistics().stepCount())
        );
    }

    @Test
    void testExecuteStepsIsReproducibleWithDifferentSeeds() {
        LangtonSimulationManager first = createDefaultManager(1L);
        LangtonSimulationManager second = createDefaultManager(2L);

        executeSteps(first, STEPS);
        executeSteps(second, STEPS);

        // Langton's Ant uses no random numbers, so the seed must not change the run.
        assertAll(
                () -> assertEquals(first.currentGridModel().terrainModel().allCells(),
                        second.currentGridModel().terrainModel().allCells()),
                () -> assertEquals(antCoordinate(first), antCoordinate(second)),
                () -> assertEquals(antDirection(first), antDirection(second)),
                () -> assertEquals(first.statistics().visitedCells(), second.statistics().visitedCells()),
                () -> assertEquals(STEPS, second.statistics().stepCount())
        );
    }

    @Test
    void testExecuteStepsBuildsHighwayWithDefaultRule() {
        LangtonSimulationManager manager = createDefaultManager(1L);
        executeSteps(manager, HIGHWAY_START_STEP);
        GridCoordinate first = antCoordinate(manager);
        CompassDirection firstDirection = antDirection(manager);

        executeSteps(manager, HIGHWAY_PERIOD);
        GridCoordinate second = antCoordinate(manager);
        executeSteps(manager, HIGHWAY_PERIOD);
        GridCoordinate third = antCoordinate(manager);

        // On the highway, the ant repeats a cycle of 104 steps that shifts it two cells diagonally.
        assertAll(
                () -> assertEquals(HIGHWAY_SHIFT, Math.abs(second.x() - first.x())),
                () -> assertEquals(HIGHWAY_SHIFT, Math.abs(second.y() - first.y())),
                () -> assertEquals(second.x() - first.x(), third.x() - second.x()),
                () -> assertEquals(second.y() - first.y(), third.y() - second.y()),
                () -> assertEquals(firstDirection, antDirection(manager))
        );
    }

}
