package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.etpets.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Trail;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsResourceChoice;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsTerrainChoice;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsUserActionContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

final class EtpetsUserActionTest {

    private static EtpetsConfig createConfig() {
        return new EtpetsConfig(
                CellShape.HEXAGON,
                GridEdgeBehavior.BLOCK_XY,
                EtpetsConstraints.GRID_WIDTH_DEFAULT,
                EtpetsConstraints.GRID_HEIGHT_DEFAULT,
                EtpetsConstraints.CELL_EDGE_LENGTH_DEFAULT,
                CellDisplayMode.SHAPE,
                1L,
                0.0d,
                0.0d,
                0.0d,
                0.0d,
                0,
                NeighborhoodMode.EDGES_ONLY,
                EtpetsConstraints.MUTATION_CHANCE_PER_TRAIT_DEFAULT,
                EtpetsConstraints.FERTILITY_AGE_DEFAULT,
                EtpetsConstraints.AGING_EFFECTS_AGE_DEFAULT
        );
    }

    private static Pet createPet() {
        PetTraits traits = new PetTraits(
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_DEFAULT,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_DEFAULT,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_DEFAULT);
        return new Pet(
                1,
                null,
                null,
                0,
                EtpetsBalance.PET_CURRENT_ENERGY_MAX,
                EtpetsBalance.PET_REPRODUCTION_COOLDOWN_REMAINING_MIN,
                traits);
    }

    private static void applyRemoveAgent(EtpetsSimulationManager manager, GridCoordinate coordinate) {
        new EtpetsUserAction().apply(
                manager,
                EtpetsUserActionContext.FixedAction.REMOVE_AGENT,
                EtpetsCell.from(manager.currentGridModel(), coordinate));
    }

    private static EtpetsSimulationManager createManagerWithAgent(GridCoordinate coordinate, AgentEntity agent) {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        manager.currentGridModel().agentModel().setEntity(coordinate, agent);
        manager.statistics().initializeStartupCellCounts(1, 1);
        return manager;
    }

    @Test
    void testApplyRemoveAgentRemovesLivingPet() {
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        EtpetsSimulationManager manager = createManagerWithAgent(coordinate, createPet());
        Trail trail = new Trail(EtpetsBalance.TRAIL_INTENSITY_DEFAULT);
        manager.currentGridModel().terrainModel().setEntity(coordinate, trail);

        applyRemoveAgent(manager, coordinate);

        assertAll(
                () -> assertSame(NoAgent.NO_AGENT, manager.currentGridModel().agentModel().getEntity(coordinate)),
                () -> assertSame(trail, manager.currentGridModel().terrainModel().getEntity(coordinate)),
                () -> assertEquals(0, manager.statistics().activePetCells()),
                () -> assertEquals(1, manager.statistics().eggCells()),
                () -> assertEquals(0, manager.statistics().cumulativePetDeathCount())
        );
    }

    @Test
    void testApplyRemoveAgentRemovesEgg() {
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        EtpetsSimulationManager manager = createManagerWithAgent(coordinate,
                new PetEgg(1, 2, 3, createPet().traitsGenome(), 0, EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MAX));

        applyRemoveAgent(manager, coordinate);

        assertAll(
                () -> assertSame(NoAgent.NO_AGENT, manager.currentGridModel().agentModel().getEntity(coordinate)),
                () -> assertEquals(1, manager.statistics().activePetCells()),
                () -> assertEquals(0, manager.statistics().eggCells()),
                () -> assertEquals(0, manager.statistics().cumulativePetDeathCount())
        );
    }

    @Test
    void testApplyRemoveAgentRemovesDeadPetWithoutChangingCounts() {
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        Pet deadPet = createPet();
        deadPet.die();
        EtpetsSimulationManager manager = createManagerWithAgent(coordinate, deadPet);

        applyRemoveAgent(manager, coordinate);

        assertAll(
                () -> assertSame(NoAgent.NO_AGENT, manager.currentGridModel().agentModel().getEntity(coordinate)),
                () -> assertEquals(1, manager.statistics().activePetCells()),
                () -> assertEquals(1, manager.statistics().eggCells()),
                () -> assertEquals(0, manager.statistics().cumulativePetDeathCount())
        );
    }

    @Test
    void testApplyRemoveAgentDoesNothingOnEmptyCell() {
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        EtpetsSimulationManager manager = createManagerWithAgent(new GridCoordinate(1, 1), createPet());

        applyRemoveAgent(manager, coordinate);

        assertAll(
                () -> assertSame(NoAgent.NO_AGENT, manager.currentGridModel().agentModel().getEntity(coordinate)),
                () -> assertSame(TerrainConstant.GROUND,
                        manager.currentGridModel().terrainModel().getEntity(coordinate)),
                () -> assertEquals(1, manager.statistics().activePetCells()),
                () -> assertEquals(1, manager.statistics().eggCells()),
                () -> assertEquals(0, manager.statistics().cumulativePetDeathCount())
        );
    }

    @Test
    void testApplySetTerrainReplacesTrailWhenResourceAndAgentAreEmpty() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().terrainModel().setEntity(coordinate,
                new Trail(EtpetsBalance.TRAIL_INTENSITY_DEFAULT));

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetTerrain(EtpetsTerrainChoice.ROCK),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        assertSame(TerrainConstant.ROCK, manager.currentGridModel().terrainModel().getEntity(coordinate));
    }

    @Test
    void testApplySetTerrainDoesNothingWhenResourceExists() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().resourceModel().setEntity(coordinate, new Plant(
                EtpetsBalance.PLANT_MAX_AMOUNT_MAX,
                EtpetsBalance.PLANT_MAX_AMOUNT_MAX,
                EtpetsBalance.PLANT_REGENERATION_PER_STEP_BASE));

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetTerrain(EtpetsTerrainChoice.WATER),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        assertSame(TerrainConstant.GROUND, manager.currentGridModel().terrainModel().getEntity(coordinate));
    }

    @Test
    void testApplySetTerrainDoesNothingWhenAgentExists() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().agentModel().setEntity(coordinate, createPet());

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetTerrain(EtpetsTerrainChoice.ROCK),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        assertSame(TerrainConstant.GROUND, manager.currentGridModel().terrainModel().getEntity(coordinate));
    }

    @Test
    void testApplySetResourcePlantUsesDeterministicFullDefaults() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetResource(EtpetsResourceChoice.PLANT),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        ResourceEntity resourceEntity = manager.currentGridModel().resourceModel().getEntity(coordinate);
        Plant plant = assertInstanceOf(Plant.class, resourceEntity);
        assertAll(
                () -> assertEquals(EtpetsBalance.PLANT_MAX_AMOUNT_MAX, plant.currentAmount()),
                () -> assertEquals(EtpetsBalance.PLANT_MAX_AMOUNT_MAX, plant.maxAmount()),
                () -> assertEquals(EtpetsBalance.PLANT_REGENERATION_PER_STEP_BASE, plant.regenerationPerStep())
        );
    }

    @Test
    void testApplySetResourceInsectUsesDeterministicFullDefaults() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetResource(EtpetsResourceChoice.INSECT),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        ResourceEntity resourceEntity = manager.currentGridModel().resourceModel().getEntity(coordinate);
        Insect insect = assertInstanceOf(Insect.class, resourceEntity);
        assertAll(
                () -> assertEquals(EtpetsBalance.INSECT_MAX_AMOUNT_MAX, insect.currentAmount()),
                () -> assertEquals(EtpetsBalance.INSECT_MAX_AMOUNT_MAX, insect.maxAmount()),
                () -> assertEquals(EtpetsBalance.INSECT_REGENERATION_PER_STEP_BASE, insect.regenerationPerStep())
        );
    }

    @Test
    void testApplySetResourceNoneClearsResourceOnGroundWithoutAgent() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().resourceModel().setEntity(coordinate, new Insect(
                EtpetsBalance.INSECT_MAX_AMOUNT_MAX,
                EtpetsBalance.INSECT_MAX_AMOUNT_MAX,
                EtpetsBalance.INSECT_REGENERATION_PER_STEP_BASE));

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetResource(EtpetsResourceChoice.NONE),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        assertSame(NoResource.NO_RESOURCE, manager.currentGridModel().resourceModel().getEntity(coordinate));
    }

    @Test
    void testApplySetResourceDoesNothingWhenTerrainIsNotGround() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().terrainModel().setEntity(coordinate, TerrainConstant.ROCK);

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetResource(EtpetsResourceChoice.PLANT),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        assertSame(NoResource.NO_RESOURCE, manager.currentGridModel().resourceModel().getEntity(coordinate));
    }

    @Test
    void testApplySetResourceDoesNothingWhenAgentExists() {
        EtpetsSimulationManager manager = new EtpetsSimulationManager(createConfig());
        EtpetsUserAction userAction = new EtpetsUserAction();
        GridCoordinate coordinate = new GridCoordinate(0, 0);
        manager.currentGridModel().agentModel().setEntity(coordinate, createPet());

        userAction.apply(
                manager,
                new EtpetsUserActionContext.SetResource(EtpetsResourceChoice.PLANT),
                EtpetsCell.from(manager.currentGridModel(), coordinate));

        assertSame(NoResource.NO_RESOURCE, manager.currentGridModel().resourceModel().getEntity(coordinate));
    }

}
