package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.simulations.core.model.BaseSimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremaMode;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;

import java.util.List;

/**
 * Statistics of Snake with the snake head, wall, and food cell counts, the cumulative snake deaths, and the cumulative
 * food eaten.
 */
public final class SnakeStatistics extends BaseSimulationStatistics {

    public static final String KEY_SNAKE_HEAD_CELLS = "snakeHeadCells";
    public static final String KEY_LIVING_SNAKE_HEAD_CELLS = "livingSnakeHeadCells";
    public static final String KEY_WALL_CELLS = "wallCells";
    public static final String KEY_FOOD_CELLS = "foodCells";
    public static final String KEY_CUMULATIVE_SNAKE_DEATH_COUNT = "cumulativeSnakeDeathCount";
    public static final String KEY_CUMULATIVE_FOOD_EATEN_COUNT = "cumulativeFoodEatenCount";

    private static final String SNAKE_OBSERVATION_CELLS_SNAKE_HEAD = "snake.observation.cells.snakehead";
    private static final String SNAKE_OBSERVATION_CELLS_LIVING_SNAKE_HEAD = "snake.observation.cells.livingsnakehead";
    private static final String SNAKE_OBSERVATION_CELLS_WALL = "snake.observation.cells.wall";
    private static final String SNAKE_OBSERVATION_CELLS_FOOD = "snake.observation.cells.food";
    private static final String SNAKE_OBSERVATION_CUMULATIVE_SNAKE_DEATH_COUNT =
            "snake.observation.cumulativesnakedeathcount";
    private static final String SNAKE_OBSERVATION_CUMULATIVE_FOOD_EATEN_COUNT =
            "snake.observation.cumulativefoodeatencount";

    private static final List<StatisticsMetric<SnakeStatistics>> METRICS = List.of(
            new StatisticsMetric<>(KEY_SNAKE_HEAD_CELLS, SNAKE_OBSERVATION_CELLS_SNAKE_HEAD,
                    SnakeStatistics::snakeHeadCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_LIVING_SNAKE_HEAD_CELLS, SNAKE_OBSERVATION_CELLS_LIVING_SNAKE_HEAD,
                    SnakeStatistics::livingSnakeHeadCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_WALL_CELLS, SNAKE_OBSERVATION_CELLS_WALL,
                    SnakeStatistics::wallCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_FOOD_CELLS, SNAKE_OBSERVATION_CELLS_FOOD,
                    SnakeStatistics::foodCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_CUMULATIVE_SNAKE_DEATH_COUNT, SNAKE_OBSERVATION_CUMULATIVE_SNAKE_DEATH_COUNT,
                    SnakeStatistics::cumulativeSnakeDeathCount,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_CUMULATIVE_FOOD_EATEN_COUNT, SNAKE_OBSERVATION_CUMULATIVE_FOOD_EATEN_COUNT,
                    SnakeStatistics::cumulativeFoodEatenCount,
                    StatisticsExtremaMode.NONE)
    );

    private int snakeHeadCells;
    private int livingSnakeHeadCells;
    private int wallCells;
    private int foodCells;
    private int cumulativeSnakeDeathCount;
    private int cumulativeFoodEatenCount;

    public SnakeStatistics(GridStructure gridStructure) {
        super(gridStructure);
    }

    public static List<StatisticsMetric<SnakeStatistics>> metrics() {
        return METRICS;
    }

    public int snakeHeadCells() {
        return snakeHeadCells;
    }

    public int livingSnakeHeadCells() {
        return livingSnakeHeadCells;
    }

    public int wallCells() {
        return wallCells;
    }

    public int foodCells() {
        return foodCells;
    }

    public int cumulativeSnakeDeathCount() {
        return cumulativeSnakeDeathCount;
    }

    public int cumulativeFoodEatenCount() {
        return cumulativeFoodEatenCount;
    }

    void initializeStartupCellCounts(int snakeHeadCellsInitial,
                                     int wallCellsInitial,
                                     int foodCellsInitial) {
        snakeHeadCells = snakeHeadCellsInitial;
        livingSnakeHeadCells = snakeHeadCellsInitial;
        wallCells = wallCellsInitial;
        foodCells = foodCellsInitial;
    }

    void adjustSnakeHeadCells(int snakeHeadCellsDelta) {
        snakeHeadCells += snakeHeadCellsDelta;
    }

    void adjustLivingSnakeHeadCells(int livingSnakeHeadCellsDelta) {
        livingSnakeHeadCells += livingSnakeHeadCellsDelta;
    }

    void adjustWallCells(int wallCellsDelta) {
        wallCells += wallCellsDelta;
    }

    void adjustFoodCells(int foodCellsDelta) {
        foodCells += foodCellsDelta;
    }

    void adjustCumulativeSnakeDeathCount(int cumulativeSnakeDeathCountDelta) {
        cumulativeSnakeDeathCount = adjustCumulativeCount(cumulativeSnakeDeathCount, cumulativeSnakeDeathCountDelta);
    }

    void adjustCumulativeFoodEatenCount(int cumulativeFoodEatenCountDelta) {
        cumulativeFoodEatenCount = adjustCumulativeCount(cumulativeFoodEatenCount, cumulativeFoodEatenCountDelta);
    }

    @Override
    public String toString() {
        return "SnakeStatistics{" +
                baseToString() +
                ", snakeHeadCells=" + snakeHeadCells +
                ", livingSnakeHeadCells=" + livingSnakeHeadCells +
                ", wallCells=" + wallCells +
                ", foodCells=" + foodCells +
                ", cumulativeSnakeDeathCount=" + cumulativeSnakeDeathCount +
                ", cumulativeFoodEatenCount=" + cumulativeFoodEatenCount +
                '}';
    }

}
