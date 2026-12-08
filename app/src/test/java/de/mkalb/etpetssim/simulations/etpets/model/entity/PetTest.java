package de.mkalb.etpetssim.simulations.etpets.model.entity;

import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class PetTest {

    private static final int REPRODUCTION_STEP_INDEX = 12;

    private static Pet createPet() {
        return createPet(20);
    }

    private static Pet createPet(int initialEnergy) {
        PetTraits traits = new PetTraits(
                EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN);
        return new Pet(7, null, null, 3, initialEnergy, traits);
    }

    @Test
    void testIsReproductionEligibleByStateRespectsReproductionInterval() {
        Pet newPet = createPet(EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN);
        Pet reproducedPet = createPet(EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN);
        reproducedPet.recordReproduction(REPRODUCTION_STEP_INDEX);
        int nextStepIndex = REPRODUCTION_STEP_INDEX + EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN;

        assertAll(
                () -> assertTrue(newPet.isReproductionEligibleByState(REPRODUCTION_STEP_INDEX + 1, 0)),
                () -> assertFalse(reproducedPet.isReproductionEligibleByState(nextStepIndex - 1, 0)),
                () -> assertTrue(reproducedPet.isReproductionEligibleByState(nextStepIndex, 0))
        );
    }

    @Test
    void testToDisplayString() {
        Pet newPet = createPet();
        Pet activePet = createPet();
        activePet.recordLastAction(PetActionType.EAT, 12);
        activePet.recordReproduction(REPRODUCTION_STEP_INDEX);
        Pet deadPet = createPet();
        deadPet.recordLastAction(PetActionType.MOVE, -4);
        deadPet.die();

        assertAll(
                () -> assertEquals("[PET #7 *3 E=20 R=- A=-]", newPet.toDisplayString()),
                () -> assertEquals("[PET #7 *3 E=20 R=12 A=EAT@12]", activePet.toDisplayString()),
                () -> assertEquals("[PET #7 *3 E=20 R=- A=MOVE@-4 †]", deadPet.toDisplayString())
        );
    }

}
