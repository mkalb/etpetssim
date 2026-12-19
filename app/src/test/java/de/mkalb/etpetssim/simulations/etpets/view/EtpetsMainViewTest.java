package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.ui.FXPaintFactory;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EtpetsMainViewTest {

    private static final double MIN_CONTRAST_TO_GROUND = 3.0d;
    private static final double MIN_CONTRAST_TO_STRONGEST_TRAIL = 2.0d;
    private static final double MAX_HUE_SHIFT_DEGREES = 60.0d;
    private static final double COLOR_TOLERANCE = 1.0e-9d;
    private static final int MIDDLE_REPRODUCTION_COOLDOWN = (EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN
            + EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX) / 2;

    private static Pet createPet(int maxEnergy, double movementCostModifier, int reproductionCooldown) {
        PetTraits traits = new PetTraits(maxEnergy, movementCostModifier,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_MIN_ENERGY_MIN, reproductionCooldown);
        return new Pet(1, null, null, 0, maxEnergy, traits);
    }

    private static Color toColor(EntityDescriptors descriptor) {
        return FXPaintFactory.toColor(Objects.requireNonNull(descriptor.color()));
    }

    @SuppressWarnings("InsertLiteralUnderscores")
    private static double computeRelativeLuminance(Color color) {
        return (0.2126d * computeLinearChannel(color.getRed()))
                + (0.7152d * computeLinearChannel(color.getGreen()))
                + (0.0722d * computeLinearChannel(color.getBlue()));
    }

    @SuppressWarnings("InsertLiteralUnderscores")
    private static double computeLinearChannel(double channel) {
        return (channel <= 0.04045d) ? (channel / 12.92d) : Math.pow((channel + 0.055d) / 1.055d, 2.4d);
    }

    private static double computeContrastRatio(Color a, Color b) {
        double luminanceA = computeRelativeLuminance(a);
        double luminanceB = computeRelativeLuminance(b);
        return (Math.max(luminanceA, luminanceB) + 0.05d) / (Math.min(luminanceA, luminanceB) + 0.05d);
    }

    private static double computeHueDistance(Color a, Color b) {
        double distance = Math.abs(a.getHue() - b.getHue()) % 360.0d;
        return Math.min(distance, 360.0d - distance);
    }

    private static Color computeStrongestTrailColor() {
        return EtpetsMainView.computeTrailColors(toColor(EntityDescriptors.TRAIL))
                .values().stream()
                .max(Comparator.comparingDouble(EtpetsMainViewTest::computeRelativeLuminance))
                .orElseThrow();
    }

    @Test
    void testComputePetColors() {
        Color baseColor = toColor(EntityDescriptors.PET);

        List<Color> petColors = EtpetsMainView.computePetColors(baseColor);

        Color middleColor = petColors.get(petColors.size() / 2);
        assertAll(
                () -> assertEquals(petColors.size(), new HashSet<>(petColors).size()),
                () -> assertEquals(baseColor.getRed(), middleColor.getRed(), COLOR_TOLERANCE),
                () -> assertEquals(baseColor.getGreen(), middleColor.getGreen(), COLOR_TOLERANCE),
                () -> assertEquals(baseColor.getBlue(), middleColor.getBlue(), COLOR_TOLERANCE),
                () -> assertTrue(petColors.stream()
                        .allMatch(color -> computeHueDistance(baseColor, color) <= MAX_HUE_SHIFT_DEGREES))
        );
    }

    @Test
    void testComputePetColorsHaveContrastToGroundAndStrongestTrail() {
        Color groundColor = toColor(EntityDescriptors.GROUND);
        Color strongestTrailColor = computeStrongestTrailColor();

        List<Color> petColors = EtpetsMainView.computePetColors(toColor(EntityDescriptors.PET));

        for (Color petColor : petColors) {
            assertAll(
                    () -> assertTrue(computeContrastRatio(petColor, groundColor) >= MIN_CONTRAST_TO_GROUND,
                            "contrast to the ground of " + petColor),
                    () -> assertTrue(computeContrastRatio(petColor, strongestTrailColor)
                                    >= MIN_CONTRAST_TO_STRONGEST_TRAIL,
                            "contrast to the strongest trail of " + petColor)
            );
        }
    }

    @Test
    void testResolvePetColor() {
        Color baseColor = toColor(EntityDescriptors.PET);
        List<Color> petColors = EtpetsMainView.computePetColors(baseColor);
        Pet worstPet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX);
        Pet middlePet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX,
                MIDDLE_REPRODUCTION_COOLDOWN);
        Pet bestPet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN);

        // The middle pet has a genome quality score of 0.5, the best pet one of 1.0.
        assertAll(
                () -> assertEquals(petColors.getFirst(),
                        EtpetsMainView.resolvePetColor(petColors, worstPet, baseColor)),
                () -> assertEquals(petColors.get(petColors.size() / 2),
                        EtpetsMainView.resolvePetColor(petColors, middlePet, baseColor)),
                () -> assertEquals(petColors.getLast(),
                        EtpetsMainView.resolvePetColor(petColors, bestPet, baseColor)),
                () -> assertEquals(baseColor, EtpetsMainView.resolvePetColor(null, bestPet, baseColor))
        );
    }

}
