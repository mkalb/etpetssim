package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;

final class SugarLogicTestSupport {

    static final int INITIAL_ENERGY = 10;
    static final int METABOLISM_RATE = 2;
    static final int MAX_AGE = 50;

    private SugarLogicTestSupport() {
    }

    static SugarConfig createConfig(int agentVisionRange, int sugarRegenerationRate) {
        return createConfig(agentVisionRange, sugarRegenerationRate, SugarDeathMode.REPLACEMENT);
    }

    static SugarConfig createConfig(int agentVisionRange, int sugarRegenerationRate, SugarDeathMode deathMode) {
        return new SugarConfig(
                CellShape.SQUARE,
                GridEdgeBehavior.BLOCK_XY,
                8,
                8,
                SugarConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SugarConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0.0d,
                1,
                0,
                SugarConstraints.MIN_SUGAR_AMOUNT_DEFAULT,
                SugarConstraints.MAX_SUGAR_AMOUNT_DEFAULT,
                INITIAL_ENERGY,
                INITIAL_ENERGY,
                NeighborhoodMode.EDGES_ONLY,
                deathMode,
                sugarRegenerationRate,
                METABOLISM_RATE,
                METABOLISM_RATE,
                agentVisionRange,
                agentVisionRange,
                MAX_AGE,
                MAX_AGE
        );
    }

    static SugarConfig createConfigWithDefaultAgentRanges() {
        return new SugarConfig(
                CellShape.SQUARE,
                GridEdgeBehavior.BLOCK_XY,
                8,
                8,
                SugarConstraints.CELL_EDGE_LENGTH_DEFAULT,
                SugarConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0.0d,
                1,
                0,
                SugarConstraints.MIN_SUGAR_AMOUNT_DEFAULT,
                SugarConstraints.MAX_SUGAR_AMOUNT_DEFAULT,
                SugarConstraints.AGENT_INITIAL_ENERGY_LOWER_DEFAULT,
                SugarConstraints.AGENT_INITIAL_ENERGY_UPPER_DEFAULT,
                NeighborhoodMode.EDGES_ONLY,
                SugarDeathMode.REPLACEMENT,
                SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT,
                SugarConstraints.AGENT_METABOLISM_RATE_LOWER_DEFAULT,
                SugarConstraints.AGENT_METABOLISM_RATE_UPPER_DEFAULT,
                SugarConstraints.AGENT_VISION_RANGE_LOWER_DEFAULT,
                SugarConstraints.AGENT_VISION_RANGE_UPPER_DEFAULT,
                SugarConstraints.AGENT_MAX_AGE_LOWER_DEFAULT,
                SugarConstraints.AGENT_MAX_AGE_UPPER_DEFAULT
        );
    }

    static boolean hasAttributesWithinRanges(Agent agent, SugarConfig config) {
        return (agent.visionRange() >= config.agentVisionRangeLower())
                && (agent.visionRange() <= config.agentVisionRangeUpper())
                && (agent.metabolismRate() >= config.agentMetabolismRateLower())
                && (agent.metabolismRate() <= config.agentMetabolismRateUpper())
                && (agent.maxAge() >= config.agentMaxAgeLower())
                && (agent.maxAge() <= config.agentMaxAgeUpper())
                && (agent.currentEnergy() >= config.agentInitialEnergyLower())
                && (agent.currentEnergy() <= config.agentInitialEnergyUpper());
    }

    static Agent createAgent(SugarConfig config, int initialEnergy, int stepIndexOfSpawn) {
        return new Agent(config.agentVisionRangeLower(), config.agentMetabolismRateLower(), config.agentMaxAgeLower(),
                initialEnergy, stepIndexOfSpawn);
    }

    static SugarGridModel createGridModel(SugarConfig config) {
        GridStructure structure = config.createGridStructure();
        return new SugarGridModel(structure,
                new SparseGridModel<>(structure, NoResource.NO_RESOURCE),
                new SparseGridModel<>(structure, NoAgent.NO_AGENT));
    }

}
