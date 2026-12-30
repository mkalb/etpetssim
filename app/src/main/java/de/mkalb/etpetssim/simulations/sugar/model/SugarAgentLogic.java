package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborWithEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.engine.support.AgentOrderingStrategies;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Agent phase of a Sugarscape step: the movement, harvest, metabolism, death, and replacement of the agents.
 */
public final class SugarAgentLogic {

    private static final int DISTANCE_OWN_CELL = 0;
    // Fast-path limit for random spawn sampling; a guaranteed linear scan follows if this is exhausted.
    private static final int MAX_RANDOM_SPAWN_ATTEMPTS = 20;

    private SugarAgentLogic() {
    }

    /**
     * Applies the agent phase of one step to the grid model (rules M and R of Epstein and Axtell).
     *
     * <p>The agents act in random order. Each agent looks in its edge neighbor directions up to its vision range;
     * occupied cells do not block its vision, but they are no targets. Among its own cell and the free cells it sees,
     * it chooses the one with the most sugar, the nearest one on a tie, and a random one among equally near ones. It
     * moves directly to the chosen cell, harvests all its sugar, and consumes energy by its metabolism. An agent that
     * runs out of energy dies. With {@link SugarDeathMode#REPLACEMENT}, an agent also dies at its maximum age, and
     * after all agents have acted, a new agent spawns on a random free cell for each dead agent. With
     * {@link SugarDeathMode#PERMADEATH}, agents do not die of old age and are not replaced.
     *
     * @param gridModel  the grid model whose agents and sugar are updated
     * @param config     the configuration with the agent parameters
     * @param random     the random source for the agent order, the ties, and the spawn cells
     * @param stepIndex  the index of the current step
     * @param statistics the statistics to update with the deaths by starvation and by old age
     */
    public static void apply(SugarGridModel gridModel,
                             SugarConfig config,
                             Random random,
                             int stepIndex,
                             SugarStatistics statistics) {
        WritableGridModel<AgentEntity> agentModel = gridModel.agentModel();
        WritableGridModel<ResourceEntity> resourceModel = gridModel.resourceModel();
        GridStructure structure = gridModel.structure();
        List<CompassDirection> directions = CellNeighborhoods.directionRing(config.neighborhoodMode(),
                structure.cellShape());
        // With permadeath, agents do not die of old age and are not replaced.
        boolean replacement = config.deathMode() == SugarDeathMode.REPLACEMENT;

        List<GridCell<AgentEntity>> agentCells = agentModel.nonDefaultCells();
        // Sorted first, so that the shuffle of a seed does not depend on the order of the sparse grid model
        agentCells.sort(AgentOrderingStrategies.byPosition());
        Collections.shuffle(agentCells, random);
        int diedAgents = 0;
        for (GridCell<AgentEntity> agentCell : agentCells) {
            if (agentCell.entity() instanceof Agent agent) {
                GridCoordinate originalCoordinate = agentCell.coordinate();
                GridCoordinate targetCoordinate = chooseTarget(originalCoordinate, agent.visionRange(),
                        directions, config, structure, agentModel, resourceModel, random);
                if (!targetCoordinate.equals(originalCoordinate)) {
                    agentModel.setEntityToDefault(originalCoordinate);
                    agentModel.setEntity(targetCoordinate, agent);
                }

                if (resourceModel.getEntity(targetCoordinate) instanceof Sugar sugar) {
                    int harvestedSugar = sugar.currentAmount();
                    agent.adjustEnergy(harvestedSugar);
                    sugar.adjustAmount(-harvestedSugar);
                }

                agent.adjustEnergy(-agent.metabolismRate());
                if (agent.currentEnergy() <= 0) {
                    agentModel.setEntityToDefault(targetCoordinate);
                    statistics.adjustCumulativeStarvationDeathCount(1);
                    diedAgents++;
                } else if (replacement && hasReachedMaxAge(agent, stepIndex)) {
                    agentModel.setEntityToDefault(targetCoordinate);
                    statistics.adjustCumulativeAgeDeathCount(1);
                    diedAgents++;
                }
            }
        }
        if (!replacement) {
            return;
        }
        for (int i = 0; i < diedAgents; i++) {
            findRandomFreeCell(structure, random, agentModel).ifPresent(
                    spawnCoordinate -> agentModel.setEntity(spawnCoordinate, createAgent(config, random, stepIndex)));
        }
    }

    /**
     * Creates an agent whose attributes are drawn uniformly from the intervals of the configuration.
     *
     * <p>The random draws are made in a fixed order: vision range, metabolism rate, maximum age, and initial energy.
     * Each attribute is drawn also if its lower and upper value are equal, so that the random sequence of a seed does
     * not depend on the intervals. The start age of an initial agent is not drawn here, but afterward by
     * {@link SugarSimulationManager}, because it depends on the maximum age.
     *
     * @param config           the configuration with the intervals of the agent attributes
     * @param random           the random source for the attributes
     * @param stepIndexOfSpawn the index of the step in which the agent spawns, {@code -1} for an agent that starts the
     *                         simulation with age 0
     * @return a new agent
     */
    static Agent createAgent(SugarConfig config, Random random, int stepIndexOfSpawn) {
        int visionRange = random.nextInt(config.agentVisionRangeLower(), config.agentVisionRangeUpper() + 1);
        int metabolismRate = random.nextInt(config.agentMetabolismRateLower(), config.agentMetabolismRateUpper() + 1);
        int maxAge = random.nextInt(config.agentMaxAgeLower(), config.agentMaxAgeUpper() + 1);
        int initialEnergy = random.nextInt(config.agentInitialEnergyLower(), config.agentInitialEnergyUpper() + 1);
        return new Agent(visionRange, metabolismRate, maxAge, initialEnergy, stepIndexOfSpawn);
    }

    private static boolean hasReachedMaxAge(Agent agent, int stepIndex) {
        return agent.ageAtStepIndex(stepIndex) >= agent.maxAge();
    }

    private static GridCoordinate chooseTarget(GridCoordinate originalCoordinate,
                                               int visionRange,
                                               List<CompassDirection> directions,
                                               SugarConfig config,
                                               GridStructure structure,
                                               ReadableGridModel<AgentEntity> agentModel,
                                               ReadableGridModel<ResourceEntity> resourceModel,
                                               Random random) {
        // The own cell is the only candidate at distance 0, so the agent stays on a tie with it.
        List<GridCoordinate> bestCoordinates = new ArrayList<>();
        bestCoordinates.add(originalCoordinate);
        int bestSugarAmount = sugarAmountAtCoordinate(originalCoordinate, resourceModel);
        int bestDistance = DISTANCE_OWN_CELL;

        for (CompassDirection direction : directions) {
            GridCoordinate coordinate = originalCoordinate;
            for (int distance = DISTANCE_OWN_CELL + 1; distance <= visionRange; distance++) {
                Optional<CellNeighborWithEdgeBehavior> neighbor = findReachableNeighbor(coordinate, direction, config,
                        structure);
                if (neighbor.isEmpty()) {
                    break;
                }
                coordinate = neighbor.get().mappedNeighborCoordinate();
                // Occupied cells do not block the vision; they are only excluded as targets.
                if (!agentModel.isDefaultEntity(coordinate)) {
                    continue;
                }
                int sugarAmount = sugarAmountAtCoordinate(coordinate, resourceModel);
                if ((sugarAmount > bestSugarAmount)
                        || ((sugarAmount == bestSugarAmount) && (distance < bestDistance))) {
                    bestCoordinates.clear();
                    bestCoordinates.add(coordinate);
                    bestSugarAmount = sugarAmount;
                    bestDistance = distance;
                } else if ((sugarAmount == bestSugarAmount) && (distance == bestDistance)
                        && !bestCoordinates.contains(coordinate)) {
                    // On a small wrapped grid, two directions can reach the same cell.
                    bestCoordinates.add(coordinate);
                }
            }
        }

        // Without a tie, no random number is drawn.
        if (bestCoordinates.size() == 1) {
            return bestCoordinates.getFirst();
        }
        return bestCoordinates.get(random.nextInt(bestCoordinates.size()));
    }

    private static Optional<CellNeighborWithEdgeBehavior> findReachableNeighbor(GridCoordinate coordinate,
                                                                                CompassDirection direction,
                                                                                SugarConfig config,
                                                                                GridStructure structure) {
        return CellNeighborhoods.cellNeighborWithEdgeBehavior(coordinate, config.neighborhoodMode(), structure,
                        direction)
                .filter(neighbor -> neighbor.edgeBehaviorAction().isWithinGrid());
    }

    private static int sugarAmountAtCoordinate(GridCoordinate coordinate,
                                               ReadableGridModel<ResourceEntity> resourceModel) {
        if (resourceModel.getEntity(coordinate) instanceof Sugar sugar) {
            return sugar.currentAmount();
        }
        return 0;
    }

    private static Optional<GridCoordinate> findRandomFreeCell(GridStructure structure,
                                                               Random random,
                                                               ReadableGridModel<AgentEntity> agentModel) {
        int width = structure.size().width();
        int height = structure.size().height();

        // Fast path: random sampling works well when the grid is sparsely populated.
        for (int i = 0; i < MAX_RANDOM_SPAWN_ATTEMPTS; i++) {
            GridCoordinate candidate = new GridCoordinate(random.nextInt(width), random.nextInt(height));
            if (agentModel.isDefaultEntity(candidate)) {
                return Optional.of(candidate);
            }
        }

        // Fallback: linear scan from a random offset guarantees a free cell is found if one exists.
        // This handles dense grids where random sampling would likely miss the few remaining free cells.
        int startX = random.nextInt(width);
        int startY = random.nextInt(height);
        for (int dy = 0; dy < height; dy++) {
            for (int dx = 0; dx < width; dx++) {
                GridCoordinate candidate = new GridCoordinate((startX + dx) % width, (startY + dy) % height);
                if (agentModel.isDefaultEntity(candidate)) {
                    return Optional.of(candidate);
                }
            }
        }

        return Optional.empty(); // Grid is completely full.
    }

}
