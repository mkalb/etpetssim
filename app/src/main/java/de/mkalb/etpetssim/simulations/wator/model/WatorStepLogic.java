package de.mkalb.etpetssim.simulations.wator.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.AgentStepLogic;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.simulations.wator.model.entity.CreatureBase;
import de.mkalb.etpetssim.simulations.wator.model.entity.CreatureFactory;
import de.mkalb.etpetssim.simulations.wator.model.entity.Fish;
import de.mkalb.etpetssim.simulations.wator.model.entity.Shark;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

/**
 * Agent step logic of Wa-Tor for fish and sharks.
 */
public final class WatorStepLogic implements AgentStepLogic<WatorEntity, WatorStatistics> {

    private final GridStructure structure;
    private final WatorConfig config;
    private final Random random;
    private final CreatureFactory creatureFactory;

    public WatorStepLogic(GridStructure structure, WatorConfig config, Random random,
                          CreatureFactory creatureFactory) {
        this.structure = structure;
        this.config = config;
        this.random = random;
        this.creatureFactory = creatureFactory;
    }

    private static boolean hasReproductionIntervalPassed(CreatureBase creature, int stepIndex, int minInterval) {
        OptionalInt stepIndexOfLastReproduction = creature.stepIndexOfLastReproduction();
        return stepIndexOfLastReproduction.isEmpty()
                || ((stepIndex - stepIndexOfLastReproduction.getAsInt()) >= minInterval);
    }

    @SuppressWarnings("ObjectEquality")
    @Override
    public void performAgentStep(GridCell<WatorEntity> agentCell, WritableGridModel<WatorEntity> model, int stepIndex,
                                 WatorStatistics statistics) {
        WatorEntity entity = agentCell.entity();

        // Check if the creature is still at its original coordinate. A fish could have been eaten by a shark.
        if (model.getEntity(agentCell.coordinate()) != entity) {
            return;
        }

        List<GridCell<WatorEntity>> fishCells = new ArrayList<>();
        List<GridCell<WatorEntity>> waterCells = new ArrayList<>();

        for (var result : CellNeighborhoods.neighborEdgeBehaviorResults(agentCell.coordinate(),
                config.neighborhoodMode(), structure)) {
            if (result.action().isWithinGrid()) {
                WatorEntity neighborEntity = model.getEntity(result.mapped());
                if (neighborEntity.isFish()) {
                    fishCells.add(new GridCell<>(result.mapped(), neighborEntity));
                } else if (neighborEntity.isWater()) {
                    waterCells.add(new GridCell<>(result.mapped(), neighborEntity));
                }
            }
        }

        if (entity instanceof Fish fish) {
            performFishStep(agentCell, model, stepIndex, statistics, fish, waterCells);
        } else if (entity instanceof Shark shark) {
            performSharkStep(agentCell, model, stepIndex, statistics, shark, fishCells, waterCells);
        }
    }

    private void performFishStep(GridCell<WatorEntity> agentCell, WritableGridModel<WatorEntity> model, int stepIndex,
                                 WatorStatistics statistics,
                                 Fish fish, List<GridCell<WatorEntity>> waterCells) {
        GridCoordinate fishOriginalCoordinate = agentCell.coordinate();
        GridCoordinate fishNewCoordinate = fishOriginalCoordinate;

        // Move fish, if possible
        if (!waterCells.isEmpty()) {
            GridCell<WatorEntity> waterCell = pickRandomCell(waterCells);
            model.setSwappedEntities(agentCell, waterCell);
            fishNewCoordinate = waterCell.coordinate();

            // Reproduce, if conditions are met
            if ((fish.ageAtStepIndex(stepIndex) >= config.fishMinReproductionAge())
                    && hasReproductionIntervalPassed(fish, stepIndex, config.fishMinReproductionInterval())) {
                Fish childFish = creatureFactory.createFish(stepIndex);
                statistics.adjustFishCells(1);
                fish.reproduce(childFish);
                model.setEntity(fishOriginalCoordinate, childFish);
            }
        }

        // Remove fish if it is too old
        if (fish.ageAtStepIndex(stepIndex) >= config.fishMaxAge()) {
            model.setEntityToDefault(fishNewCoordinate);
            statistics.adjustFishCells(-1);
        }
    }

    private void performSharkStep(GridCell<WatorEntity> agentCell, WritableGridModel<WatorEntity> model, int stepIndex,
                                  WatorStatistics statistics,
                                  Shark shark, List<GridCell<WatorEntity>> fishCells,
                                  List<GridCell<WatorEntity>> waterCells) {
        GridCoordinate sharkOriginalCoordinate = agentCell.coordinate();
        GridCoordinate sharkNewCoordinate = sharkOriginalCoordinate;

        // Reduce energy
        shark.adjustEnergy(-config.sharkEnergyLossPerStep());

        if (!fishCells.isEmpty()) {
            GridCell<WatorEntity> fishCell = pickRandomCell(fishCells);
            model.setEntity(fishCell.coordinate(), shark);
            model.setEntityToDefault(sharkOriginalCoordinate);
            sharkNewCoordinate = fishCell.coordinate();
            shark.adjustEnergy(config.sharkEnergyGainPerFish());
            statistics.adjustFishCells(-1);
            statistics.adjustCumulativeFishEatenCount(1);
        } else if (!waterCells.isEmpty()) {
            GridCell<WatorEntity> waterCell = pickRandomCell(waterCells);
            model.setSwappedEntities(agentCell, waterCell);
            sharkNewCoordinate = waterCell.coordinate();
        }
        // Reproduce, if conditions are met
        if (!sharkOriginalCoordinate.equals(sharkNewCoordinate)
                && (shark.ageAtStepIndex(stepIndex) >= config.sharkMinReproductionAge())
                && (shark.currentEnergy() >= config.sharkMinReproductionEnergy())
                && hasReproductionIntervalPassed(shark, stepIndex, config.sharkMinReproductionInterval())) {
            Shark childShark = creatureFactory.createShark(stepIndex, config.sharkBirthEnergy());
            statistics.adjustSharkCells(1);
            shark.reproduce(childShark);
            model.setEntity(sharkOriginalCoordinate, childShark);
        }
        // Remove shark if it is too old or has no energy left
        if ((shark.ageAtStepIndex(stepIndex) >= config.sharkMaxAge()) || (shark.currentEnergy() <= 0)) {
            model.setEntityToDefault(sharkNewCoordinate);
            statistics.adjustSharkCells(-1);
        }
    }

    private GridCell<WatorEntity> pickRandomCell(List<GridCell<WatorEntity>> cells) {
        return cells.get(random.nextInt(cells.size()));
    }

}
