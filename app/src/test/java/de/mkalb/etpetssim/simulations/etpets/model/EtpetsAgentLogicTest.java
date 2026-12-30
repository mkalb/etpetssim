package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.EdgeBehaviorResult;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetActionType;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Trail;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createConfig;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createGridModel;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createHexagonGridModel;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createPet;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createTraits;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class EtpetsAgentLogicTest {

    private static final GridCoordinate PET_COORDINATE = new GridCoordinate(3, 3);
    private static final int STEP_INDEX = 10;
    private static final int NEXT_ID = 100;
    private static final int FERTILE_AGE = 500;
    private static final int OLD_AGE = 7_000;
    private static final int RUN_COUNT = 50;
    private static final int BIRTH_ENERGY = Math.toIntExact(
            Math.round(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX * EtpetsBalance.PET_CURRENT_ENERGY_BIRTH_FACTOR));
    private static final long SEED = 42L;
    private static final double MEAN_TOLERANCE = 0.02d;

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
    }

    private static EtpetsStatistics apply(EtpetsGridModel model, int activePetCells, int eggCells) {
        return apply(model, createConfig(), activePetCells, eggCells, new Random(1L));
    }

    private static EtpetsStatistics apply(EtpetsGridModel model, EtpetsConfig config, int activePetCells,
                                          int eggCells, Random random) {
        EtpetsStatistics statistics = new EtpetsStatistics(model.structure());
        statistics.initializeStartupCellCounts(activePetCells, eggCells);
        EtpetsAgentLogic.apply(model, config, random, new EtpetsIdSequence(NEXT_ID), STEP_INDEX, statistics);
        return statistics;
    }

    private static GridCoordinate computePartnerCoordinate(GridStructure structure) {
        return computeNeighbors(structure, PET_COORDINATE).first();
    }

    private static GridCoordinate placeFertilePair(EtpetsGridModel model) {
        GridStructure structure = model.structure();
        GridCoordinate partnerCoordinate = computePartnerCoordinate(structure);
        GridCoordinate eggCoordinate = computeCommonNeighbors(structure, PET_COORDINATE, partnerCoordinate).first();
        fillRockExcept(model, List.of(PET_COORDINATE, partnerCoordinate, eggCoordinate));
        model.agentModel().setEntity(PET_COORDINATE, createFertilePet(1));
        model.agentModel().setEntity(partnerCoordinate, createFertilePet(2));
        return eggCoordinate;
    }

    private static void placePetNextToResource(EtpetsGridModel model, Pet pet, ResourceEntity resource) {
        GridCoordinate resourceCoordinate = new GridCoordinate(4, 3);
        fillRockExcept(model, List.of(PET_COORDINATE, resourceCoordinate));
        model.agentModel().setEntity(PET_COORDINATE, pet);
        model.resourceModel().setEntity(resourceCoordinate, resource);
    }

    private static Insect createFullInsect() {
        return new Insect(
                EtpetsBalance.INSECT_MAX_AMOUNT_MAX,
                EtpetsBalance.INSECT_MAX_AMOUNT_MAX,
                EtpetsBalance.INSECT_REGENERATION_PER_STEP_BASE);
    }

    private static Plant createFullPlant() {
        return new Plant(
                EtpetsBalance.PLANT_MAX_AMOUNT_MAX,
                EtpetsBalance.PLANT_MAX_AMOUNT_MAX,
                EtpetsBalance.PLANT_REGENERATION_PER_STEP_BASE);
    }

    private static SortedSet<GridCoordinate> computeNeighbors(GridStructure structure, GridCoordinate coordinate) {
        SortedSet<GridCoordinate> neighbors = new TreeSet<>();
        for (EdgeBehaviorResult result : CellNeighborhoods.neighborEdgeBehaviorResults(coordinate,
                NeighborhoodMode.EDGES_ONLY, structure)) {
            if (result.action().isWithinGrid()) {
                neighbors.add(result.mapped());
            }
        }
        return neighbors;
    }

    private static SortedSet<GridCoordinate> computeCommonNeighbors(GridStructure structure,
                                                                    GridCoordinate first,
                                                                    GridCoordinate second) {
        SortedSet<GridCoordinate> commonNeighbors = computeNeighbors(structure, first);
        commonNeighbors.retainAll(computeNeighbors(structure, second));
        return commonNeighbors;
    }

    private static void fillRockExcept(EtpetsGridModel model, Collection<GridCoordinate> freeCoordinates) {
        for (GridCoordinate coordinate : model.structure().coordinatesList()) {
            if (!freeCoordinates.contains(coordinate)) {
                model.terrainModel().setEntity(coordinate, TerrainConstant.ROCK);
            }
        }
    }

    private static int countChildrenWithParentTraits(EtpetsConfig config) {
        Random seeds = new Random(SEED);
        int count = 0;
        for (int run = 0; run < RUN_COUNT; run++) {
            EtpetsGridModel model = createHexagonGridModel();
            GridCoordinate eggCoordinate = placeFertilePair(model);
            apply(model, config, 2, 0, new Random(seeds.nextLong()));
            PetEgg egg = (PetEgg) model.agentModel().getEntity(eggCoordinate);
            if (createTraits().equals(egg.petGenome().traits())) {
                count++;
            }
        }
        return count;
    }

    private static int countWaitingOldPets(EtpetsConfig config) {
        Random seeds = new Random(SEED);
        int count = 0;
        for (int run = 0; run < RUN_COUNT; run++) {
            EtpetsGridModel model = createGridModel();
            fillRockExcept(model, List.of(PET_COORDINATE, new GridCoordinate(4, 3)));
            Pet pet = createPet(STEP_INDEX - OLD_AGE, EtpetsBalance.PET_CURRENT_ENERGY_MAX);
            model.agentModel().setEntity(PET_COORDINATE, pet);
            apply(model, config, 1, 0, new Random(seeds.nextLong()));
            if ((pet.lastAction() != null) && (pet.lastAction().type() == PetActionType.WAIT)) {
                count++;
            }
        }
        return count;
    }

    private static Pet createFertilePet(int id) {
        return createPet(id, STEP_INDEX - FERTILE_AGE, EtpetsBalance.PET_CURRENT_ENERGY_MAX);
    }

    @Test
    void testApplyHatchesEggWhenIncubationEnds() {
        EtpetsGridModel model = createGridModel();
        model.agentModel().setEntity(PET_COORDINATE, new PetEgg(1, 2, 3, new PetGenome(createTraits()), 0,
                EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN));

        EtpetsStatistics statistics = apply(model, 0, 1);

        assertAll(
                () -> assertInstanceOf(Pet.class, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertEquals(1, model.agentModel().getEntity(PET_COORDINATE).id()),
                () -> assertEquals(BIRTH_ENERGY,
                        ((Pet) model.agentModel().getEntity(PET_COORDINATE)).currentEnergy()),
                () -> assertInstanceOf(Trail.class, model.terrainModel().getEntity(PET_COORDINATE)),
                () -> assertEquals(1, statistics.activePetCells()),
                () -> assertEquals(0, statistics.eggCells())
        );
    }

    @Test
    void testApplyKeepsIncubatingEgg() {
        EtpetsGridModel model = createGridModel();
        PetEgg egg = new PetEgg(1, 2, 3, new PetGenome(createTraits()), 0,
                EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN + 2);
        model.agentModel().setEntity(PET_COORDINATE, egg);

        EtpetsStatistics statistics = apply(model, 0, 1);

        assertAll(
                () -> assertSame(egg, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertEquals(EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN + 1, egg.incubationRemaining()),
                () -> assertEquals(1, statistics.eggCells())
        );
    }

    @Test
    void testApplyMarksPetWithoutEnergyAsDead() {
        EtpetsGridModel model = createGridModel();
        Pet pet = createPet(STEP_INDEX - 1, EtpetsBalance.PET_CURRENT_ENERGY_MIN);
        model.agentModel().setEntity(PET_COORDINATE, pet);

        EtpetsStatistics statistics = apply(model, 1, 0);

        assertAll(
                () -> assertTrue(pet.isDead()),
                () -> assertSame(pet, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertEquals(0, statistics.activePetCells()),
                () -> assertEquals(1, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testApplyRemovesPetThatDiedInPreviousStep() {
        EtpetsGridModel model = createGridModel();
        Pet pet = createPet(STEP_INDEX - 1, EtpetsBalance.PET_CURRENT_ENERGY_MAX);
        pet.die();
        model.agentModel().setEntity(PET_COORDINATE, pet);

        EtpetsStatistics statistics = apply(model, 0, 0);

        assertAll(
                () -> assertSame(NoAgent.NO_AGENT, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertEquals(0, statistics.activePetCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount())
        );
    }

    @Test
    void testApplyLetsPetEatAdjacentResource() {
        EtpetsGridModel model = createGridModel();
        int currentEnergy = 20;
        Pet pet = createPet(STEP_INDEX - 1, currentEnergy);
        Insect insect = createFullInsect();
        placePetNextToResource(model, pet, insect);

        apply(model, 1, 0);

        assertAll(
                () -> assertSame(pet, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertEquals((currentEnergy - EtpetsBalance.PET_STEP_ENERGY_LOSS)
                        + EtpetsBalance.INSECT_ENERGY_GAIN_PER_ACT, pet.currentEnergy()),
                () -> assertTrue(insect.currentAmount() < EtpetsBalance.INSECT_MAX_AMOUNT_MAX),
                () -> assertInstanceOf(Trail.class, model.terrainModel().getEntity(PET_COORDINATE))
        );
    }

    @Test
    void testApplyCountsBiteForEatenResourceType() {
        EtpetsGridModel plantModel = createGridModel();
        Pet plantEater = createPet(STEP_INDEX - 1, 20);
        placePetNextToResource(plantModel, plantEater, createFullPlant());
        EtpetsGridModel insectModel = createGridModel();
        Pet insectEater = createPet(STEP_INDEX - 1, 20);
        placePetNextToResource(insectModel, insectEater, createFullInsect());

        apply(plantModel, 1, 0);
        apply(insectModel, 1, 0);

        assertAll(
                () -> assertEquals(1, plantEater.plantBiteCount()),
                () -> assertEquals(0, plantEater.insectBiteCount()),
                () -> assertEquals(0, insectEater.plantBiteCount()),
                () -> assertEquals(1, insectEater.insectBiteCount())
        );
    }

    @Test
    void testApplyLetsPetMoveToOnlyFreeNeighbor() {
        EtpetsGridModel model = createGridModel();
        Pet pet = createPet(STEP_INDEX - 1, EtpetsBalance.PET_CURRENT_ENERGY_MAX);
        model.agentModel().setEntity(PET_COORDINATE, pet);
        GridCoordinate freeCoordinate = new GridCoordinate(4, 3);
        for (GridCoordinate rockCoordinate : List.of(new GridCoordinate(3, 2), new GridCoordinate(3, 4),
                new GridCoordinate(2, 3))) {
            model.terrainModel().setEntity(rockCoordinate, TerrainConstant.ROCK);
        }

        apply(model, 1, 0);

        assertAll(
                () -> assertSame(NoAgent.NO_AGENT, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertSame(pet, model.agentModel().getEntity(freeCoordinate)),
                () -> assertInstanceOf(Trail.class, model.terrainModel().getEntity(freeCoordinate))
        );
    }

    @Test
    void testApplyUpdatesBothParentsWhenLayingEgg() {
        EtpetsGridModel model = createHexagonGridModel();
        GridCoordinate eggCoordinate = placeFertilePair(model);
        Pet pet = (Pet) model.agentModel().getEntity(PET_COORDINATE);
        Pet partner = (Pet) model.agentModel().getEntity(computePartnerCoordinate(model.structure()));
        int partnerShare = BIRTH_ENERGY / 2;

        EtpetsStatistics statistics = apply(model, 2, 0);

        PetEgg egg = assertInstanceOf(PetEgg.class, model.agentModel().getEntity(eggCoordinate));
        assertAll(
                () -> assertEquals(NEXT_ID, egg.id()),
                () -> assertEquals(1, egg.parentAId()),
                () -> assertEquals(2, egg.parentBId()),
                () -> assertEquals(1, statistics.eggCells()),
                () -> assertEquals(1, pet.childCount()),
                () -> assertEquals(1, partner.childCount()),
                () -> assertEquals(EtpetsBalance.PET_CURRENT_ENERGY_MAX - EtpetsBalance.PET_STEP_ENERGY_LOSS
                        - (BIRTH_ENERGY - partnerShare), pet.currentEnergy()),
                // The partner cannot move afterwards and waits, which costs no energy.
                () -> assertEquals(EtpetsBalance.PET_CURRENT_ENERGY_MAX - partnerShare
                        - EtpetsBalance.PET_STEP_ENERGY_LOSS, partner.currentEnergy())
        );
    }

    @Test
    void testApplyLetsBothParentsWaitReproductionInterval() {
        EtpetsGridModel model = createHexagonGridModel();
        placeFertilePair(model);
        Pet pet = (Pet) model.agentModel().getEntity(PET_COORDINATE);
        Pet partner = (Pet) model.agentModel().getEntity(computePartnerCoordinate(model.structure()));
        int nextStepIndex = STEP_INDEX + EtpetsLogicTestSupport.REPRODUCTION_COOLDOWN;

        EtpetsStatistics statistics = apply(model, 2, 0);

        // The partner acts after the pet in the same step and must not gain a step.
        assertAll(
                () -> assertEquals(1, statistics.eggCells()),
                () -> assertFalse(pet.isReproductionEligibleByState(nextStepIndex - 1, FERTILE_AGE)),
                () -> assertFalse(partner.isReproductionEligibleByState(nextStepIndex - 1, FERTILE_AGE)),
                () -> assertTrue(pet.isReproductionEligibleByState(nextStepIndex, FERTILE_AGE)),
                () -> assertTrue(partner.isReproductionEligibleByState(nextStepIndex, FERTILE_AGE))
        );
    }

    @Test
    void testApplyPlacesEggOnTrail() {
        EtpetsGridModel model = createHexagonGridModel();
        GridCoordinate eggCoordinate = placeFertilePair(model);
        Trail trail = new Trail(EtpetsBalance.TRAIL_INTENSITY_MAX);
        model.terrainModel().setEntity(eggCoordinate, trail);

        apply(model, 2, 0);

        assertAll(
                () -> assertInstanceOf(PetEgg.class, model.agentModel().getEntity(eggCoordinate)),
                () -> assertSame(trail, model.terrainModel().getEntity(eggCoordinate))
        );
    }

    @Test
    void testApplyPlacesEggOnRandomCommonNeighbor() {
        GridStructure structure = createHexagonGridModel().structure();
        GridCoordinate partnerCoordinate = computeNeighbors(structure, PET_COORDINATE).first();
        SortedSet<GridCoordinate> commonNeighbors =
                computeCommonNeighbors(structure, PET_COORDINATE, partnerCoordinate);
        List<GridCoordinate> freeCoordinates = new ArrayList<>(commonNeighbors);
        freeCoordinates.add(PET_COORDINATE);
        freeCoordinates.add(partnerCoordinate);

        Set<GridCoordinate> eggCoordinates = new TreeSet<>();
        Random seeds = new Random(SEED);
        for (int run = 0; run < 20; run++) {
            EtpetsGridModel model = createHexagonGridModel();
            fillRockExcept(model, freeCoordinates);
            model.agentModel().setEntity(PET_COORDINATE, createFertilePet(1));
            model.agentModel().setEntity(partnerCoordinate, createFertilePet(2));

            apply(model, createConfig(), 2, 0, new Random(seeds.nextLong()));

            for (GridCoordinate coordinate : commonNeighbors) {
                if (model.agentModel().getEntity(coordinate) instanceof PetEgg) {
                    eggCoordinates.add(coordinate);
                }
            }
        }

        assertAll(
                () -> assertEquals(2, commonNeighbors.size()),
                () -> assertEquals(commonNeighbors, eggCoordinates)
        );
    }

    @Test
    void testApplyUsesFertilityAgeOfConfig() {
        EtpetsGridModel youngModel = createHexagonGridModel();
        placeFertilePair(youngModel);
        EtpetsGridModel fertileModel = createHexagonGridModel();
        placeFertilePair(fertileModel);
        double mutationChance = EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT;
        int agingEffectsAge = EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT;

        EtpetsStatistics youngStatistics = apply(youngModel,
                createConfig(mutationChance, FERTILE_AGE + 1, agingEffectsAge), 2, 0, new Random(SEED));
        EtpetsStatistics fertileStatistics = apply(fertileModel,
                createConfig(mutationChance, FERTILE_AGE, agingEffectsAge), 2, 0, new Random(SEED));

        assertAll(
                () -> assertEquals(0, youngStatistics.eggCells()),
                () -> assertEquals(1, fertileStatistics.eggCells())
        );
    }

    @Test
    void testApplyUsesMutationChanceOfConfig() {
        int fertilityAge = EtpetsConstraints.FERTILITY_AGE_DEFAULT;
        int agingEffectsAge = EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT;
        EtpetsConfig withoutMutation = createConfig(EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_MIN, fertilityAge,
                agingEffectsAge);
        EtpetsConfig withMutation = createConfig(EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_MAX, fertilityAge,
                agingEffectsAge);

        int unmutatedWithoutMutation = countChildrenWithParentTraits(withoutMutation);
        int unmutatedWithMutation = countChildrenWithParentTraits(withMutation);

        assertAll(
                () -> assertEquals(RUN_COUNT, unmutatedWithoutMutation),
                () -> assertTrue(unmutatedWithMutation < RUN_COUNT)
        );
    }

    @Test
    void testApplyUsesAgingEffectsAgeOfConfig() {
        int fertilityAge = EtpetsConstraints.FERTILITY_AGE_DEFAULT;
        double mutationChance = EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT;
        EtpetsConfig aging = createConfig(mutationChance, fertilityAge, EtpetsConstraints.AGING_EFFECTS_AGE_MIN);
        EtpetsConfig notAging = createConfig(mutationChance, fertilityAge, EtpetsConstraints.AGING_EFFECTS_AGE_MAX);

        int waitingWithAging = countWaitingOldPets(aging);
        int waitingWithoutAging = countWaitingOldPets(notAging);

        assertAll(
                () -> assertTrue(waitingWithAging > 0),
                () -> assertEquals(0, waitingWithoutAging)
        );
    }

    @Test
    void testComputeMovementCostReturnsWholeModifierWithoutRandomDraw() {
        Random random = new Random(SEED);

        int movementCost = EtpetsAgentLogic.computeMovementCost(1.0d, random);

        assertAll(
                () -> assertEquals(1, movementCost),
                () -> assertEquals(new Random(SEED).nextLong(), random.nextLong())
        );
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    @ParameterizedTest
    @ValueSource(doubles = {0.5d, 0.75d, 1.3d, 1.5d})
    void testComputeMovementCostRoundsAtRandomWithModifierAsExpectedValue(double movementCostModifier) {
        Random random = new Random(SEED);
        int integerPart = (int) Math.floor(movementCostModifier);
        int drawCount = 20_000;
        Set<Integer> movementCosts = new TreeSet<>();
        long costSum = 0L;
        for (int i = 0; i < drawCount; i++) {
            int movementCost = EtpetsAgentLogic.computeMovementCost(movementCostModifier, random);
            movementCosts.add(movementCost);
            costSum += movementCost;
        }
        double meanCost = (double) costSum / drawCount;

        assertAll(
                () -> assertEquals(Set.of(integerPart, integerPart + 1), movementCosts),
                () -> assertEquals(movementCostModifier, meanCost, MEAN_TOLERANCE)
        );
    }

}
