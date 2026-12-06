package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.DefaultSimulationExecutor;
import de.mkalb.etpetssim.engine.executor.TimedSimulationExecutor;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.simulations.core.model.AbstractSimulationManager;
import de.mkalb.etpetssim.simulations.core.model.SimulationInitializationCancellation;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static de.mkalb.etpetssim.engine.support.WorkCheckpoints.isCancellationCheckpoint;

/**
 * Simulation manager of ET Pets.
 */
public final class EtpetsSimulationManager
        extends AbstractSimulationManager<EtpetsEntity, EtpetsGridModel, EtpetsConfig, EtpetsStatistics> {

    private final GridStructure structure;
    private final EtpetsStatistics statistics;
    private final TimedSimulationExecutor<EtpetsEntity, EtpetsGridModel> executor;

    public EtpetsSimulationManager(EtpetsConfig config) {
        this(config, SimulationInitializationCancellation.none());
    }

    public EtpetsSimulationManager(EtpetsConfig config, SimulationInitializationCancellation cancellation) {
        super(config, EtpetsStatistics.metrics());
        cancellation.checkCanceled();

        structure = config.createGridStructure();
        statistics = new EtpetsStatistics(structure);
        var random = new Random(config.seed());
        var model = new EtpetsGridModel(
                structure,
                new SparseGridModel<>(structure, TerrainConstant.GROUND),
                new SparseGridModel<>(structure, NoResource.NO_RESOURCE),
                new SparseGridModel<>(structure, NoAgent.NO_AGENT)
        );

        var idSequence = new EtpetsIdSequence(1);

        var runner = new EtpetsStepRunner(model, config, random, idSequence);
        var terminationCondition = new EtpetsTerminationCondition();
        executor = new TimedSimulationExecutor<>(new DefaultSimulationExecutor<>(runner, runner::model,
                terminationCondition, statistics));

        initializeTerrain(model, random, cancellation);
        initializeResources(model, random, cancellation);
        initializePets(model, random, idSequence, cancellation);
        cancellation.checkCanceled();
        initializeStatistics(model);
        recordInitialStatisticsSample();
    }

    private static int computePercentCount(int totalCells, double percent) {
        return Math.clamp(Math.round(totalCells * percent), 0, totalCells);
    }

    private static PetTraits createRandomTraits(Random random) {
        // The traits are drawn uniformly over their full ranges, in the order of the PetTraits components.
        int maxEnergy = random.nextInt(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX + 1);
        double movementCostModifier = random.nextDouble(EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX);
        int reproductionMinEnergy = random.nextInt(EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MAX + 1);
        int reproductionCooldown = random.nextInt(EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX + 1);
        return new PetTraits(maxEnergy, movementCostModifier, reproductionMinEnergy, reproductionCooldown);
    }

    @Override
    public GridStructure structure() {
        return structure;
    }

    @Override
    public EtpetsStatistics statistics() {
        return statistics;
    }

    @Override
    protected void updateStatistics() {
        statistics.setStepCount(executor.stepCount());
    }

    @Override
    protected TimedSimulationExecutor<EtpetsEntity, EtpetsGridModel> executor() {
        return executor;
    }

    private void initializeTerrain(EtpetsGridModel model,
                                   Random random,
                                   SimulationInitializationCancellation cancellation) {
        int totalCells = structure.cellCount();
        int rockCount = computePercentCount(totalCells, config().rockPercent());
        int waterCount = computePercentCount(totalCells, config().waterPercent());

        List<GridCoordinate> coordinates = structure.coordinatesList();
        Collections.shuffle(coordinates, random);

        int offset = 0;
        for (int i = 0; (i < rockCount) && ((offset + i) < coordinates.size()); i++) {
            if (isCancellationCheckpoint(i)) {
                cancellation.checkCanceled();
            }
            model.terrainModel().setEntity(coordinates.get(offset + i), TerrainConstant.ROCK);
        }
        offset += rockCount;
        for (int i = 0; (i < waterCount) && ((offset + i) < coordinates.size()); i++) {
            if (isCancellationCheckpoint(i)) {
                cancellation.checkCanceled();
            }
            model.terrainModel().setEntity(coordinates.get(offset + i), TerrainConstant.WATER);
        }
    }

    private void initializeResources(EtpetsGridModel model,
                                     Random random,
                                     SimulationInitializationCancellation cancellation) {
        int totalCells = structure.cellCount();
        int plantCount = computePercentCount(totalCells, config().plantPercent());
        int insectCount = computePercentCount(totalCells, config().insectPercent());

        List<GridCoordinate> available = traversableCoordinates(model, random, cancellation);
        int requestedResources = plantCount + insectCount;
        if (requestedResources > available.size()) {
            throw new IllegalArgumentException("Unable to place resources: requestedResources=" + requestedResources
                    + ", availableCells=" + available.size());
        }

        int plantRange = (EtpetsBalance.PLANT_MAX_AMOUNT_MAX - EtpetsBalance.PLANT_MAX_AMOUNT_MIN) + 1;
        int insectRange = (EtpetsBalance.INSECT_MAX_AMOUNT_MAX - EtpetsBalance.INSECT_MAX_AMOUNT_MIN) + 1;

        int offset = 0;
        for (int i = 0; (i < plantCount) && ((offset + i) < available.size()); i++) {
            if (isCancellationCheckpoint(i)) {
                cancellation.checkCanceled();
            }
            double maxAmount = EtpetsBalance.PLANT_MAX_AMOUNT_MIN + random.nextInt(plantRange);
            double regenerationPerStep = EtpetsBalance.PLANT_REGENERATION_PER_STEP_BASE
                    + random.nextDouble(-EtpetsBalance.PLANT_REGENERATION_PER_STEP_DELTA,
                    EtpetsBalance.PLANT_REGENERATION_PER_STEP_DELTA);
            model.resourceModel().setEntity(available.get(offset + i),
                    new Plant(maxAmount, maxAmount, regenerationPerStep));
        }
        offset += plantCount;
        for (int i = 0; (i < insectCount) && ((offset + i) < available.size()); i++) {
            if (isCancellationCheckpoint(i)) {
                cancellation.checkCanceled();
            }
            double maxAmount = EtpetsBalance.INSECT_MAX_AMOUNT_MIN + random.nextInt(insectRange);
            double regenerationPerStep = EtpetsBalance.INSECT_REGENERATION_PER_STEP_BASE
                    + random.nextDouble(-EtpetsBalance.INSECT_REGENERATION_PER_STEP_DELTA,
                    EtpetsBalance.INSECT_REGENERATION_PER_STEP_DELTA);
            model.resourceModel().setEntity(available.get(offset + i),
                    new Insect(maxAmount, maxAmount, regenerationPerStep));
        }
    }

    private void initializePets(EtpetsGridModel model,
                                Random random,
                                EtpetsIdSequence idSequence,
                                SimulationInitializationCancellation cancellation) {
        List<GridCoordinate> available = traversableCoordinates(model, random, cancellation);
        if (config().petCount() > available.size()) {
            throw new IllegalArgumentException("Unable to place pets: petCount=" + config().petCount()
                    + ", availableCells=" + available.size());
        }

        int initialAgeRange = (EtpetsBalance.PET_INITIAL_AGE_MAX - EtpetsBalance.PET_INITIAL_AGE_MIN) + 1;

        for (int i = 0; i < config().petCount(); i++) {
            PetTraits traits = createRandomTraits(random);
            int initialAge = EtpetsBalance.PET_INITIAL_AGE_MIN + random.nextInt(initialAgeRange);
            int stepIndexOfBirth = -1 - initialAge;

            int currentEnergy = traits.maxEnergy()
                    - random.nextInt(EtpetsBalance.PET_INITIAL_CURRENT_ENERGY_REDUCTION_DELTA + 1);

            // Initial pets have no parents and no reproduction cooldown.
            model.agentModel().setEntity(available.get(i), new Pet(
                    idSequence.next(),
                    null,
                    null,
                    stepIndexOfBirth,
                    currentEnergy,
                    EtpetsBalance.PET_REPRODUCTION_COOLDOWN_REMAINING_MIN,
                    traits
            ));
        }
    }

    private List<GridCoordinate> traversableCoordinates(EtpetsGridModel model,
                                                        Random random,
                                                        SimulationInitializationCancellation cancellation) {
        List<GridCoordinate> coordinates = structure.coordinatesList();
        List<GridCoordinate> available = new ArrayList<>();
        for (int index = 0; index < coordinates.size(); index++) {
            if (isCancellationCheckpoint(index)) {
                cancellation.checkCanceled();
            }
            GridCoordinate coordinate = coordinates.get(index);
            if (model.terrainModel().isDefaultEntity(coordinate)
                    && model.resourceModel().isDefaultEntity(coordinate)
                    && model.agentModel().isDefaultEntity(coordinate)) {
                available.add(coordinate);
            }
        }
        Collections.shuffle(available, random);
        return available;
    }

    private void initializeStatistics(EtpetsGridModel model) {
        int activePetCountInitial = Math.toIntExact(model.agentModel()
                .countEntities(entity -> (entity instanceof Pet pet) && !pet.isDead()));
        int eggCountInitial = Math.toIntExact(model.agentModel()
                .countEntities(entity -> entity instanceof PetEgg));
        statistics.initializeStartupCellCounts(activePetCountInitial, eggCountInitial);
    }

}
