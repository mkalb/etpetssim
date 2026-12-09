package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetActionType;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Trail;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.Random;

import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createConfig;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createGridModel;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createPet;
import static de.mkalb.etpetssim.simulations.etpets.model.EtpetsLogicTestSupport.createTraits;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

final class EtpetsStepRunnerTest {

    private static final GridCoordinate PET_COORDINATE = new GridCoordinate(0, 0);
    private static final GridCoordinate EGG_COORDINATE = new GridCoordinate(5, 5);
    private static final GridCoordinate PLANT_COORDINATE = new GridCoordinate(7, 7);
    private static final GridCoordinate TRAIL_COORDINATE = new GridCoordinate(7, 0);
    private static final double DELTA = 1.0e-9d;

    @Test
    void testPerformStep() {
        EtpetsGridModel model = createGridModel();
        model.terrainModel().setEntity(new GridCoordinate(1, 0), TerrainConstant.ROCK);
        model.terrainModel().setEntity(new GridCoordinate(0, 1), TerrainConstant.ROCK);
        Pet pet = createPet(0, EtpetsBalance.PET_CURRENT_ENERGY_MAX);
        model.agentModel().setEntity(PET_COORDINATE, pet);
        PetEgg egg = new PetEgg(2, 3, 4, new PetGenome(createTraits()), 0, 5);
        model.agentModel().setEntity(EGG_COORDINATE, egg);
        Plant plant = new Plant(1.0d, 10.0d, 2.0d);
        model.resourceModel().setEntity(PLANT_COORDINATE, plant);
        Trail trail = new Trail(10);
        model.terrainModel().setEntity(TRAIL_COORDINATE, trail);
        EtpetsStatistics statistics = new EtpetsStatistics(model.structure());
        statistics.initializeStartupCellCounts(1, 1);
        EtpetsStepRunner runner = new EtpetsStepRunner(model, createConfig(), new Random(1L),
                new EtpetsIdSequence(100));

        runner.performStep(1, statistics);

        // The pet is walled in by rock, so that waiting is its only action.
        assertAll(
                () -> assertSame(model, runner.model()),
                () -> assertSame(pet, model.agentModel().getEntity(PET_COORDINATE)),
                () -> assertEquals(EtpetsBalance.PET_CURRENT_ENERGY_MAX - EtpetsBalance.PET_STEP_ENERGY_LOSS,
                        pet.currentEnergy()),
                () -> assertEquals(PetActionType.WAIT, Objects.requireNonNull(pet.lastAction()).type()),
                () -> assertEquals(EtpetsBalance.TRAIL_INTENSITY_DEFAULT,
                        assertInstanceOf(Trail.class, model.terrainModel().getEntity(PET_COORDINATE)).intensity()),
                () -> assertSame(egg, model.agentModel().getEntity(EGG_COORDINATE)),
                () -> assertEquals(4, egg.incubationRemaining()),
                () -> assertEquals(3.0d, plant.currentAmount(), DELTA),
                () -> assertEquals(10 - EtpetsBalance.TRAIL_INTENSITY_DECAY_PER_STEP, trail.intensity()),
                () -> assertEquals(1, statistics.activePetCells()),
                () -> assertEquals(1, statistics.eggCells()),
                () -> assertEquals(0, statistics.cumulativePetDeathCount())
        );
    }

}
