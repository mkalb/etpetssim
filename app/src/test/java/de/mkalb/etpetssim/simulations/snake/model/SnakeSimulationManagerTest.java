package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategy;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SnakeSimulationManagerTest {

    private static final int STEPS = 300;

    private static SnakeSimulationManager createManager(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return new SnakeSimulationManager(values.toConfig());
    }

    private static List<SnakeHead> snakeHeads(SnakeSimulationManager manager) {
        return manager.currentGridModel().filteredCells(SnakeEntity::isAgent).stream()
                .map(GridCell::entity)
                .map(SnakeHead.class::cast)
                .sorted(Comparator.comparingInt(SnakeHead::id))
                .toList();
    }

    private static List<String> describeCells(SnakeSimulationManager manager) {
        return manager.currentGridModel().allCells().stream()
                .map(cell -> cell.coordinate().toDisplayString() + "="
                        + ((cell.entity() instanceof SnakeHead snakeHead)
                        ? snakeHead.toString()
                        : cell.entity().descriptorId()))
                .toList();
    }

    private static List<Integer> describeStatistics(SnakeSimulationManager manager) {
        SnakeStatistics statistics = manager.statistics();
        return List.of(statistics.stepCount(), statistics.snakeHeadCells(), statistics.livingSnakeHeadCells(),
                statistics.wallCells(), statistics.foodCells(), statistics.cumulativeSnakeDeathCount(),
                statistics.cumulativeFoodEatenCount());
    }

    private static void executeSteps(SnakeSimulationManager manager, int count) {
        manager.executeSteps(count, false, () -> {
        });
    }

    @Test
    void testConstructor() {
        SnakeSimulationManager manager = createManager(_ -> {
        });
        var model = manager.currentGridModel();
        SnakeStatistics statistics = manager.statistics();
        List<SnakeHead> snakeHeads = snakeHeads(manager);
        List<SnakeMoveStrategy> strategies = SnakeMoveStrategies.strategies();

        assertAll(
                () -> assertEquals(IntStream.rangeClosed(1, SnakeConstraints.SNAKES_DEFAULT).boxed().toList(),
                        snakeHeads.stream().map(SnakeHead::id).toList()),
                () -> assertEquals(IntStream.range(0, SnakeConstraints.SNAKES_DEFAULT)
                                .mapToObj(index -> strategies.get(index % strategies.size()))
                                .toList(),
                        snakeHeads.stream().map(SnakeHead::strategy).toList()),
                () -> assertTrue(snakeHeads.stream()
                        .allMatch(snakeHead -> !snakeHead.isDead() && (snakeHead.segmentCount() == 0))),
                () -> assertEquals(SnakeConstraints.SNAKES_DEFAULT + 1, manager.nextSnakeId()),
                () -> assertEquals(SnakeConstraints.SNAKES_DEFAULT, statistics.snakeHeadCells()),
                () -> assertEquals(SnakeConstraints.SNAKES_DEFAULT, statistics.livingSnakeHeadCells()),
                () -> assertEquals(SnakeConstraints.FOOD_CELLS_DEFAULT, statistics.foodCells()),
                () -> assertEquals(SnakeConstraints.FOOD_CELLS_DEFAULT, model.countEntities(SnakeEntity::isFood)),
                () -> assertEquals(model.countEntities(SnakeEntity::isWall), statistics.wallCells()),
                () -> assertEquals(0, statistics.cumulativeSnakeDeathCount()),
                () -> assertEquals(0, statistics.cumulativeFoodEatenCount()),
                () -> assertEquals(0, statistics.stepCount())
        );
    }

    @Test
    void testConstructorLimitsFoodCellsToFreeCells() {
        SnakeSimulationManager manager = createManager(v -> {
            v.gridWidth = GridSize.MIN_SIZE;
            v.gridHeight = GridSize.MIN_SIZE;
            v.verticalWalls = 0;
            v.snakes = 4;
            v.foodCells = SnakeConstraints.FOOD_CELLS_MAX;
        });
        int expectedFoodCells = (GridSize.MIN_SIZE * GridSize.MIN_SIZE) - 4;

        assertAll(
                () -> assertEquals(expectedFoodCells, manager.statistics().foodCells()),
                () -> assertEquals(expectedFoodCells, manager.currentGridModel().countEntities(SnakeEntity::isFood)),
                () -> assertEquals(0, manager.currentGridModel().countEntities(SnakeEntity::isGround))
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, SnakeConstraints.VERTICAL_WALLS_DEFAULT})
    void testConstructorLimitsSnakesToFreeCells(int verticalWalls) {
        SnakeSimulationManager manager = createManager(v -> {
            v.gridWidth = 30;
            v.gridHeight = 30;
            v.verticalWalls = verticalWalls;
            v.snakes = SnakeConstraints.SNAKES_MAX;
        });
        var model = manager.currentGridModel();
        SnakeStatistics statistics = manager.statistics();
        int wallCells = Math.toIntExact(model.countEntities(SnakeEntity::isWall));
        int expectedSnakes = (30 * 30) - wallCells;

        assertAll(
                () -> assertEquals(verticalWalls > 0, wallCells > 0),
                () -> assertEquals(IntStream.rangeClosed(1, expectedSnakes).boxed().toList(),
                        snakeHeads(manager).stream().map(SnakeHead::id).toList()),
                () -> assertEquals(expectedSnakes + 1, manager.nextSnakeId()),
                () -> assertEquals(expectedSnakes, statistics.snakeHeadCells()),
                () -> assertEquals(expectedSnakes, statistics.livingSnakeHeadCells()),
                () -> assertEquals(0, statistics.foodCells())
        );
    }

    @Test
    void testConstructorPlacesVerticalWalls() {
        SnakeSimulationManager manager = createManager(_ -> {
        });
        Map<Integer, TreeSet<Integer>> wallRowsByColumn = manager.currentGridModel()
                .filteredCoordinates(SnakeEntity::isWall).stream()
                .collect(Collectors.groupingBy(GridCoordinate::x, TreeMap::new,
                        Collectors.mapping(GridCoordinate::y, Collectors.toCollection(TreeSet::new))));
        int maxWallLength = SnakeConstraints.GRID_HEIGHT_DEFAULT - 4;

        // Six walls on 100 columns have a spacing of 16 columns and are centered on the grid; each wall is one
        // contiguous run of rows that leaves at least four rows free.
        assertAll(
                () -> assertEquals(Set.of(10, 26, 42, 58, 74, 90), wallRowsByColumn.keySet()),
                () -> assertTrue(wallRowsByColumn.values().stream().allMatch(rows ->
                        (rows.size() <= maxWallLength) && (((rows.last() - rows.first()) + 1) == rows.size()))),
                () -> assertEquals(wallRowsByColumn.values().stream().mapToInt(Set::size).sum(),
                        manager.statistics().wallCells())
        );
    }

    @Test
    void testConstructorSkipsWallsOnNarrowGrid() {
        SnakeSimulationManager manager = createManager(v -> {
            v.gridWidth = GridSize.MIN_SIZE;
            v.gridHeight = GridSize.MIN_SIZE;
        });

        assertAll(
                () -> assertEquals(0, manager.currentGridModel().countEntities(SnakeEntity::isWall)),
                () -> assertEquals(0, manager.statistics().wallCells())
        );
    }

    @Test
    void testExecuteStepsIsReproducibleWithSameSeed() {
        SnakeSimulationManager first = createManager(_ -> {
        });
        SnakeSimulationManager second = createManager(_ -> {
        });
        SnakeSimulationManager otherSeed = createManager(v -> v.seed = 2L);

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
    @EnumSource(SnakeDeathMode.class)
    void testExecuteStepsKeepsCountsConsistentWithModel(SnakeDeathMode deathMode) {
        SnakeSimulationManager manager = createManager(v -> v.deathMode = deathMode);

        executeSteps(manager, STEPS);

        var model = manager.currentGridModel();
        SnakeStatistics statistics = manager.statistics();
        assertAll(
                () -> assertEquals(model.countEntities(SnakeEntity::isAgent), statistics.snakeHeadCells()),
                () -> assertEquals(snakeHeads(manager).stream().filter(snakeHead -> !snakeHead.isDead()).count(),
                        statistics.livingSnakeHeadCells()),
                () -> assertEquals(model.countEntities(SnakeEntity::isWall), statistics.wallCells()),
                () -> assertEquals(model.countEntities(SnakeEntity::isFood), statistics.foodCells())
        );
    }

    private static final class ConfigValues {

        int gridWidth = SnakeConstraints.GRID_WIDTH_DEFAULT;
        int gridHeight = SnakeConstraints.GRID_HEIGHT_DEFAULT;
        long seed = 1L;
        int verticalWalls = SnakeConstraints.VERTICAL_WALLS_DEFAULT;
        int foodCells = SnakeConstraints.FOOD_CELLS_DEFAULT;
        int snakes = SnakeConstraints.SNAKES_DEFAULT;
        SnakeDeathMode deathMode = SnakeConstraints.DEATH_MODE_DEFAULT;

        SnakeConfig toConfig() {
            return new SnakeConfig(SnakeConstraints.CELL_SHAPE_DEFAULT, SnakeConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                    gridWidth, gridHeight, SnakeConstraints.CELL_EDGE_LENGTH_DEFAULT,
                    SnakeConstraints.CELL_DISPLAY_MODE_DEFAULT, seed, verticalWalls, foodCells, snakes,
                    SnakeConstraints.INITIAL_PENDING_GROWTH_DEFAULT, SnakeConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                    deathMode, SnakeConstraints.GROWTH_PER_FOOD_DEFAULT, SnakeConstraints.BASE_POINTS_PER_FOOD_DEFAULT,
                    SnakeConstraints.SEGMENT_LENGTH_MULTIPLIER_DEFAULT);
        }

    }

}
