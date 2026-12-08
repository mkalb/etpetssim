package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.simulations.core.model.BaseSimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsChartGroup;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtremaMode;
import de.mkalb.etpetssim.simulations.core.model.StatisticsMetric;

import java.util.List;

/**
 * Statistics of Sugarscape with the resource and agent cell counts, the total sugar, the Gini coefficient of the agent
 * energy, and the cumulative deaths by starvation and by old age.
 *
 * <p>The step recounts the cell counts, the total sugar, and the Gini coefficient from the whole grid model. A user
 * action adjusts the resource cell count and the total sugar by the change of its cell.
 */
public final class SugarStatistics extends BaseSimulationStatistics {

    public static final String KEY_RESOURCE_CELLS = "resourceCells";
    public static final String KEY_AGENT_CELLS = "agentCells";
    public static final String KEY_TOTAL_SUGAR = "totalSugar";
    public static final String KEY_AGENT_ENERGY_GINI_PERCENT = "agentEnergyGiniPercent";
    public static final String KEY_CUMULATIVE_STARVATION_DEATH_COUNT = "cumulativeStarvationDeathCount";
    public static final String KEY_CUMULATIVE_AGE_DEATH_COUNT = "cumulativeAgeDeathCount";

    private static final String SUGAR_OBSERVATION_CELLS_RESOURCE = "sugar.observation.cells.resource";
    private static final String SUGAR_OBSERVATION_CELLS_AGENT = "sugar.observation.cells.agent";
    private static final String SUGAR_OBSERVATION_TOTAL_SUGAR = "sugar.observation.totalsugar";
    private static final String SUGAR_OBSERVATION_AGENT_ENERGY_GINI_PERCENT =
            "sugar.observation.agentenergyginipercent";
    private static final String SUGAR_OBSERVATION_CUMULATIVE_STARVATION_DEATH_COUNT =
            "sugar.observation.cumulativestarvationdeathcount";
    private static final String SUGAR_OBSERVATION_CUMULATIVE_AGE_DEATH_COUNT =
            "sugar.observation.cumulativeagedeathcount";

    private static final List<StatisticsMetric<SugarStatistics>> METRICS = List.of(
            new StatisticsMetric<>(KEY_RESOURCE_CELLS, SUGAR_OBSERVATION_CELLS_RESOURCE,
                    SugarStatistics::resourceCells,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_AGENT_CELLS, SUGAR_OBSERVATION_CELLS_AGENT,
                    SugarStatistics::agentCells,
                    StatisticsExtremaMode.MAX),
            new StatisticsMetric<>(KEY_TOTAL_SUGAR, SUGAR_OBSERVATION_TOTAL_SUGAR,
                    SugarStatistics::totalSugar,
                    StatisticsExtremaMode.MIN_AND_MAX, StatisticsChartGroup.PRIMARY),
            new StatisticsMetric<>(KEY_AGENT_ENERGY_GINI_PERCENT, SUGAR_OBSERVATION_AGENT_ENERGY_GINI_PERCENT,
                    SugarStatistics::agentEnergyGiniPercent,
                    StatisticsExtremaMode.MIN_AND_MAX, StatisticsChartGroup.SECONDARY),
            new StatisticsMetric<>(KEY_CUMULATIVE_STARVATION_DEATH_COUNT,
                    SUGAR_OBSERVATION_CUMULATIVE_STARVATION_DEATH_COUNT,
                    SugarStatistics::cumulativeStarvationDeathCount,
                    StatisticsExtremaMode.NONE),
            new StatisticsMetric<>(KEY_CUMULATIVE_AGE_DEATH_COUNT,
                    SUGAR_OBSERVATION_CUMULATIVE_AGE_DEATH_COUNT,
                    SugarStatistics::cumulativeAgeDeathCount,
                    StatisticsExtremaMode.NONE)
    );

    private int resourceCells;
    private int agentCells;
    private int totalSugar;
    private int agentEnergyGiniPercent;
    private int cumulativeStarvationDeathCount;
    private int cumulativeAgeDeathCount;

    public SugarStatistics(GridStructure gridStructure) {
        super(gridStructure);
    }

    public static List<StatisticsMetric<SugarStatistics>> metrics() {
        return METRICS;
    }

    public int resourceCells() {
        return resourceCells;
    }

    public int agentCells() {
        return agentCells;
    }

    public int totalSugar() {
        return totalSugar;
    }

    /**
     * Returns the Gini coefficient of the energy of all agents in percent, rounded to an integer.
     *
     * @return the Gini coefficient from {@code 0} (all agents have the same energy) up to {@code 100} as the energy
     * concentrates on one agent; {@code 0} without agents
     */
    public int agentEnergyGiniPercent() {
        return agentEnergyGiniPercent;
    }

    public int cumulativeStarvationDeathCount() {
        return cumulativeStarvationDeathCount;
    }

    public int cumulativeAgeDeathCount() {
        return cumulativeAgeDeathCount;
    }

    void initializeStartupCellCounts(SugarCensus census) {
        setCellCounts(census);
    }

    void setCellCounts(SugarCensus census) {
        resourceCells = census.resourceCells();
        agentCells = census.agentCells();
        totalSugar = census.totalSugar();
        agentEnergyGiniPercent = census.agentEnergyGiniPercent();
    }

    void adjustResourceCells(int resourceCellsDelta) {
        resourceCells += resourceCellsDelta;
    }

    void adjustAgentCells(int agentCellsDelta) {
        agentCells += agentCellsDelta;
    }

    void adjustTotalSugar(int totalSugarDelta) {
        totalSugar += totalSugarDelta;
    }

    void adjustCumulativeStarvationDeathCount(int starvationDeathCountDelta) {
        cumulativeStarvationDeathCount = adjustCumulativeCount(cumulativeStarvationDeathCount,
                starvationDeathCountDelta);
    }

    void adjustCumulativeAgeDeathCount(int ageDeathCountDelta) {
        cumulativeAgeDeathCount = adjustCumulativeCount(cumulativeAgeDeathCount, ageDeathCountDelta);
    }

    @Override
    public String toString() {
        return "SugarStatistics{" +
                baseToString() +
                ", resourceCells=" + resourceCells +
                ", agentCells=" + agentCells +
                ", totalSugar=" + totalSugar +
                ", agentEnergyGiniPercent=" + agentEnergyGiniPercent +
                ", cumulativeStarvationDeathCount=" + cumulativeStarvationDeathCount +
                ", cumulativeAgeDeathCount=" + cumulativeAgeDeathCount +
                '}';
    }

}
