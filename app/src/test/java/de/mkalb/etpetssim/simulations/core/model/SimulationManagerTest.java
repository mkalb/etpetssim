package de.mkalb.etpetssim.simulations.core.model;

import de.mkalb.etpetssim.simulations.conway.model.ConwaySimulationManager;
import de.mkalb.etpetssim.simulations.conway.model.ConwayStatistics;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsSimulationManager;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsStatistics;
import de.mkalb.etpetssim.simulations.forest.model.ForestSimulationManager;
import de.mkalb.etpetssim.simulations.forest.model.ForestStatistics;
import de.mkalb.etpetssim.simulations.lab.model.LabConfig;
import de.mkalb.etpetssim.simulations.lab.model.LabConstraints;
import de.mkalb.etpetssim.simulations.lab.model.LabSimulationManager;
import de.mkalb.etpetssim.simulations.lab.model.LabStatistics;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConfig;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConstraints;
import de.mkalb.etpetssim.simulations.langton.model.LangtonSimulationManager;
import de.mkalb.etpetssim.simulations.langton.model.LangtonStatistics;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConfig;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConstraints;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingSimulationManager;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingStatistics;
import de.mkalb.etpetssim.simulations.snake.model.SnakeSimulationManager;
import de.mkalb.etpetssim.simulations.snake.model.SnakeStatistics;
import de.mkalb.etpetssim.simulations.sugar.model.SugarSimulationManager;
import de.mkalb.etpetssim.simulations.sugar.model.SugarStatistics;
import de.mkalb.etpetssim.simulations.wator.model.WatorSimulationManager;
import de.mkalb.etpetssim.simulations.wator.model.WatorStatistics;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.CONWAY_GOLDEN_VALUES_STEPS;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.ETPETS_GOLDEN_VALUES_STEPS;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.FOREST_GOLDEN_VALUES_STEPS;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.SNAKE_GOLDEN_VALUES_STEPS;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.SUGAR_GOLDEN_VALUES_STEPS;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.WATOR_GOLDEN_VALUES_STEPS;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.createConwayConfig;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.createEtpetsConfig;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.createForestConfig;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.createSnakeConfig;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.createSugarConfig;
import static de.mkalb.etpetssim.simulations.core.model.GoldenValueTestSupport.createWatorConfig;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SimulationManagerTest {

    private static ReboundingConfig createReboundingConfig() {
        return new ReboundingConfig(
                ReboundingConstraints.CELL_SHAPE_DEFAULT,
                ReboundingConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                ReboundingConstraints.GRID_WIDTH_DEFAULT,
                ReboundingConstraints.GRID_HEIGHT_DEFAULT,
                ReboundingConstraints.CELL_EDGE_LENGTH_DEFAULT,
                ReboundingConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                ReboundingConstraints.VERTICAL_WALLS_DEFAULT,
                ReboundingConstraints.REBOUNDER_PERCENT_DEFAULT,
                ReboundingConstraints.NEIGHBORHOOD_MODE_DEFAULT
        );
    }

    private static SimulationInitializationCancellation cancellationOnCheck(int cancellationCheck) {
        var checkCount = new AtomicInteger();
        return () -> {
            if (checkCount.incrementAndGet() == cancellationCheck) {
                throw new SimulationInitializationCanceledException();
            }
        };
    }

    private static LangtonConfig createLangtonConfig() {
        return new LangtonConfig(
                LangtonConstraints.CELL_SHAPE_DEFAULT,
                LangtonConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                LangtonConstraints.GRID_WIDTH_MIN,
                LangtonConstraints.GRID_HEIGHT_MIN,
                LangtonConstraints.CELL_EDGE_LENGTH_DEFAULT,
                LangtonConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                LangtonConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                LangtonMovementRules.parse(LangtonConstraints.MOVEMENT_RULES_DEFAULT)
        );
    }

    private static LabConfig createLabConfig() {
        return createLabConfig(LabConstraints.GRID_WIDTH_DEFAULT, LabConstraints.GRID_HEIGHT_DEFAULT);
    }

    private static LabConfig createLabConfig(int gridWidth, int gridHeight) {
        return new LabConfig(
                LabConstraints.CELL_SHAPE_DEFAULT,
                LabConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                gridWidth,
                gridHeight,
                LabConstraints.GRID_MODEL_TYPE_DEFAULT,
                LabConstraints.CELL_EDGE_LENGTH_DEFAULT,
                LabConstraints.CELL_DISPLAY_MODE_DEFAULT,
                LabConstraints.COLOR_MODE_DEFAULT,
                LabConstraints.BASE_LAYER_DEFAULT,
                LabConstraints.CELL_TEXT_DEFAULT,
                LabConstraints.GRID_BACKGROUND_DEFAULT,
                1L,
                LabConstraints.DISTRIBUTION_DEFAULT,
                LabConstraints.HIGHLIGHTED_PERCENT_DEFAULT,
                LabConstraints.PATTERN_DEFAULT,
                LabConstraints.TEST_INTERVAL_LOWER_DEFAULT,
                LabConstraints.TEST_INTERVAL_UPPER_DEFAULT,
                LabConstraints.NEIGHBORHOOD_MODE_DEFAULT
        );
    }

    private static <STA extends SimulationStatistics> void assertStepZeroSample(
            AbstractSimulationManager<?, ?, ?, STA> manager,
            List<StatisticsMetric<STA>> metrics) {
        var history = manager.statisticsHistory();
        Map<String, Double> expectedValues = new LinkedHashMap<>();
        metrics.forEach(metric -> expectedValues.put(metric.key(),
                metric.extractor().applyAsDouble(manager.statistics())));
        assertAll(
                manager.getClass().getSimpleName(),
                () -> assertEquals(1, history.size()),
                () -> assertEquals(0, history.getFirst().stepCount()),
                () -> assertEquals(0, history.getFirst().stepTimingStatistics().sumNanos()),
                () -> assertEquals(expectedValues, history.getFirst().values())
        );
    }

    @Test
    void testConstructorHonorsCancellationForEtpetsDuringTerrainPopulation() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new EtpetsSimulationManager(
                        createEtpetsConfig(200, 200, EtpetsConstraints.ROCK_PERCENT_MAX),
                        cancellationOnCheck(3)));
    }

    @Test
    void testConstructorHonorsCancellationForConwayDuringGridPopulation() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new ConwaySimulationManager(createConwayConfig(), cancellationOnCheck(3)));
    }

    @Test
    void testConstructorHonorsCancellationForForestDuringGridPopulation() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new ForestSimulationManager(createForestConfig(), cancellationOnCheck(3)));
    }

    @Test
    void testConstructorHonorsCancellationForLabDuringGridPopulation() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new LabSimulationManager(
                        createLabConfig(LabConstraints.GRID_WIDTH_MAX, LabConstraints.GRID_HEIGHT_MAX),
                        cancellationOnCheck(3)));
    }

    @Test
    void testConstructorHonorsCancellationForLangtonBeforeGridInitialization() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new LangtonSimulationManager(createLangtonConfig(), cancellationOnCheck(1)));
    }

    @Test
    void testConstructorHonorsCancellationForSugarDuringSugarBandPlacement() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new SugarSimulationManager(createSugarConfig(), cancellationOnCheck(3)));
    }

    @Test
    void testConstructorHonorsCancellationForWatorDuringFishPopulation() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new WatorSimulationManager(createWatorConfig(), cancellationOnCheck(3)));
    }

    @Test
    void testConstructorHonorsCancellationForSnakeDuringCoordinateSearch() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new SnakeSimulationManager(createSnakeConfig(), cancellationOnCheck(10)));
    }

    @Test
    void testConstructorHonorsCancellationForReboundingDuringCoordinateSearch() {
        assertThrows(SimulationInitializationCanceledException.class,
                () -> new ReboundingSimulationManager(createReboundingConfig(), cancellationOnCheck(6)));
    }

    @Test
    void testConstructorRecordsStepZeroSampleForAllManagers() {
        assertAll(
                () -> assertStepZeroSample(new ConwaySimulationManager(createConwayConfig()),
                        ConwayStatistics.metrics()),
                () -> assertStepZeroSample(new EtpetsSimulationManager(createEtpetsConfig()),
                        EtpetsStatistics.metrics()),
                () -> assertStepZeroSample(new ForestSimulationManager(createForestConfig()),
                        ForestStatistics.metrics()),
                () -> assertStepZeroSample(new LabSimulationManager(createLabConfig()), LabStatistics.metrics()),
                () -> assertStepZeroSample(new LangtonSimulationManager(createLangtonConfig()),
                        LangtonStatistics.metrics()),
                () -> assertStepZeroSample(new ReboundingSimulationManager(createReboundingConfig()),
                        ReboundingStatistics.metrics()),
                () -> assertStepZeroSample(new SnakeSimulationManager(createSnakeConfig()), SnakeStatistics.metrics()),
                () -> assertStepZeroSample(new SugarSimulationManager(createSugarConfig()), SugarStatistics.metrics()),
                () -> assertStepZeroSample(new WatorSimulationManager(createWatorConfig()), WatorStatistics.metrics())
        );
    }

    @Test
    void testStatisticsExtremaForConwayHasFinitePositiveMaxAliveCells() {
        ConwaySimulationManager manager = new ConwaySimulationManager(createConwayConfig());

        manager.executeSteps(20, false, () -> {
        });

        double genericAliveMax = manager.statisticsExtrema().maximumValues().get(ConwayStatistics.KEY_ALIVE_CELLS)
                .value();
        assertAll(
                () -> assertTrue(manager.statisticsExtrema().minimumValues()
                        .containsKey(ConwayStatistics.KEY_ALIVE_CELLS)),
                () -> assertTrue(manager.statisticsExtrema().maximumValues()
                        .containsKey(ConwayStatistics.KEY_ALIVE_CELLS)),
                () -> assertTrue(Double.isFinite(genericAliveMax)),
                () -> assertTrue(genericAliveMax >= 0.0d),
                () -> assertFalse(manager.statisticsExtrema().minimumValues()
                        .containsKey(ConwayStatistics.KEY_CHANGED_CELLS)),
                () -> assertTrue(manager.statisticsExtrema().maximumValues()
                        .containsKey(ConwayStatistics.KEY_CHANGED_CELLS)),
                () -> assertTrue(manager.statisticsExtrema().minimumValues()
                        .containsKey(ConwayStatistics.KEY_DEAD_CELLS)),
                () -> assertTrue(manager.statisticsExtrema().maximumValues()
                        .containsKey(ConwayStatistics.KEY_DEAD_CELLS))
        );
    }

    @Test
    void testStatisticsExtremaForForestHasFiniteNonNegativeMaxima() {
        ForestSimulationManager manager = new ForestSimulationManager(createForestConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericMaxima = manager.statisticsExtrema().maximumValues();
        var genericMinima = manager.statisticsExtrema().minimumValues();
        assertAll(
                () -> assertTrue(genericMaxima.containsKey(ForestStatistics.KEY_EMPTY_CELLS)),
                () -> assertTrue(Double.isFinite(genericMaxima.get(ForestStatistics.KEY_EMPTY_CELLS).value())),
                () -> assertTrue(genericMaxima.containsKey(ForestStatistics.KEY_TREE_CELLS)),
                () -> assertTrue(Double.isFinite(genericMaxima.get(ForestStatistics.KEY_TREE_CELLS).value())),
                () -> assertTrue(genericMaxima.get(ForestStatistics.KEY_TREE_CELLS).value() >= 0.0d),
                () -> assertTrue(genericMinima.containsKey(ForestStatistics.KEY_TREE_CELLS)),
                () -> assertTrue(Double.isFinite(genericMinima.get(ForestStatistics.KEY_TREE_CELLS).value())),
                () -> assertTrue(genericMaxima.containsKey(ForestStatistics.KEY_BURNING_CELLS)),
                () -> assertTrue(Double.isFinite(genericMaxima.get(ForestStatistics.KEY_BURNING_CELLS).value())),
                () -> assertTrue(genericMaxima.get(ForestStatistics.KEY_BURNING_CELLS).value() >= 0.0d)
        );
    }

    @Test
    void testStatisticsExtremaForWatorHasFiniteMinMax() {
        WatorSimulationManager manager = new WatorSimulationManager(createWatorConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericExtrema = manager.statisticsExtrema();
        assertAll(
                () -> assertTrue(genericExtrema.minimumValues().containsKey(WatorStatistics.KEY_FISH_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.minimumValues().get(WatorStatistics.KEY_FISH_CELLS).value())),
                () -> assertTrue(genericExtrema.maximumValues().containsKey(WatorStatistics.KEY_FISH_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.maximumValues().get(WatorStatistics.KEY_FISH_CELLS).value())),
                () -> assertTrue(genericExtrema.minimumValues().containsKey(WatorStatistics.KEY_SHARK_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.minimumValues().get(WatorStatistics.KEY_SHARK_CELLS).value())),
                () -> assertTrue(genericExtrema.maximumValues().containsKey(WatorStatistics.KEY_SHARK_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.maximumValues().get(WatorStatistics.KEY_SHARK_CELLS).value()))
        );
    }

    @Test
    void testStatisticsExtremaForEtpetsHasPresenceAndNoneAbsence() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createEtpetsConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericExtrema = manager.statisticsExtrema();
        assertAll(
                () -> assertTrue(genericExtrema.minimumValues().containsKey(EtpetsStatistics.KEY_ACTIVE_PET_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.minimumValues().get(EtpetsStatistics.KEY_ACTIVE_PET_CELLS).value())),
                () -> assertTrue(genericExtrema.maximumValues().containsKey(EtpetsStatistics.KEY_ACTIVE_PET_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.maximumValues().get(EtpetsStatistics.KEY_ACTIVE_PET_CELLS).value())),
                () -> assertFalse(genericExtrema.minimumValues().containsKey(EtpetsStatistics.KEY_EGG_CELLS)),
                () -> assertTrue(genericExtrema.maximumValues().containsKey(EtpetsStatistics.KEY_EGG_CELLS)),
                () -> assertTrue(Double
                        .isFinite(genericExtrema.maximumValues().get(EtpetsStatistics.KEY_EGG_CELLS).value())),
                () -> assertFalse(genericExtrema.minimumValues()
                        .containsKey(EtpetsStatistics.KEY_CUMULATIVE_PET_DEATH_COUNT)),
                () -> assertFalse(genericExtrema.maximumValues()
                        .containsKey(EtpetsStatistics.KEY_CUMULATIVE_PET_DEATH_COUNT))
        );
    }

    @Test
    void testStatisticsExtremaForSnakeHasPresenceAndNoneAbsence() {
        SnakeSimulationManager manager = new SnakeSimulationManager(createSnakeConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericExtrema = manager.statisticsExtrema();
        assertAll(
                () -> assertFalse(genericExtrema.minimumValues().containsKey(SnakeStatistics.KEY_SNAKE_HEAD_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues().containsKey(SnakeStatistics.KEY_SNAKE_HEAD_CELLS)),
                () -> assertFalse(genericExtrema.minimumValues()
                        .containsKey(SnakeStatistics.KEY_LIVING_SNAKE_HEAD_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues()
                        .containsKey(SnakeStatistics.KEY_LIVING_SNAKE_HEAD_CELLS)),
                () -> assertFalse(genericExtrema.minimumValues().containsKey(SnakeStatistics.KEY_WALL_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues().containsKey(SnakeStatistics.KEY_WALL_CELLS)),
                () -> assertFalse(genericExtrema.minimumValues().containsKey(SnakeStatistics.KEY_FOOD_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues().containsKey(SnakeStatistics.KEY_FOOD_CELLS)),
                () -> assertFalse(genericExtrema.minimumValues()
                        .containsKey(SnakeStatistics.KEY_CUMULATIVE_SNAKE_DEATH_COUNT)),
                () -> assertFalse(genericExtrema.maximumValues()
                        .containsKey(SnakeStatistics.KEY_CUMULATIVE_SNAKE_DEATH_COUNT)),
                () -> assertFalse(genericExtrema.minimumValues()
                        .containsKey(SnakeStatistics.KEY_CUMULATIVE_FOOD_EATEN_COUNT)),
                () -> assertFalse(genericExtrema.maximumValues()
                        .containsKey(SnakeStatistics.KEY_CUMULATIVE_FOOD_EATEN_COUNT))
        );
    }

    @Test
    void testStatisticsExtremaForSugarHasPresence() {
        SugarSimulationManager manager = new SugarSimulationManager(createSugarConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericExtrema = manager.statisticsExtrema();
        assertAll(
                () -> assertFalse(genericExtrema.minimumValues().containsKey(SugarStatistics.KEY_RESOURCE_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues().containsKey(SugarStatistics.KEY_RESOURCE_CELLS)),
                () -> assertFalse(genericExtrema.minimumValues().containsKey(SugarStatistics.KEY_AGENT_CELLS)),
                () -> assertTrue(genericExtrema.maximumValues().containsKey(SugarStatistics.KEY_AGENT_CELLS)),
                () -> assertTrue(genericExtrema.minimumValues().containsKey(SugarStatistics.KEY_TOTAL_SUGAR)),
                () -> assertTrue(genericExtrema.maximumValues().containsKey(SugarStatistics.KEY_TOTAL_SUGAR)),
                () -> assertTrue(genericExtrema.minimumValues()
                        .containsKey(SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT)),
                () -> assertTrue(genericExtrema.maximumValues()
                        .containsKey(SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT)),
                () -> assertFalse(genericExtrema.minimumValues()
                        .containsKey(SugarStatistics.KEY_CUMULATIVE_STARVATION_DEATH_COUNT)),
                () -> assertFalse(genericExtrema.maximumValues()
                        .containsKey(SugarStatistics.KEY_CUMULATIVE_STARVATION_DEATH_COUNT)),
                () -> assertFalse(genericExtrema.minimumValues()
                        .containsKey(SugarStatistics.KEY_CUMULATIVE_AGE_DEATH_COUNT)),
                () -> assertFalse(genericExtrema.maximumValues()
                        .containsKey(SugarStatistics.KEY_CUMULATIVE_AGE_DEATH_COUNT))
        );
    }

    @Test
    void testStatisticsExtremaForReboundingHasNoExtrema() {
        ReboundingSimulationManager manager = new ReboundingSimulationManager(createReboundingConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericExtrema = manager.statisticsExtrema();
        assertAll(
                () -> assertTrue(genericExtrema.minimumValues().isEmpty()),
                () -> assertTrue(genericExtrema.maximumValues().isEmpty())
        );
    }

    @Test
    void testStatisticsExtremaForLangtonHasMaxPresenceAndNoneAbsence() {
        LangtonSimulationManager manager = new LangtonSimulationManager(createLangtonConfig());

        manager.executeSteps(20, false, () -> {
        });

        var genericExtrema = manager.statisticsExtrema();
        assertAll(
                () -> assertFalse(genericExtrema.minimumValues().containsKey(LangtonStatistics.KEY_VISITED_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues().containsKey(LangtonStatistics.KEY_VISITED_CELLS)),
                () -> assertFalse(genericExtrema.minimumValues().containsKey(LangtonStatistics.KEY_ANT_CELLS)),
                () -> assertFalse(genericExtrema.maximumValues().containsKey(LangtonStatistics.KEY_ANT_CELLS))
        );
    }

    @Test
    void testStatisticsExtremaForConwayMatchesGoldenValues() {
        ConwaySimulationManager batch = new ConwaySimulationManager(createConwayConfig());
        batch.executeSteps(CONWAY_GOLDEN_VALUES_STEPS, false, () -> {
        });

        ConwaySimulationManager singleStep = new ConwaySimulationManager(createConwayConfig());
        for (int i = 0; i < CONWAY_GOLDEN_VALUES_STEPS; i++) {
            singleStep.executeSteps(1, false, () -> {
            });
        }

        assertAll(
                () -> assertEquals(3350,
                        batch.statisticsExtrema().minimumValues().get(ConwayStatistics.KEY_ALIVE_CELLS).value(),
                        "batch: minAliveCells"),
                () -> assertEquals(6734,
                        batch.statisticsExtrema().maximumValues().get(ConwayStatistics.KEY_ALIVE_CELLS).value(),
                        "batch: maxAliveCells"),
                () -> assertEquals(6411,
                        batch.statisticsExtrema().maximumValues().get(ConwayStatistics.KEY_CHANGED_CELLS).value(),
                        "batch: maxChangedCells"),
                () -> assertEquals(3350,
                        singleStep.statisticsExtrema().minimumValues().get(ConwayStatistics.KEY_ALIVE_CELLS).value(),
                        "singleStep: minAliveCells"),
                () -> assertEquals(6734,
                        singleStep.statisticsExtrema().maximumValues().get(ConwayStatistics.KEY_ALIVE_CELLS).value(),
                        "singleStep: maxAliveCells"),
                () -> assertEquals(6411,
                        singleStep.statisticsExtrema().maximumValues().get(ConwayStatistics.KEY_CHANGED_CELLS).value(),
                        "singleStep: maxChangedCells")
        );
    }

    @Test
    void testStatisticsExtremaForForestMatchesGoldenValues() {
        ForestSimulationManager batch = new ForestSimulationManager(createForestConfig());
        batch.executeSteps(FOREST_GOLDEN_VALUES_STEPS, false, () -> {
        });

        ForestSimulationManager singleStep = new ForestSimulationManager(createForestConfig());
        for (int i = 0; i < FOREST_GOLDEN_VALUES_STEPS; i++) {
            singleStep.executeSteps(1, false, () -> {
            });
        }

        assertAll(
                () -> assertEquals(3200,
                        batch.statisticsExtrema().maximumValues().get(ForestStatistics.KEY_EMPTY_CELLS).value(),
                        "batch: maxEmptyCells"),
                () -> assertEquals(800,
                        batch.statisticsExtrema().minimumValues().get(ForestStatistics.KEY_TREE_CELLS).value(),
                        "batch: minTreeCells"),
                () -> assertEquals(831,
                        batch.statisticsExtrema().maximumValues().get(ForestStatistics.KEY_TREE_CELLS).value(),
                        "batch: maxTreeCells"),
                () -> assertEquals(11,
                        batch.statisticsExtrema().maximumValues().get(ForestStatistics.KEY_BURNING_CELLS).value(),
                        "batch: maxBurningCells"),
                () -> assertEquals(3200,
                        singleStep.statisticsExtrema().maximumValues().get(ForestStatistics.KEY_EMPTY_CELLS).value(),
                        "singleStep: maxEmptyCells"),
                () -> assertEquals(800,
                        singleStep.statisticsExtrema().minimumValues().get(ForestStatistics.KEY_TREE_CELLS).value(),
                        "singleStep: minTreeCells"),
                () -> assertEquals(831,
                        singleStep.statisticsExtrema().maximumValues().get(ForestStatistics.KEY_TREE_CELLS).value(),
                        "singleStep: maxTreeCells"),
                () -> assertEquals(11,
                        singleStep.statisticsExtrema().maximumValues().get(ForestStatistics.KEY_BURNING_CELLS).value(),
                        "singleStep: maxBurningCells")
        );
    }

    @Test
    void testStatisticsExtremaForWatorMatchesGoldenValues() {
        WatorSimulationManager batch = new WatorSimulationManager(createWatorConfig());
        batch.executeSteps(WATOR_GOLDEN_VALUES_STEPS, false, () -> {
        });

        WatorSimulationManager singleStep = new WatorSimulationManager(createWatorConfig());
        for (int i = 0; i < WATOR_GOLDEN_VALUES_STEPS; i++) {
            singleStep.executeSteps(1, false, () -> {
            });
        }

        assertAll(
                () -> assertEquals(2100,
                        batch.statisticsExtrema().minimumValues().get(WatorStatistics.KEY_FISH_CELLS).value(),
                        "batch: minFishCells"),
                () -> assertEquals(3058,
                        batch.statisticsExtrema().maximumValues().get(WatorStatistics.KEY_FISH_CELLS).value(),
                        "batch: maxFishCells"),
                () -> assertEquals(525,
                        batch.statisticsExtrema().minimumValues().get(WatorStatistics.KEY_SHARK_CELLS).value(),
                        "batch: minSharkCells"),
                () -> assertEquals(1465,
                        batch.statisticsExtrema().maximumValues().get(WatorStatistics.KEY_SHARK_CELLS).value(),
                        "batch: maxSharkCells"),
                () -> assertEquals(2100,
                        singleStep.statisticsExtrema().minimumValues().get(WatorStatistics.KEY_FISH_CELLS).value(),
                        "singleStep: minFishCells"),
                () -> assertEquals(3058,
                        singleStep.statisticsExtrema().maximumValues().get(WatorStatistics.KEY_FISH_CELLS).value(),
                        "singleStep: maxFishCells"),
                () -> assertEquals(525,
                        singleStep.statisticsExtrema().minimumValues().get(WatorStatistics.KEY_SHARK_CELLS).value(),
                        "singleStep: minSharkCells"),
                () -> assertEquals(1465,
                        singleStep.statisticsExtrema().maximumValues().get(WatorStatistics.KEY_SHARK_CELLS).value(),
                        "singleStep: maxSharkCells")
        );
    }

    @Test
    void testStatisticsForSugarMatchesGoldenValues() {
        SugarSimulationManager batch = new SugarSimulationManager(createSugarConfig());
        batch.executeSteps(SUGAR_GOLDEN_VALUES_STEPS, false, () -> {
        });

        SugarSimulationManager singleStep = new SugarSimulationManager(createSugarConfig());
        for (int i = 0; i < SUGAR_GOLDEN_VALUES_STEPS; i++) {
            singleStep.executeSteps(1, false, () -> {
            });
        }

        assertAll(
                () -> assertEquals(3114,
                        batch.statisticsExtrema().minimumValues().get(SugarStatistics.KEY_TOTAL_SUGAR).value(),
                        "batch: minTotalSugar"),
                () -> assertEquals(4715,
                        batch.statisticsExtrema().maximumValues().get(SugarStatistics.KEY_TOTAL_SUGAR).value(),
                        "batch: maxTotalSugar"),
                () -> assertEquals(23,
                        batch.statisticsExtrema().minimumValues()
                                .get(SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT).value(),
                        "batch: minAgentEnergyGiniPercent"),
                () -> assertEquals(49,
                        batch.statisticsExtrema().maximumValues()
                                .get(SugarStatistics.KEY_AGENT_ENERGY_GINI_PERCENT).value(),
                        "batch: maxAgentEnergyGiniPercent"),
                () -> assertEquals(250,
                        batch.statisticsExtrema().maximumValues().get(SugarStatistics.KEY_AGENT_CELLS).value(),
                        "batch: maxAgentCells"),
                () -> assertEquals(250, batch.statistics().agentCells(), "batch: agentCells"),
                () -> assertEquals(251, batch.statistics().cumulativeStarvationDeathCount(),
                        "batch: cumulativeStarvationDeathCount"),
                () -> assertEquals(248, batch.statistics().cumulativeAgeDeathCount(),
                        "batch: cumulativeAgeDeathCount"),
                () -> assertEquals(batch.statistics().toString(), singleStep.statistics().toString(),
                        "singleStep: statistics"),
                () -> assertEquals(batch.statisticsExtrema(), singleStep.statisticsExtrema(),
                        "singleStep: statisticsExtrema")
        );
    }

    @Test
    void testStatisticsForSnakeMatchesGoldenValues() {
        SnakeSimulationManager batch = new SnakeSimulationManager(createSnakeConfig());
        batch.executeSteps(SNAKE_GOLDEN_VALUES_STEPS, false, () -> {
        });

        SnakeSimulationManager singleStep = new SnakeSimulationManager(createSnakeConfig());
        for (int i = 0; i < SNAKE_GOLDEN_VALUES_STEPS; i++) {
            singleStep.executeSteps(1, false, () -> {
            });
        }

        // Snake has no metrics with extrema, so the final statistics of the run are compared.
        assertAll(
                () -> assertEquals(15, batch.statistics().livingSnakeHeadCells(), "batch: livingSnakeHeadCells"),
                () -> assertEquals(50, batch.statistics().foodCells(), "batch: foodCells"),
                () -> assertEquals(3, batch.statistics().cumulativeSnakeDeathCount(),
                        "batch: cumulativeSnakeDeathCount"),
                () -> assertEquals(64, batch.statistics().cumulativeFoodEatenCount(),
                        "batch: cumulativeFoodEatenCount"),
                () -> assertEquals(15, singleStep.statistics().livingSnakeHeadCells(),
                        "singleStep: livingSnakeHeadCells"),
                () -> assertEquals(50, singleStep.statistics().foodCells(), "singleStep: foodCells"),
                () -> assertEquals(3, singleStep.statistics().cumulativeSnakeDeathCount(),
                        "singleStep: cumulativeSnakeDeathCount"),
                () -> assertEquals(64, singleStep.statistics().cumulativeFoodEatenCount(),
                        "singleStep: cumulativeFoodEatenCount")
        );
    }

    @Test
    void testStatisticsForEtpetsMatchesGoldenValues() {
        EtpetsSimulationManager batch = new EtpetsSimulationManager(createEtpetsConfig());
        batch.executeSteps(ETPETS_GOLDEN_VALUES_STEPS, false, () -> {
        });

        EtpetsSimulationManager singleStep = new EtpetsSimulationManager(createEtpetsConfig());
        for (int i = 0; i < ETPETS_GOLDEN_VALUES_STEPS; i++) {
            singleStep.executeSteps(1, false, () -> {
            });
        }

        assertAll(
                () -> assertEquals(10,
                        batch.statisticsExtrema().minimumValues().get(EtpetsStatistics.KEY_ACTIVE_PET_CELLS).value(),
                        "batch: minActivePetCells"),
                () -> assertEquals(17,
                        batch.statisticsExtrema().maximumValues().get(EtpetsStatistics.KEY_ACTIVE_PET_CELLS).value(),
                        "batch: maxActivePetCells"),
                () -> assertEquals(2,
                        batch.statisticsExtrema().maximumValues().get(EtpetsStatistics.KEY_EGG_CELLS).value(),
                        "batch: maxEggCells"),
                () -> assertEquals(17, batch.statistics().activePetCells(), "batch: activePetCells"),
                () -> assertEquals(0, batch.statistics().eggCells(), "batch: eggCells"),
                () -> assertEquals(5, batch.statistics().cumulativePetDeathCount(),
                        "batch: cumulativePetDeathCount"),
                () -> assertEquals(batch.statistics().toString(), singleStep.statistics().toString(),
                        "singleStep: statistics"),
                () -> assertEquals(batch.statisticsExtrema(), singleStep.statisticsExtrema(),
                        "singleStep: statisticsExtrema")
        );
    }

}
