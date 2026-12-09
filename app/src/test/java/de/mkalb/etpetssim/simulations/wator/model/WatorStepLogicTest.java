package de.mkalb.etpetssim.simulations.wator.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.model.ArrayGridModel;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.simulations.wator.model.entity.CreatureFactory;
import de.mkalb.etpetssim.simulations.wator.model.entity.Fish;
import de.mkalb.etpetssim.simulations.wator.model.entity.Shark;
import de.mkalb.etpetssim.simulations.wator.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.wator.model.entity.WatorEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

final class WatorStepLogicTest {

    private static final int STEP_INDEX = 50;
    private static final GridCoordinate CENTER = new GridCoordinate(3, 3);
    private static final GridCoordinate EAST = new GridCoordinate(4, 3);
    private static final GridCoordinate WEST = new GridCoordinate(2, 3);
    private static final GridCoordinate NORTH = new GridCoordinate(3, 2);
    private static final GridCoordinate SOUTH = new GridCoordinate(3, 4);

    private static WatorConfig createConfig(GridEdgeBehavior gridEdgeBehavior) {
        return new WatorConfig(
                WatorConstraints.CELL_SHAPE_DEFAULT,
                gridEdgeBehavior,
                GridSize.MIN_SIZE,
                GridSize.MIN_SIZE,
                WatorConstraints.CELL_EDGE_LENGTH_DEFAULT,
                WatorConstraints.CELL_DISPLAY_MODE_DEFAULT,
                1L,
                0.0d,
                0.0d,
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

    private static WatorConfig createConfig() {
        return createConfig(GridEdgeBehavior.BLOCK_XY);
    }

    private static WritableGridModel<WatorEntity> createModel(WatorConfig config) {
        return new ArrayGridModel<>(config.createGridStructure(), TerrainConstant.WATER);
    }

    private static WatorStepLogic createStepLogic(WatorConfig config) {
        return new WatorStepLogic(config.createGridStructure(), config, new Random(1L), new CreatureFactory());
    }

    private static Fish placeFish(WritableGridModel<WatorEntity> model, GridCoordinate coordinate, int age) {
        var fish = new Fish(1L, STEP_INDEX - age);
        model.setEntity(coordinate, fish);
        return fish;
    }

    private static Shark placeShark(WritableGridModel<WatorEntity> model, GridCoordinate coordinate, int age,
                                    int energy) {
        var shark = new Shark(2L, STEP_INDEX - age, energy);
        model.setEntity(coordinate, shark);
        return shark;
    }

    private static void placeBlockingSharks(WritableGridModel<WatorEntity> model, GridCoordinate... coordinates) {
        for (GridCoordinate coordinate : coordinates) {
            model.setEntity(coordinate, new Shark(3L, STEP_INDEX, WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT));
        }
    }

    private static WatorStatistics createStatistics(WritableGridModel<WatorEntity> model) {
        var statistics = new WatorStatistics(model.structure());
        statistics.initializeStartupCellCounts(
                Math.toIntExact(model.countEntities(WatorEntity::isFish)),
                Math.toIntExact(model.countEntities(WatorEntity::isShark)));
        return statistics;
    }

    private static void performAgentStep(WatorStepLogic stepLogic, WritableGridModel<WatorEntity> model,
                                         GridCoordinate coordinate, WatorStatistics statistics) {
        stepLogic.performAgentStep(model.getGridCell(coordinate), model, STEP_INDEX, statistics);
    }

    private static void assertCountsMatchModel(WritableGridModel<WatorEntity> model, WatorStatistics statistics) {
        assertAll(
                () -> assertEquals(model.countEntities(WatorEntity::isFish), statistics.fishCells()),
                () -> assertEquals(model.countEntities(WatorEntity::isShark), statistics.sharkCells())
        );
    }

    @Test
    void testPerformAgentStepMovesFish() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Fish fish = placeFish(model, CENTER, 0);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(fish, model.getEntity(EAST)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(CENTER)),
                () -> assertEquals(0, fish.reproductionCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepReproducesFish() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Fish fish = placeFish(model, CENTER, WatorConstraints.FISH_MIN_REPRODUCTION_AGE_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(fish, model.getEntity(EAST)),
                () -> assertEquals(STEP_INDEX,
                        assertInstanceOf(Fish.class, model.getEntity(CENTER)).stepIndexOfBirth()),
                () -> assertEquals(1, fish.reproductionCount()),
                () -> assertEquals(2, statistics.fishCells()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepDoesNotReproduceFishWithoutMove() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Fish fish = placeFish(model, CENTER, WatorConstraints.FISH_MIN_REPRODUCTION_AGE_DEFAULT);
        placeBlockingSharks(model, EAST, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(fish, model.getEntity(CENTER)),
                () -> assertEquals(0, fish.reproductionCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepDoesNotReproduceFishWithinInterval() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Fish fish = placeFish(model, CENTER, WatorConstraints.FISH_MIN_REPRODUCTION_AGE_DEFAULT);
        fish.reproduce(new Fish(9L, (STEP_INDEX - WatorConstraints.FISH_MIN_REPRODUCTION_INTERVAL_DEFAULT) + 1));
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(fish, model.getEntity(EAST)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(CENTER)),
                () -> assertEquals(1, fish.reproductionCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepRemovesFishAtMaxAge() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Fish fish = placeFish(model, CENTER, WatorConstraints.FISH_MAX_AGE_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        // The fish reproduces before it dies, so its child stays in the cell it came from.
        assertAll(
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(EAST)),
                () -> assertEquals(STEP_INDEX,
                        assertInstanceOf(Fish.class, model.getEntity(CENTER)).stepIndexOfBirth()),
                () -> assertEquals(1, fish.reproductionCount()),
                () -> assertEquals(1, statistics.fishCells()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepSkipsFishEatenInSameStep() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        placeFish(model, CENTER, 0);
        Shark shark = placeShark(model, WEST, 0, WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT);
        placeBlockingSharks(model, new GridCoordinate(1, 3), new GridCoordinate(2, 2), new GridCoordinate(2, 4));
        GridCell<WatorEntity> fishCell = model.getGridCell(CENTER);
        var statistics = createStatistics(model);
        WatorStepLogic stepLogic = createStepLogic(config);

        performAgentStep(stepLogic, model, WEST, statistics);
        stepLogic.performAgentStep(fishCell, model, STEP_INDEX, statistics);

        assertAll(
                () -> assertSame(shark, model.getEntity(CENTER)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(WEST)),
                () -> assertEquals(0, statistics.fishCells()),
                () -> assertEquals(1, statistics.cumulativeFishEatenCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepSharkEatsFish() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Shark shark = placeShark(model, CENTER, 0, WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT);
        placeFish(model, EAST, 0);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(shark, model.getEntity(EAST)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(CENTER)),
                () -> assertEquals((WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT
                                - WatorConstraints.SHARK_ENERGY_LOSS_PER_STEP_DEFAULT)
                                + WatorConstraints.SHARK_ENERGY_GAIN_PER_FISH_DEFAULT,
                        shark.currentEnergy()),
                () -> assertEquals(0, statistics.fishCells()),
                () -> assertEquals(1, statistics.cumulativeFishEatenCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepMovesSharkToWater() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Shark shark = placeShark(model, CENTER, 0, WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(shark, model.getEntity(EAST)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(CENTER)),
                () -> assertEquals(WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT
                        - WatorConstraints.SHARK_ENERGY_LOSS_PER_STEP_DEFAULT, shark.currentEnergy()),
                () -> assertEquals(0, statistics.cumulativeFishEatenCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepReproducesShark() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Shark shark = placeShark(model, CENTER, WatorConstraints.SHARK_MIN_REPRODUCTION_AGE_DEFAULT,
                WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);
        int sharkCellsBefore = statistics.sharkCells();

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        Shark child = assertInstanceOf(Shark.class, model.getEntity(CENTER));
        assertAll(
                () -> assertSame(shark, model.getEntity(EAST)),
                () -> assertEquals(STEP_INDEX, child.stepIndexOfBirth()),
                () -> assertEquals(WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT, child.currentEnergy()),
                () -> assertEquals(1, shark.reproductionCount()),
                () -> assertEquals(sharkCellsBefore + 1, statistics.sharkCells()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepDoesNotReproduceSharkWithoutMove() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Shark shark = placeShark(model, CENTER, WatorConstraints.SHARK_MIN_REPRODUCTION_AGE_DEFAULT,
                WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT);
        placeBlockingSharks(model, EAST, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertSame(shark, model.getEntity(CENTER)),
                () -> assertEquals(0, shark.reproductionCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepDoesNotReproduceSharkWithoutEnergy() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Shark shark = placeShark(model, CENTER, WatorConstraints.SHARK_MIN_REPRODUCTION_AGE_DEFAULT,
                WatorConstraints.SHARK_MIN_REPRODUCTION_ENERGY_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        // The shark loses energy before the check, so it falls below the minimum reproduction energy.
        assertAll(
                () -> assertSame(shark, model.getEntity(EAST)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(CENTER)),
                () -> assertEquals(0, shark.reproductionCount()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepRemovesSharkWithoutEnergy() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        placeShark(model, CENTER, 0, WatorConstraints.SHARK_ENERGY_LOSS_PER_STEP_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);
        int sharkCellsBefore = statistics.sharkCells();

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        assertAll(
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(EAST)),
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(CENTER)),
                () -> assertEquals(sharkCellsBefore - 1, statistics.sharkCells()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @Test
    void testPerformAgentStepRemovesSharkAtMaxAge() {
        WatorConfig config = createConfig();
        var model = createModel(config);
        Shark shark = placeShark(model, CENTER, WatorConstraints.SHARK_MAX_AGE_DEFAULT,
                WatorConstraints.SHARK_BIRTH_ENERGY_DEFAULT);
        placeBlockingSharks(model, WEST, NORTH, SOUTH);
        var statistics = createStatistics(model);
        int sharkCellsBefore = statistics.sharkCells();

        performAgentStep(createStepLogic(config), model, CENTER, statistics);

        // The shark reproduces before it dies, so its child stays in the cell it came from.
        assertAll(
                () -> assertEquals(TerrainConstant.WATER, model.getEntity(EAST)),
                () -> assertEquals(STEP_INDEX,
                        assertInstanceOf(Shark.class, model.getEntity(CENTER)).stepIndexOfBirth()),
                () -> assertEquals(1, shark.reproductionCount()),
                () -> assertEquals(sharkCellsBefore, statistics.sharkCells()),
                () -> assertCountsMatchModel(model, statistics)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WRAP_XY,  7",
            "BLOCK_XY, 0"
    })
    void testPerformAgentStepAppliesEdgeBehavior(GridEdgeBehavior gridEdgeBehavior, int expectedX) {
        WatorConfig config = createConfig(gridEdgeBehavior);
        var model = createModel(config);
        Fish fish = placeFish(model, new GridCoordinate(0, 3), 0);
        placeBlockingSharks(model, new GridCoordinate(1, 3), new GridCoordinate(0, 2), new GridCoordinate(0, 4));

        performAgentStep(createStepLogic(config), model, new GridCoordinate(0, 3), createStatistics(model));

        assertSame(fish, model.getEntity(new GridCoordinate(expectedX, 3)));
    }

}
