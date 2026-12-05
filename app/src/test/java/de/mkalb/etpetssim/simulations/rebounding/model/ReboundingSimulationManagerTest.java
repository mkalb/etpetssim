package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.Rebounder;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReboundingSimulationManagerTest {

    private static final int STEPS = 100;

    private static ReboundingSimulationManager createManager(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return new ReboundingSimulationManager(values.toConfig());
    }

    private static List<Rebounder> rebounders(ReboundingSimulationManager manager) {
        return manager.currentGridModel().filteredCells(ReboundingEntity::isRebounder).stream()
                .map(GridCell::entity)
                .map(Rebounder.class::cast)
                .toList();
    }

    private static Map<Integer, Long> countWallCellsByColumn(ReboundingSimulationManager manager) {
        return manager.currentGridModel().filteredCells(ReboundingEntity::isWall).stream()
                .map(GridCell::coordinate)
                .collect(Collectors.groupingBy(GridCoordinate::x, TreeMap::new, Collectors.counting()));
    }

    private static List<String> describeCells(ReboundingSimulationManager manager) {
        return manager.currentGridModel().allCells().stream()
                .map(cell -> cell.coordinate().toDisplayString() + "=" + cell.entity())
                .toList();
    }

    private static List<Integer> describeStatistics(ReboundingSimulationManager manager) {
        ReboundingStatistics statistics = manager.statistics();
        return List.of(statistics.stepCount(), statistics.wallCells(), statistics.rebounderCells(),
                statistics.cumulativeBrokenWallCount(), statistics.cumulativeKnockedOutRebounderCount());
    }

    private static void executeSteps(ReboundingSimulationManager manager, int count) {
        manager.executeSteps(count, false, () -> {
        });
    }

    @Test
    void testConstructor() {
        ReboundingSimulationManager manager = createManager(_ -> {
        });
        int cellCount = manager.structure().cellCount();
        ReboundingStatistics statistics = manager.statistics();
        List<Rebounder> rebounders = rebounders(manager);
        List<CompassDirection> directionRing = CellNeighborhoods.directionRing(
                ReboundingConstraints.NEIGHBORHOOD_MODE_DEFAULT, ReboundingConstraints.CELL_SHAPE_DEFAULT);

        assertAll(
                () -> assertEquals(Map.of(17, (long) ReboundingConstraints.GRID_HEIGHT_DEFAULT,
                        52, (long) ReboundingConstraints.GRID_HEIGHT_DEFAULT), countWallCellsByColumn(manager)),
                () -> assertEquals(Math.round(ReboundingConstraints.REBOUNDER_PERCENT_DEFAULT * cellCount),
                        rebounders.size()),
                () -> assertEquals(2 * ReboundingConstraints.GRID_HEIGHT_DEFAULT, statistics.wallCells()),
                () -> assertEquals(rebounders.size(), statistics.rebounderCells()),
                () -> assertEquals(0, statistics.cumulativeBrokenWallCount()),
                () -> assertEquals(0, statistics.cumulativeKnockedOutRebounderCount()),
                () -> assertEquals(0, statistics.stepCount()),
                () -> assertTrue(rebounders.stream().allMatch(r -> directionRing.contains(r.direction())))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "70, 2, 0.02, 17 52",
            "70, 1, 0.02, 35",
            "8,  3, 0.0,  2 4 6",
            "8,  8, 0.0,  0 1 2 3 4 5 6 7",
            "8,  9, 0.0,  ''",
            "8,  8, 0.1,  ''",
            "8,  0, 0.0,  ''"
    })
    void testConstructorPlacesWallColumns(int gridWidth,
                                          int verticalWalls,
                                          double rebounderPercent,
                                          String expectedColumns) {
        ReboundingSimulationManager manager = createManager(v -> {
            v.gridWidth = gridWidth;
            v.gridHeight = GridSize.MIN_SIZE;
            v.verticalWalls = verticalWalls;
            v.rebounderPercent = rebounderPercent;
        });
        Map<Integer, Long> expected = expectedColumns.isBlank()
                ? Map.of()
                : Arrays.stream(expectedColumns.split(" "))
                        .collect(Collectors.toMap(Integer::valueOf, _ -> (long) GridSize.MIN_SIZE));

        // No walls are placed if the grid is narrower than the number of walls or walls and rebounders do not fit
        assertEquals(expected, countWallCellsByColumn(manager));
    }

    @Test
    void testExecuteStepsIsReproducibleWithSameSeed() {
        ReboundingSimulationManager first = createManager(_ -> {
        });
        ReboundingSimulationManager second = createManager(_ -> {
        });
        ReboundingSimulationManager otherSeed = createManager(v -> v.seed = 2L);

        executeSteps(first, STEPS);
        executeSteps(second, STEPS);
        executeSteps(otherSeed, STEPS);

        assertAll(
                () -> assertEquals(describeCells(first), describeCells(second)),
                () -> assertEquals(describeStatistics(first), describeStatistics(second)),
                () -> assertEquals(STEPS, second.statistics().stepCount()),
                () -> assertNotEquals(describeCells(first), describeCells(otherSeed))
        );
    }

    @ParameterizedTest
    @EnumSource(names = {"SQUARE", "HEXAGON"})
    void testExecuteStepsKeepsCountsConsistentWithModel(CellShape cellShape) {
        ReboundingSimulationManager manager = createManager(v -> v.cellShape = cellShape);
        int wallCellsInitial = manager.statistics().wallCells();
        int rebounderCellsInitial = manager.statistics().rebounderCells();

        executeSteps(manager, STEPS);

        var model = manager.currentGridModel();
        ReboundingStatistics statistics = manager.statistics();
        assertAll(
                () -> assertEquals(model.countEntities(ReboundingEntity::isWall), statistics.wallCells()),
                () -> assertEquals(model.countEntities(ReboundingEntity::isRebounder), statistics.rebounderCells()),
                () -> assertEquals(wallCellsInitial - statistics.wallCells(), statistics.cumulativeBrokenWallCount()),
                () -> assertEquals(rebounderCellsInitial - statistics.rebounderCells(),
                        statistics.cumulativeKnockedOutRebounderCount()),
                () -> assertTrue(statistics.cumulativeBrokenWallCount() > 0),
                () -> assertTrue(statistics.cumulativeKnockedOutRebounderCount() > 0)
        );
    }

    private static final class ConfigValues {

        CellShape cellShape = ReboundingConstraints.CELL_SHAPE_DEFAULT;
        int gridWidth = ReboundingConstraints.GRID_WIDTH_DEFAULT;
        int gridHeight = ReboundingConstraints.GRID_HEIGHT_DEFAULT;
        long seed = 1L;
        int verticalWalls = ReboundingConstraints.VERTICAL_WALLS_DEFAULT;
        double rebounderPercent = ReboundingConstraints.REBOUNDER_PERCENT_DEFAULT;

        ReboundingConfig toConfig() {
            return new ReboundingConfig(cellShape, ReboundingConstraints.GRID_EDGE_BEHAVIOR_DEFAULT, gridWidth,
                    gridHeight, ReboundingConstraints.CELL_EDGE_LENGTH_DEFAULT,
                    ReboundingConstraints.CELL_DISPLAY_MODE_DEFAULT, seed, verticalWalls, rebounderPercent,
                    ReboundingConstraints.NEIGHBORHOOD_MODE_DEFAULT);
        }

    }

}
