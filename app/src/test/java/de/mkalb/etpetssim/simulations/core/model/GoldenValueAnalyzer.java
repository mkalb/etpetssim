package de.mkalb.etpetssim.simulations.core.model;

import de.mkalb.etpetssim.simulations.conway.model.ConwaySimulationManager;
import de.mkalb.etpetssim.simulations.conway.model.ConwayStatistics;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsSimulationManager;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsStatistics;
import de.mkalb.etpetssim.simulations.forest.model.ForestSimulationManager;
import de.mkalb.etpetssim.simulations.forest.model.ForestStatistics;
import de.mkalb.etpetssim.simulations.snake.model.SnakeSimulationManager;
import de.mkalb.etpetssim.simulations.sugar.model.SugarSimulationManager;
import de.mkalb.etpetssim.simulations.sugar.model.SugarStatistics;
import de.mkalb.etpetssim.simulations.wator.model.WatorSimulationManager;
import de.mkalb.etpetssim.simulations.wator.model.WatorStatistics;

import java.util.Locale;

/**
 * Manual utility to re-capture the golden values for Conway, Forest, Wator, Sugar, Snake, and ET Pets: extrema and
 * values of the final statistics. Run it when simulation logic changes to refresh the hard-coded expectations in
 * {@code SimulationManagerTest} ({@code testStatisticsExtremaFor<Simulation>MatchesGoldenValues} for Conway, Forest,
 * and Wator, {@code testStatisticsFor<Simulation>MatchesGoldenValues} for Sugar, Snake, and ET Pets). Each value is
 * printed under the label of its assertion message.
 *
 * <p>The configurations and step counts come from {@code GoldenValueTestSupport}, which the tests use as well. Forest
 * uses fixed rule values instead of its defaults, so that tuning the defaults does not change its golden values.
 *
 * <p>Run it from the IDE or, after {@code app:compileTestJava}, with {@code java -cp <class path> <class name>} from
 * the repository root. The class path consists of {@code app/build/classes/java/main},
 * {@code app/build/classes/java/test}, and {@code app/build/resources/main}; JavaFX is not needed.
 */
public final class GoldenValueAnalyzer {

    private GoldenValueAnalyzer() {
    }

    /**
     * Runs the six simulations with golden values and prints the captured values.
     * Intended for manual invocation when the simulation logic changes.
     */
    static void main() {
        Locale.setDefault(Locale.ROOT);
        printConway();
        printForest();
        printWator();
        printSugar();
        printSnake();
        printEtpets();
    }

    private static void printConway() {
        var manager = new ConwaySimulationManager(GoldenValueTestSupport.createConwayConfig());
        executeAndPrintHeader("Conway", manager, GoldenValueTestSupport.CONWAY_GOLDEN_VALUES_STEPS);
        var extrema = manager.statisticsExtrema();
        printValue("minAliveCells", minimumValue(extrema, ConwayStatistics.KEY_ALIVE_CELLS));
        printValue("maxAliveCells", maximumValue(extrema, ConwayStatistics.KEY_ALIVE_CELLS));
        printValue("maxChangedCells", maximumValue(extrema, ConwayStatistics.KEY_CHANGED_CELLS));
    }

    private static void printForest() {
        var manager = new ForestSimulationManager(GoldenValueTestSupport.createForestConfig());
        executeAndPrintHeader("Forest", manager, GoldenValueTestSupport.FOREST_GOLDEN_VALUES_STEPS);
        var extrema = manager.statisticsExtrema();
        printValue("maxEmptyCells", maximumValue(extrema, ForestStatistics.KEY_EMPTY_CELLS));
        printValue("minTreeCells", minimumValue(extrema, ForestStatistics.KEY_TREE_CELLS));
        printValue("maxTreeCells", maximumValue(extrema, ForestStatistics.KEY_TREE_CELLS));
        printValue("maxBurningCells", maximumValue(extrema, ForestStatistics.KEY_BURNING_CELLS));
    }

    private static void printWator() {
        var manager = new WatorSimulationManager(GoldenValueTestSupport.createWatorConfig());
        executeAndPrintHeader("Wator", manager, GoldenValueTestSupport.WATOR_GOLDEN_VALUES_STEPS);
        var extrema = manager.statisticsExtrema();
        printValue("minFishCells", minimumValue(extrema, WatorStatistics.KEY_FISH_CELLS));
        printValue("maxFishCells", maximumValue(extrema, WatorStatistics.KEY_FISH_CELLS));
        printValue("minSharkCells", minimumValue(extrema, WatorStatistics.KEY_SHARK_CELLS));
        printValue("maxSharkCells", maximumValue(extrema, WatorStatistics.KEY_SHARK_CELLS));
    }

    private static void printSugar() {
        var manager = new SugarSimulationManager(GoldenValueTestSupport.createSugarConfig());
        executeAndPrintHeader("Sugar", manager, GoldenValueTestSupport.SUGAR_GOLDEN_VALUES_STEPS);
        var extrema = manager.statisticsExtrema();
        var statistics = manager.statistics();
        printValue("minTotalSugar", minimumValue(extrema, SugarStatistics.KEY_TOTAL_SUGAR));
        printValue("maxTotalSugar", maximumValue(extrema, SugarStatistics.KEY_TOTAL_SUGAR));
        printValue("minAgentEnergyGiniPercent", minimumValue(extrema, SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT));
        printValue("maxAgentEnergyGiniPercent", maximumValue(extrema, SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT));
        printValue("maxAgentCells", maximumValue(extrema, SugarStatistics.KEY_AGENT_CELLS));
        printValue("agentCells", statistics.agentCells());
        printValue("cumulativeStarvationDeathCount", statistics.cumulativeStarvationDeathCount());
        printValue("cumulativeAgeDeathCount", statistics.cumulativeAgeDeathCount());
    }

    private static void printSnake() {
        var manager = new SnakeSimulationManager(GoldenValueTestSupport.createSnakeConfig());
        executeAndPrintHeader("Snake", manager, GoldenValueTestSupport.SNAKE_GOLDEN_VALUES_STEPS);
        var statistics = manager.statistics();
        printValue("livingSnakeHeadCells", statistics.livingSnakeHeadCells());
        printValue("foodCells", statistics.foodCells());
        printValue("cumulativeSnakeDeathCount", statistics.cumulativeSnakeDeathCount());
        printValue("cumulativeFoodEatenCount", statistics.cumulativeFoodEatenCount());
    }

    private static void printEtpets() {
        var manager = new EtpetsSimulationManager(GoldenValueTestSupport.createEtpetsConfig());
        executeAndPrintHeader("ET Pets", manager, GoldenValueTestSupport.ETPETS_GOLDEN_VALUES_STEPS);
        var extrema = manager.statisticsExtrema();
        var statistics = manager.statistics();
        printValue("minActivePetCells", minimumValue(extrema, EtpetsStatistics.KEY_ACTIVE_PET_CELLS));
        printValue("maxActivePetCells", maximumValue(extrema, EtpetsStatistics.KEY_ACTIVE_PET_CELLS));
        printValue("maxEggCells", maximumValue(extrema, EtpetsStatistics.KEY_EGG_CELLS));
        printValue("activePetCells", statistics.activePetCells());
        printValue("eggCells", statistics.eggCells());
        printValue("cumulativePetDeathCount", statistics.cumulativePetDeathCount());
    }

    private static void executeAndPrintHeader(String simulation, AbstractSimulationManager<?, ?, ?, ?> manager,
                                              int stepCount) {
        manager.executeSteps(stepCount, false, () -> {
        });
        System.out.printf(Locale.ROOT, "=== %s (seed=%d, steps=%d) ===%n",
                simulation, GoldenValueTestSupport.SEED, stepCount);
    }

    private static void printValue(String label, int value) {
        System.out.printf(Locale.ROOT, "  %-30s = %d%n", label, value);
    }

    private static int minimumValue(StatisticsExtrema extrema, String key) {
        return extrema.minimumValues().get(key).intValue();
    }

    private static int maximumValue(StatisticsExtrema extrema, String key) {
        return extrema.maximumValues().get(key).intValue();
    }

}
