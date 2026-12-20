package de.mkalb.etpetssim.simulations.etpets.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.testsupport.LocalizationTestSupport;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class EtpetsAgentOverviewTest {

    private static final GridCoordinate LIVING_PET = new GridCoordinate(6, 6);
    private static final GridCoordinate DEAD_PET = new GridCoordinate(3, 3);
    private static final GridCoordinate EGG = new GridCoordinate(0, 0);

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testValueLabelKeys() {
        List<String> keys = new ArrayList<>(EtpetsAgentOverview.valueLabelKeys());
        keys.add(EtpetsAgentOverview.STATUS_KEY_ALIVE);
        keys.add(EtpetsAgentOverview.STATUS_KEY_DEAD);
        keys.add(EtpetsAgentOverview.STATUS_KEY_EGG);

        LocalizationTestSupport.assertKeysInAllBundles(keys);
    }

    @Test
    void testCreateRows() {
        EtpetsGridModel model = EtpetsLogicTestSupport.createGridModel();
        Pet deadPet = EtpetsLogicTestSupport.createPet(2, 4, 10);
        deadPet.die();
        model.agentModel().setEntity(EGG,
                new PetEgg(3L, 1L, 2L, new PetGenome(EtpetsLogicTestSupport.createTraits()), 8, 5));
        model.agentModel().setEntity(DEAD_PET, deadPet);
        model.agentModel().setEntity(LIVING_PET, EtpetsLogicTestSupport.createPet(1, -1, 50));

        assertEquals(List.of(
                        new AgentOverviewRow(1L, LIVING_PET, EtpetsAgentOverview.STATUS_KEY_ALIVE, List.of(10, 50)),
                        new AgentOverviewRow(2L, DEAD_PET, EtpetsAgentOverview.STATUS_KEY_DEAD,
                                Arrays.asList(5, null)),
                        new AgentOverviewRow(3L, EGG, EtpetsAgentOverview.STATUS_KEY_EGG,
                                Arrays.asList(null, null))),
                EtpetsAgentOverview.createRows(model, 10));
    }

}
