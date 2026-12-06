package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EtpetsSimulationManagerTest {

    private static final int STEPS = 1_000;

    private static EtpetsSimulationManager createManager(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return new EtpetsSimulationManager(values.toConfig());
    }

    private static List<Pet> pets(EtpetsSimulationManager manager) {
        return manager.currentGridModel().agentModel().nonDefaultCells().stream()
                .map(GridCell::entity)
                .filter(Pet.class::isInstance)
                .map(Pet.class::cast)
                .toList();
    }

    private static long countDistinctTraitValues(List<Pet> pets, Function<PetTraits, Object> trait) {
        return pets.stream()
                .map(pet -> trait.apply(pet.traits()))
                .distinct()
                .count();
    }

    private static List<String> describeCells(EtpetsSimulationManager manager) {
        var model = manager.currentGridModel();
        return Stream.of(model.terrainModel().nonDefaultCells(), model.resourceModel().nonDefaultCells(),
                        model.agentModel().nonDefaultCells())
                .flatMap(List::stream)
                .map(cell -> cell.coordinate().toDisplayString() + "=" + cell.entity())
                .sorted()
                .toList();
    }

    private static void executeSteps(EtpetsSimulationManager manager, int count) {
        manager.executeSteps(count, false, () -> {
        });
    }

    @Test
    void testConstructor() {
        EtpetsSimulationManager manager = createManager(_ -> {
        });
        var model = manager.currentGridModel();
        int cellCount = manager.structure().cellCount();
        List<Pet> pets = pets(manager);
        EtpetsStatistics statistics = manager.statistics();

        assertAll(
                () -> assertEquals(Math.round(cellCount * EtpetsConstraints.ROCK_PERCENT_DEFAULT),
                        model.terrainModel().countEntities(entity -> entity == TerrainConstant.ROCK)),
                () -> assertEquals(Math.round(cellCount * EtpetsConstraints.WATER_PERCENT_DEFAULT),
                        model.terrainModel().countEntities(entity -> entity == TerrainConstant.WATER)),
                () -> assertEquals(Math.round(cellCount * EtpetsConstraints.PLANT_PERCENT_DEFAULT),
                        model.resourceModel().countEntities(Plant.class::isInstance)),
                () -> assertEquals(Math.round(cellCount * EtpetsConstraints.INSECT_PERCENT_DEFAULT),
                        model.resourceModel().countEntities(Insect.class::isInstance)),
                () -> assertEquals(EtpetsConstraints.PET_COUNT_DEFAULT, pets.size()),
                () -> assertTrue(pets.stream().allMatch(pet -> (pet.parentAId() == null)
                        && (pet.parentBId() == null)
                        && (pet.stepIndexOfBirth() >= (-1 - EtpetsBalance.PET_INITIAL_AGE_MAX))
                        && (pet.stepIndexOfBirth() <= (-1 - EtpetsBalance.PET_INITIAL_AGE_MIN))
                        && (pet.currentEnergy() <= pet.traits().maxEnergy())
                        && (pet.currentEnergy() >= (pet.traits().maxEnergy()
                        - EtpetsBalance.PET_INITIAL_CURRENT_ENERGY_REDUCTION_DELTA))
                        && (pet.reproductionCooldownRemaining() == 0))),
                () -> assertEquals(pets.size(), statistics.activePetCells()),
                () -> assertEquals(0, statistics.eggCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount()),
                () -> assertEquals(0, statistics.stepCount())
        );
    }

    @Test
    void testConstructorDrawsDifferentTraitsForInitialPets() {
        List<Pet> pets = pets(createManager(v -> v.petCount = EtpetsConstraints.PET_COUNT_MAX));

        assertAll(
                () -> assertTrue(countDistinctTraitValues(pets, PetTraits::maxEnergy) > 1),
                () -> assertTrue(countDistinctTraitValues(pets, PetTraits::movementCostModifier) > 1),
                () -> assertTrue(countDistinctTraitValues(pets, PetTraits::reproductionMinEnergy) > 1),
                () -> assertTrue(countDistinctTraitValues(pets, PetTraits::reproductionCooldown) > 1)
        );
    }

    @Test
    void testConstructorRejectsMorePetsThanFreeCells() {
        assertThrows(IllegalArgumentException.class,
                () -> createManager(v -> v.petCount = EtpetsConstraints.GRID_WIDTH_DEFAULT
                        * EtpetsConstraints.GRID_HEIGHT_DEFAULT));
    }

    @Test
    void testExecuteStepsIsReproducibleWithSameSeed() {
        EtpetsSimulationManager first = createManager(_ -> {
        });
        EtpetsSimulationManager second = createManager(_ -> {
        });
        EtpetsSimulationManager otherSeed = createManager(v -> v.seed = 2L);

        executeSteps(first, STEPS);
        executeSteps(second, STEPS);
        executeSteps(otherSeed, STEPS);

        assertAll(
                () -> assertEquals(describeCells(first), describeCells(second)),
                () -> assertEquals(first.statistics().toString(), second.statistics().toString()),
                () -> assertNotEquals(describeCells(first), describeCells(otherSeed))
        );
    }

    @Test
    void testExecuteStepsKeepsStatisticsConsistentWithGrid() {
        EtpetsSimulationManager manager = createManager(v -> v.petCount = EtpetsConstraints.PET_COUNT_MAX);

        executeSteps(manager, STEPS);

        var agentModel = manager.currentGridModel().agentModel();
        EtpetsStatistics statistics = manager.statistics();
        assertAll(
                () -> assertEquals(STEPS, statistics.stepCount()),
                () -> assertEquals(agentModel.countEntities(entity -> (entity instanceof Pet pet) && !pet.isDead()),
                        statistics.activePetCells()),
                () -> assertEquals(agentModel.countEntities(PetEgg.class::isInstance), statistics.eggCells()),
                () -> assertTrue(statistics.cumulativePetDeathCount() > 0)
        );
    }

    private static final class ConfigValues {

        long seed = 1L;
        int petCount = EtpetsConstraints.PET_COUNT_DEFAULT;

        EtpetsConfig toConfig() {
            return new EtpetsConfig(EtpetsConstraints.CELL_SHAPE_DEFAULT,
                    EtpetsConstraints.GRID_EDGE_BEHAVIOR_DEFAULT, EtpetsConstraints.GRID_WIDTH_DEFAULT,
                    EtpetsConstraints.GRID_HEIGHT_DEFAULT, EtpetsConstraints.CELL_EDGE_LENGTH_DEFAULT,
                    EtpetsConstraints.CELL_DISPLAY_MODE_DEFAULT, seed, EtpetsConstraints.ROCK_PERCENT_DEFAULT,
                    EtpetsConstraints.WATER_PERCENT_DEFAULT, EtpetsConstraints.PLANT_PERCENT_DEFAULT,
                    EtpetsConstraints.INSECT_PERCENT_DEFAULT, petCount, EtpetsConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                    EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT, EtpetsConstraints.FERTILITY_AGE_DEFAULT,
                    EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT);
        }

    }

}
