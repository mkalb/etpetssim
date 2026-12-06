package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.simulations.etpets.model.entity.EntityDescriptors;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EtpetsMainViewTest {

    private static final double MIN_CONTRAST_TO_GROUND = 3.0d;
    private static final double MIN_CONTRAST_TO_STRONGEST_TRAIL = 2.0d;
    private static final double MAX_HUE_SHIFT_DEGREES = 60.0d;
    private static final double COLOR_TOLERANCE = 1.0e-9d;

    private static double computeRelativeLuminance(Color color) {
        return (0.2126d * computeLinearChannel(color.getRed()))
                + (0.7152d * computeLinearChannel(color.getGreen()))
                + (0.0722d * computeLinearChannel(color.getBlue()));
    }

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
        return EtpetsMainView.computeTrailColors(EntityDescriptors.TRAIL.color()).values().stream()
                .max(Comparator.comparingDouble(EtpetsMainViewTest::computeRelativeLuminance))
                .orElseThrow();
    }

    @Test
    void testComputePetColors() {
        Color baseColor = EntityDescriptors.PET.color();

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
        Color groundColor = EntityDescriptors.GROUND.color();
        Color strongestTrailColor = computeStrongestTrailColor();

        List<Color> petColors = EtpetsMainView.computePetColors(EntityDescriptors.PET.color());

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

}
