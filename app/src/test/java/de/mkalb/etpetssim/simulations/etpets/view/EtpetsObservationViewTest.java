package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.viewmodel.ObservationViewModel;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsCell;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsStatistics;
import de.mkalb.etpetssim.simulations.etpets.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetActionType;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class EtpetsObservationViewTest {

    private static final GridCoordinate COORDINATE = new GridCoordinate(1, 2);
    private static final int STEP_COUNT = 11;

    @BeforeAll
    static void setUpBeforeAll() {
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static EtpetsObservationView createView() {
        var structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(16, 16));
        var statistics = new EtpetsStatistics(structure);
        statistics.setStepCount(STEP_COUNT);
        var viewModel = new ObservationViewModel<EtpetsEntity, EtpetsCell, EtpetsStatistics>();
        viewModel.setStatistics(statistics);
        return new EtpetsObservationView(viewModel,
                GridEntityDescriptorRegistry.of(EntityDescriptors.values()));
    }

    private static PetTraits createTraits() {
        return new PetTraits(150, 1.0d, 60, 200);
    }

    private static Pet createPet() {
        return new Pet(7L, null, null, 2, 120, createTraits());
    }

    private static EtpetsCell createAgentCell(AgentEntity agent) {
        return new EtpetsCell(COORDINATE, TerrainConstant.GROUND, NoResource.NO_RESOURCE, agent);
    }

    private static EtpetsCell createResourceCell(ResourceEntity resource) {
        return new EtpetsCell(COORDINATE, TerrainConstant.GROUND, resource, NoAgent.NO_AGENT);
    }

    @Test
    void testFormatCellTooltipForPet() {
        FXTestSupport.runAndWait(() -> {
            EtpetsObservationView view = createView();
            Pet newPet = createPet();
            Pet eatingPet = createPet();
            eatingPet.recordLastAction(PetActionType.EAT, 1);
            Pet deadPet = createPet();
            deadPet.recordLastAction(PetActionType.EAT, 1);
            deadPet.die();

            assertAll(
                    () -> assertEquals(Optional.of("Pet\nPet ID: #7\nAge: 8\nEnergy: 120\nLast action: -"),
                            view.formatCellTooltip(createAgentCell(newPet))),
                    () -> assertEquals(Optional.of("Pet\nPet ID: #7\nAge: 8\nEnergy: 120\nLast action: Eating"),
                            view.formatCellTooltip(createAgentCell(eatingPet))),
                    () -> assertEquals(Optional.of("Pet\nPet ID: #7\nAge: 8\nEnergy: -\nLast action: Died"),
                            view.formatCellTooltip(createAgentCell(deadPet)))
            );
        });
    }

    @Test
    void testFormatCellTooltipForOtherEntities() {
        FXTestSupport.runAndWait(() -> {
            EtpetsObservationView view = createView();
            PetEgg egg = new PetEgg(9L, 1L, 2L, new PetGenome(createTraits()), 0, 5);

            assertAll(
                    () -> assertEquals(Optional.of("Egg\nPet ID: #9\nParents: #1, #2"),
                            view.formatCellTooltip(createAgentCell(egg))),
                    () -> assertEquals(Optional.of("Plant\nFood: 2.5"),
                            view.formatCellTooltip(createResourceCell(new Plant(2.5d, 5.0d, 0.1d)))),
                    () -> assertEquals(Optional.of("Insect\nFood: 3.0"),
                            view.formatCellTooltip(createResourceCell(new Insect(3.0d, 5.0d, 0.1d)))),
                    () -> assertEquals(Optional.empty(),
                            view.formatCellTooltip(createResourceCell(NoResource.NO_RESOURCE)))
            );
        });
    }

}
