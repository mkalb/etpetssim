package de.mkalb.etpetssim.simulations.rebounding.model;

import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.simulations.core.model.BaseSimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremaMode;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;

import java.util.List;

/**
 * Statistics of the Rebound Arena with the wall and rebounder cell counts and the cumulative broken walls and
 * knocked-out rebounders.
 */
public final class ReboundingStatistics extends BaseSimulationStatistics {

    public static final String KEY_WALL_CELLS = "wallCells";
    public static final String KEY_REBOUNDER_CELLS = "rebounderCells";
    public static final String KEY_CUMULATIVE_BROKEN_WALL_COUNT = "cumulativeBrokenWallCount";
    public static final String KEY_CUMULATIVE_KNOCKED_OUT_REBOUNDER_COUNT = "cumulativeKnockedOutRebounderCount";

    private static final String REBOUNDING_OBSERVATION_CELLS_WALL = "rebounding.observation.cells.wall";
    private static final String REBOUNDING_OBSERVATION_CELLS_REBOUNDER = "rebounding.observation.cells.rebounder";
    private static final String REBOUNDING_OBSERVATION_CUMULATIVE_BROKEN_WALL_COUNT =
            "rebounding.observation.cumulativebrokenwallcount";
    private static final String REBOUNDING_OBSERVATION_CUMULATIVE_KNOCKOUT_COUNT =
            "rebounding.observation.cumulativeknockoutcount";

    private static final List<StatisticsMetric<ReboundingStatistics>> METRICS = List.of(
            new StatisticsMetric<>(KEY_WALL_CELLS, REBOUNDING_OBSERVATION_CELLS_WALL,
                    ReboundingStatistics::wallCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_REBOUNDER_CELLS, REBOUNDING_OBSERVATION_CELLS_REBOUNDER,
                    ReboundingStatistics::rebounderCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_CUMULATIVE_BROKEN_WALL_COUNT,
                    REBOUNDING_OBSERVATION_CUMULATIVE_BROKEN_WALL_COUNT,
                    ReboundingStatistics::cumulativeBrokenWallCount,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_CUMULATIVE_KNOCKED_OUT_REBOUNDER_COUNT,
                    REBOUNDING_OBSERVATION_CUMULATIVE_KNOCKOUT_COUNT,
                    ReboundingStatistics::cumulativeKnockedOutRebounderCount,
                    StatisticsExtremaMode.NONE)
    );

    private int wallCells;
    private int rebounderCells;
    private int cumulativeBrokenWallCount;
    private int cumulativeKnockedOutRebounderCount;

    public ReboundingStatistics(GridStructure gridStructure) {
        super(gridStructure);
    }

    public static List<StatisticsMetric<ReboundingStatistics>> metrics() {
        return METRICS;
    }

    public int wallCells() {
        return wallCells;
    }

    public int rebounderCells() {
        return rebounderCells;
    }

    public int cumulativeBrokenWallCount() {
        return cumulativeBrokenWallCount;
    }

    public int cumulativeKnockedOutRebounderCount() {
        return cumulativeKnockedOutRebounderCount;
    }

    void initializeStartupCellCounts(int wallCellsInitial,
                                     int rebounderCellsInitial) {
        wallCells = wallCellsInitial;
        rebounderCells = rebounderCellsInitial;
    }

    void adjustWallCells(int wallCellsDelta) {
        wallCells += wallCellsDelta;
    }

    void adjustRebounderCells(int rebounderCellsDelta) {
        rebounderCells += rebounderCellsDelta;
    }

    void adjustCumulativeBrokenWallCount(int cumulativeBrokenWallCountDelta) {
        cumulativeBrokenWallCount = adjustCumulativeCount(cumulativeBrokenWallCount, cumulativeBrokenWallCountDelta);
    }

    void adjustCumulativeKnockedOutRebounderCount(int cumulativeKnockedOutRebounderCountDelta) {
        cumulativeKnockedOutRebounderCount = adjustCumulativeCount(cumulativeKnockedOutRebounderCount,
                cumulativeKnockedOutRebounderCountDelta);
    }

    @Override
    public String toString() {
        return "ReboundingStatistics{" +
                baseToString() +
                ", wallCells=" + wallCells +
                ", rebounderCells=" + rebounderCells +
                ", cumulativeBrokenWallCount=" + cumulativeBrokenWallCount +
                ", cumulativeKnockedOutRebounderCount=" + cumulativeKnockedOutRebounderCount +
                '}';
    }

}
