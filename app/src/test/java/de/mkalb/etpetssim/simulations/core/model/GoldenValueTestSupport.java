package de.mkalb.etpetssim.simulations.core.model;

import de.mkalb.etpetssim.simulations.conway.model.ConwayConfig;
import de.mkalb.etpetssim.simulations.conway.model.ConwayConstraints;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConfig;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConstraints;
import de.mkalb.etpetssim.simulations.forest.model.ForestConfig;
import de.mkalb.etpetssim.simulations.forest.model.ForestConstraints;
import de.mkalb.etpetssim.simulations.snake.model.SnakeConfig;
import de.mkalb.etpetssim.simulations.snake.model.SnakeConstraints;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeDeathMode;
import de.mkalb.etpetssim.simulations.sugar.model.SugarConfig;
import de.mkalb.etpetssim.simulations.sugar.model.SugarConstraints;
import de.mkalb.etpetssim.simulations.wator.model.WatorConfig;
import de.mkalb.etpetssim.simulations.wator.model.WatorConstraints;

final class GoldenValueTestSupport {

    static final long SEED = 1L;
    static final int CONWAY_GOLDEN_VALUES_STEPS = 20;
    static final int FOREST_GOLDEN_VALUES_STEPS = 20;
    static final int WATOR_GOLDEN_VALUES_STEPS = 20;
    static final int SUGAR_GOLDEN_VALUES_STEPS = 100;
    static final int SNAKE_GOLDEN_VALUES_STEPS = 200;
    static final int ETPETS_GOLDEN_VALUES_STEPS = 1_000;
    private static final double FOREST_TREE_DENSITY = 0.2d;
    private static final double FOREST_TREE_GROWTH_PROBABILITY = 0.002d;
    private static final double FOREST_LIGHTNING_IGNITION_PROBABILITY = 0.001d;

    private GoldenValueTestSupport() {
    }

    static ConwayConfig createConwayConfig() {
        return new ConwayConfig(
                ConwayConstraints.CELL_SHAPE_DEFAULT,
                ConwayConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                ConwayConstraints.GRID_WIDTH_DEFAULT,
                ConwayConstraints.GRID_HEIGHT_DEFAULT,
                ConwayConstraints.CELL_EDGE_LENGTH_DEFAULT,
                ConwayConstraints.CELL_DISPLAY_MODE_DEFAULT,
                SEED,
                ConwayConstraints.ALIVE_PERCENT_DEFAULT,
                ConwayConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                ConwayConstraints.TRANSITION_RULES_DEFAULT
        );
    }

    static ForestConfig createForestConfig() {
        return new ForestConfig(
                ForestConstraints.CELL_SHAPE_DEFAULT,
                ForestConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                ForestConstraints.GRID_WIDTH_DEFAULT,
                ForestConstraints.GRID_HEIGHT_DEFAULT,
                ForestConstraints.CELL_EDGE_LENGTH_DEFAULT,
                ForestConstraints.CELL_DISPLAY_MODE_DEFAULT,
                SEED,
                FOREST_TREE_DENSITY,
                ForestConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                FOREST_TREE_GROWTH_PROBABILITY,
                FOREST_LIGHTNING_IGNITION_PROBABILITY
        );
    }

    static WatorConfig createWatorConfig() {
        return new WatorConfig(
                WatorConstraints.CELL_SHAPE_DEFAULT,
                WatorConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                WatorConstraints.GRID_WIDTH_DEFAULT,
                WatorConstraints.GRID_HEIGHT_DEFAULT,
                WatorConstraints.CELL_EDGE_LENGTH_DEFAULT,
                WatorConstraints.CELL_DISPLAY_MODE_DEFAULT,
                SEED,
                WatorConstraints.FISH_PERCENT_DEFAULT,
                WatorConstraints.SHARK_PERCENT_DEFAULT,
                WatorConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                WatorConstraints.FISH_MAX_AGE_DEFAULT,
                WatorConstraints.FISH_MIN_REPRODUCTION_AGE_DEFAULT,
                WatorConstraints.FISH_MIN_REPRODUCTION_INTERVAL_DEFAULT,
                WatorConstraints.SHARK_MAX_AGE_DEFAULT,
                WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT,
                WatorConstraints.SHARK_ENERGY_LOSS_PER_STEP_DEFAULT,
                WatorConstraints.SHARK_ENERGY_GAIN_PER_FISH_DEFAULT,
                WatorConstraints.SHARK_MIN_REPRODUCTION_AGE_DEFAULT,
                WatorConstraints.SHARK_MIN_REPRODUCTION_ENERGY_DEFAULT,
                WatorConstraints.SHARK_MIN_REPRODUCTION_INTERVAL_DEFAULT
        );
    }

    static EtpetsConfig createEtpetsConfig() {
        return createEtpetsConfig(
                EtpetsConstraints.GRID_WIDTH_DEFAULT,
                EtpetsConstraints.GRID_HEIGHT_DEFAULT,
                EtpetsConstraints.ROCK_PERCENT_DEFAULT);
    }

    static EtpetsConfig createEtpetsConfig(int gridWidth, int gridHeight, double rockPercent) {
        return new EtpetsConfig(
                EtpetsConstraints.CELL_SHAPE_DEFAULT,
                EtpetsConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                gridWidth,
                gridHeight,
                EtpetsConstraints.CELL_EDGE_LENGTH_DEFAULT,
                EtpetsConstraints.CELL_DISPLAY_MODE_DEFAULT,
                SEED,
                rockPercent,
                EtpetsConstraints.WATER_PERCENT_DEFAULT,
                EtpetsConstraints.PLANT_PERCENT_DEFAULT,
                EtpetsConstraints.INSECT_PERCENT_DEFAULT,
                EtpetsConstraints.PET_COUNT_DEFAULT,
                EtpetsConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT,
                EtpetsConstraints.FERTILITY_AGE_DEFAULT,
                EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT
        );
    }

    static SnakeConfig createSnakeConfig() {
        return new SnakeConfig(
                SnakeConstraints.CELL_SHAPE_DEFAULT,
                SnakeConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                SnakeConstraints.GRID_WIDTH_DEFAULT,
                SnakeConstraints.GRID_HEIGHT_DEFAULT,
                SnakeConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SnakeConstraints.CELL_DISPLAY_MODE_DEFAULT,
                SEED,
                SnakeConstraints.VERTICAL_WALLS_DEFAULT,
                SnakeConstraints.FOOD_CELLS_DEFAULT,
                SnakeConstraints.SNAKES_DEFAULT,
                SnakeConstraints.INITIAL_PENDING_GROWTH_DEFAULT,
                SnakeConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                SnakeDeathMode.RESPAWN,
                SnakeConstraints.GROWTH_PER_FOOD_DEFAULT,
                SnakeConstraints.BASE_POINTS_PER_FOOD_DEFAULT,
                SnakeConstraints.SEGMENT_LENGTH_MULTIPLIER_DEFAULT
        );
    }

    static SugarConfig createSugarConfig() {
        return new SugarConfig(
                SugarConstraints.CELL_SHAPE_DEFAULT,
                SugarConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                SugarConstraints.GRID_WIDTH_DEFAULT,
                SugarConstraints.GRID_HEIGHT_DEFAULT,
                SugarConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SugarConstraints.CELL_DISPLAY_MODE_DEFAULT,
                SEED,
                SugarConstraints.AGENT_PERCENT_DEFAULT,
                SugarConstraints.SUGAR_PEAKS_DEFAULT,
                SugarConstraints.SUGAR_BAND_WIDTH_DEFAULT,
                SugarConstraints.MAX_SUGAR_AMOUNT_DEFAULT,
                SugarConstraints.AGENT_INITIAL_ENERGY_LOWER_DEFAULT,
                SugarConstraints.AGENT_INITIAL_ENERGY_UPPER_DEFAULT,
                SugarConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                SugarConstraints.DEATH_MODE_DEFAULT,
                SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT,
                SugarConstraints.AGENT_METABOLISM_RATE_LOWER_DEFAULT,
                SugarConstraints.AGENT_METABOLISM_RATE_UPPER_DEFAULT,
                SugarConstraints.AGENT_VISION_RANGE_LOWER_DEFAULT,
                SugarConstraints.AGENT_VISION_RANGE_UPPER_DEFAULT,
                SugarConstraints.AGENT_MAX_AGE_LOWER_DEFAULT,
                SugarConstraints.AGENT_MAX_AGE_UPPER_DEFAULT
        );
    }

}
