package de.mkalb.etpetssim.simulations.wator.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.wator.model.entity.CreatureBase;
import de.mkalb.etpetssim.simulations.wator.model.entity.Shark;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class WatorSimulationManagerTest {

    private static final int STEPS = 100;

    private static WatorSimulationManager createManager(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return new WatorSimulationManager(values.toConfig());
    }

    private static List<CreatureBase> creatures(WatorSimulationManager manager, Predicate<WatorEntity> filter) {
        return manager.currentGridModel().filteredCells(filter).stream()
                .map(GridCell::entity)
                .map(CreatureBase.class::cast)
                .toList();
    }

    private static List<String> describeCells(WatorSimulationManager manager) {
        return manager.currentGridModel().allCells().stream()
                .map(cell -> cell.coordinate().toDisplayString() + "=" + cell.entity())
                .toList();
    }

    private static List<Integer> describeStatistics(WatorSimulationManager manager) {
        WatorStatistics statistics = manager.statistics();
        return List.of(statistics.stepCount(), statistics.fishCells(), statistics.sharkCells(),
                statistics.cumulativeFishEatenCount());
    }

    private static void executeSteps(WatorSimulationManager manager, int count) {
        manager.executeSteps(count, false, () -> {
        });
    }

    private static OptionalInt simulateLastReproduction(int startAge, int minAge, int minInterval) {
        OptionalInt lastReproduction = OptionalInt.empty();
        for (int age = minAge; age <= startAge; age += minInterval) {
            lastReproduction = OptionalInt.of(age - startAge - 1);
        }
        return lastReproduction;
    }

    private static void assertLastReproductions(List<CreatureBase> creatures, int minAge, int minInterval) {
        assertAll(creatures.stream().map(creature -> () ->
                assertEquals(simulateLastReproduction(creature.ageAtStepCount(0), minAge, minInterval),
                        creature.stepIndexOfLastReproduction(), creature::toString)));
    }

    @Test
    void testConstructor() {
        WatorSimulationManager manager = createManager(_ -> {
        });
        int cellCount = manager.structure().cellCount();
        WatorStatistics statistics = manager.statistics();
        List<CreatureBase> fish = creatures(manager, WatorEntity::isFish);
        List<CreatureBase> sharks = creatures(manager, WatorEntity::isShark);

        // The initial creatures are born before the first step with a random age below their maximum age.
        assertAll(
                () -> assertEquals(Math.round(WatorConstraints.FISH_PERCENT_DEFAULT * cellCount), fish.size()),
                () -> assertEquals(Math.round(WatorConstraints.SHARK_PERCENT_DEFAULT * cellCount), sharks.size()),
                () -> assertEquals(fish.size(), statistics.fishCells()),
                () -> assertEquals(sharks.size(), statistics.sharkCells()),
                () -> assertEquals(0, statistics.cumulativeFishEatenCount()),
                () -> assertEquals(0, statistics.stepCount()),
                () -> assertTrue(fish.stream().allMatch(creature ->
                        (creature.stepIndexOfBirth() < 0)
                                && (creature.stepIndexOfBirth() >= -WatorConstraints.FISH_MAX_AGE_DEFAULT))),
                () -> assertTrue(sharks.stream().allMatch(creature ->
                        (creature.stepIndexOfBirth() < 0)
                                && (creature.stepIndexOfBirth() >= -WatorConstraints.SHARK_MAX_AGE_DEFAULT))),
                () -> assertTrue(Stream.concat(fish.stream(), sharks.stream())
                        .allMatch(creature -> creature.reproductionCount() == 0))
        );
    }

    @Test
    void testConstructorDrawsSharkEnergies() {
        List<Integer> energies = creatures(createManager(_ -> {
        }), WatorEntity::isShark).stream()
                .map(creature -> ((Shark) creature).currentEnergy())
                .toList();

        assertAll(
                () -> assertTrue(energies.stream().allMatch(energy ->
                        (energy >= 1) && (energy <= ((2 * WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT) - 1)))),
                () -> assertTrue(energies.stream().distinct().count() > 1)
        );
    }

    @Test
    void testConstructorDerivesLastReproductionFromStartAge() {
        int sharkMinReproductionInterval = WatorConstraints.FISH_MIN_REPRODUCTION_INTERVAL_DEFAULT + 4;
        WatorSimulationManager manager = createManager(v ->
                v.sharkMinReproductionInterval = sharkMinReproductionInterval);

        assertAll(
                () -> assertLastReproductions(creatures(manager, WatorEntity::isFish),
                        WatorConstraints.FISH_MIN_REPRODUCTION_AGE_DEFAULT,
                        WatorConstraints.FISH_MIN_REPRODUCTION_INTERVAL_DEFAULT),
                () -> assertLastReproductions(creatures(manager, WatorEntity::isShark),
                        WatorConstraints.SHARK_MIN_REPRODUCTION_AGE_DEFAULT,
                        sharkMinReproductionInterval)
        );
    }

    @Test
    void testExecuteStepsIsReproducibleWithSameSeed() {
        WatorSimulationManager first = createManager(_ -> {
        });
        WatorSimulationManager second = createManager(_ -> {
        });
        WatorSimulationManager otherSeed = createManager(v -> v.seed = 2L);

        executeSteps(first, STEPS);
        executeSteps(second, STEPS);
        executeSteps(otherSeed, STEPS);

        assertAll(
                () -> assertEquals(describeCells(first), describeCells(second)),
                () -> assertEquals(describeStatistics(first), describeStatistics(second)),
                () -> assertEquals(STEPS, second.statistics().stepCount()),
                () -> assertNotEquals(describeCells(first), describeCells(otherSeed))
        );
    }

    @ParameterizedTest
    @EnumSource(CellShape.class)
    void testExecuteStepsKeepsCountsConsistentWithModel(CellShape cellShape) {
        WatorSimulationManager manager = createManager(v -> v.cellShape = cellShape);

        executeSteps(manager, STEPS);

        var model = manager.currentGridModel();
        WatorStatistics statistics = manager.statistics();
        assertAll(
                () -> assertEquals(model.countEntities(WatorEntity::isFish), statistics.fishCells()),
                () -> assertEquals(model.countEntities(WatorEntity::isShark), statistics.sharkCells()),
                () -> assertTrue(statistics.cumulativeFishEatenCount() > 0)
        );
    }

    private static final class ConfigValues {

        CellShape cellShape = WatorConstraints.CELL_SHAPE_DEFAULT;
        long seed = 1L;
        int sharkMinReproductionInterval = WatorConstraints.SHARK_MIN_REPRODUCTION_INTERVAL_DEFAULT;

        WatorConfig toConfig() {
            return new WatorConfig(cellShape, WatorConstraints.GRID_EDGE_BEHAVIOR_DEFAULT,
                    WatorConstraints.GRID_WIDTH_DEFAULT,
                    WatorConstraints.GRID_HEIGHT_DEFAULT, WatorConstraints.CELL_EDGE_LENGTH_DEFAULT,
                    WatorConstraints.CELL_DISPLAY_MODE_DEFAULT, seed, WatorConstraints.FISH_PERCENT_DEFAULT,
                    WatorConstraints.SHARK_PERCENT_DEFAULT, WatorConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                    WatorConstraints.FISH_MAX_AGE_DEFAULT, WatorConstraints.FISH_MIN_REPRODUCTION_AGE_DEFAULT,
                    WatorConstraints.FISH_MIN_REPRODUCTION_INTERVAL_DEFAULT, WatorConstraints.SHARK_MAX_AGE_DEFAULT,
                    WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT, WatorConstraints.SHARK_ENERGY_LOSS_PER_STEP_DEFAULT,
                    WatorConstraints.SHARK_ENERGY_GAIN_PER_FISH_DEFAULT,
                    WatorConstraints.SHARK_MIN_REPRODUCTION_AGE_DEFAULT,
                    WatorConstraints.SHARK_MIN_REPRODUCTION_ENERGY_DEFAULT,
                    sharkMinReproductionInterval);
        }

    }

}
