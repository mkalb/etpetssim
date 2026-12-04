package de.mkalb.etpetssim.simulations.wator.model;

import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.simulations.core.model.BaseSimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsChartGroup;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremaMode;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;

import java.util.List;

/**
 * Statistics of Wa-Tor with the fish and shark cell counts and the cumulative fish eaten.
 */
public final class WatorStatistics extends BaseSimulationStatistics {

    public static final String KEY_FISH_CELLS = "fishCells";
    public static final String KEY_SHARK_CELLS = "sharkCells";
    public static final String KEY_CUMULATIVE_FISH_EATEN_COUNT = "cumulativeFishEatenCount";

    private static final String WATOR_OBSERVATION_CELLS_FISH = "wator.observation.cells.fish";
    private static final String WATOR_OBSERVATION_CELLS_SHARK = "wator.observation.cells.shark";
    private static final String WATOR_OBSERVATION_CUMULATIVE_FISH_EATEN_COUNT =
            "wator.observation.cumulativefisheatencount";
    private static final int CHART_WINDOW_SIZE = 500;

    private static final List<StatisticsMetric<WatorStatistics>> METRICS = List.of(
            new StatisticsMetric<>(KEY_FISH_CELLS, WATOR_OBSERVATION_CELLS_FISH,
                    WatorStatistics::fishCells,
                    StatisticsExtremaMode.MIN_AND_MAX, StatisticsChartGroup.PRIMARY, CHART_WINDOW_SIZE),
            new StatisticsMetric<>(KEY_SHARK_CELLS, WATOR_OBSERVATION_CELLS_SHARK,
                    WatorStatistics::sharkCells,
                    StatisticsExtremaMode.MIN_AND_MAX, StatisticsChartGroup.PRIMARY, CHART_WINDOW_SIZE),
            new StatisticsMetric<>(KEY_CUMULATIVE_FISH_EATEN_COUNT, WATOR_OBSERVATION_CUMULATIVE_FISH_EATEN_COUNT,
                    WatorStatistics::cumulativeFishEatenCount,
                    StatisticsExtremaMode.NONE)
    );

    private int fishCells;
    private int sharkCells;
    private int cumulativeFishEatenCount;

    public WatorStatistics(GridStructure gridStructure) {
        super(gridStructure);
    }

    public static List<StatisticsMetric<WatorStatistics>> metrics() {
        return METRICS;
    }

    public int fishCells() {
        return fishCells;
    }

    public int sharkCells() {
        return sharkCells;
    }

    public int cumulativeFishEatenCount() {
        return cumulativeFishEatenCount;
    }

    void initializeStartupCellCounts(int fishCellsInitial,
                                     int sharkCellsInitial) {
        fishCells = fishCellsInitial;
        sharkCells = sharkCellsInitial;
    }

    void adjustFishCells(int fishCellsDelta) {
        fishCells += fishCellsDelta;
    }

    void adjustSharkCells(int sharkCellsDelta) {
        sharkCells += sharkCellsDelta;
    }

    /**
     * Adjusts the cumulative count of fish eaten by sharks.
     *
     * @param cumulativeFishEatenCountDelta the change of the count; the count stops at {@code Integer.MAX_VALUE}
     *                                      instead of overflowing
     */
    void adjustCumulativeFishEatenCount(int cumulativeFishEatenCountDelta) {
        cumulativeFishEatenCount = (int) Math.min((long) cumulativeFishEatenCount + cumulativeFishEatenCountDelta,
                Integer.MAX_VALUE);
    }

    @Override
    public String toString() {
        return "WatorStatistics{" +
                baseToString() +
                ", fishCells=" + fishCells +
                ", sharkCells=" + sharkCells +
                ", cumulativeFishEatenCount=" + cumulativeFishEatenCount +
                '}';
    }

}
