package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EntityDescriptors;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetGenome;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetTraits;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.ui.FXPaintFactory;
import de.mkalb.etpetssim.ui.PolygonShape;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    private static PetEgg createPetEgg(int incubationRemaining) {
        PetTraits traits = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN, MIDDLE_REPRODUCTION_COOLDOWN).traits();
        return new PetEgg(3, 1, 2, new PetGenome(traits), 0, incubationRemaining);
    }

    private static PolygonShape createShape(Color color) {
        return new PolygonShape(List.of(PolygonShape.Part.of(color, 0.0d, 0.0d, 1.0d, 0.0d, 0.0d, 1.0d)));
    }

    private static PolygonShape createNumberedShape(int number) {
        return new PolygonShape(List.of(
                PolygonShape.Part.of(Color.BLACK, 0.0d, 0.0d, 1.0d, 0.0d, 0.0d, number)));
    }

    private static List<PolygonShape> createShapeList(int firstNumber, int count) {
        return IntStream.range(firstNumber, firstNumber + count)
                .mapToObj(EtpetsMainViewTest::createNumberedShape)
                .toList();
    }

    private static Map<Integer, PolygonShape> createShapeMap(int firstNumber, int min, int max) {
        return IntStream.rangeClosed(min, max)
                .boxed()
                .collect(Collectors.toMap(value -> value, value -> createNumberedShape(firstNumber + value)));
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
    void testCreateVariantShapes() {
        Map<Integer, Color> variantColors = Map.of(1, Color.RED, 2, Color.RED, 3, Color.BLUE);

        Map<Integer, PolygonShape> shapes =
                EtpetsMainView.createVariantShapes(variantColors, EtpetsMainViewTest::createShape);

        assertAll(
                () -> assertEquals(variantColors.keySet(), shapes.keySet()),
                () -> assertEquals(createShape(Color.RED), shapes.get(1)),
                () -> assertSame(shapes.get(1), shapes.get(2)),
                () -> assertEquals(createShape(Color.BLUE), shapes.get(3))
        );
    }

    @Test
    void testResolveResourceShape() {
        Map<Integer, PolygonShape> plantShapes = createShapeMap(100,
                EtpetsBalance.PLANT_CURRENT_AMOUNT_MIN, EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX);
        Map<Integer, PolygonShape> insectShapes = createShapeMap(200,
                EtpetsBalance.INSECT_CURRENT_AMOUNT_MIN, EtpetsBalance.INSECT_CURRENT_AMOUNT_MAX);
        Plant fullPlant = new Plant(EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX,
                EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX, 0.0d);
        Plant roundedUpPlant = new Plant(4.6d, EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX, 0.0d);
        Insect emptyInsect = new Insect(EtpetsBalance.INSECT_CURRENT_AMOUNT_MIN,
                EtpetsBalance.INSECT_CURRENT_AMOUNT_MAX, 0.0d);
        Insect roundedDownInsect = new Insect(4.4d, EtpetsBalance.INSECT_CURRENT_AMOUNT_MAX, 0.0d);

        assertAll(
                () -> assertEquals(Optional.of(plantShapes.get(EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX)),
                        EtpetsMainView.resolveResourceShape(fullPlant, plantShapes, insectShapes)),
                () -> assertEquals(Optional.of(plantShapes.get(5)),
                        EtpetsMainView.resolveResourceShape(roundedUpPlant, plantShapes, insectShapes)),
                () -> assertEquals(Optional.of(insectShapes.get(EtpetsBalance.INSECT_CURRENT_AMOUNT_MIN)),
                        EtpetsMainView.resolveResourceShape(emptyInsect, plantShapes, insectShapes)),
                () -> assertEquals(Optional.of(insectShapes.get(4)),
                        EtpetsMainView.resolveResourceShape(roundedDownInsect, plantShapes, insectShapes)),
                () -> assertEquals(Optional.empty(),
                        EtpetsMainView.resolveResourceShape(NoResource.NO_RESOURCE, plantShapes, insectShapes))
        );
    }

    @Test
    void testResolveAgentShape() {
        List<PolygonShape> livingPetShapes = createShapeList(100, 9);
        List<PolygonShape> deadPetShapes = createShapeList(200, 9);
        Map<Integer, PolygonShape> petEggShapes = createShapeMap(300,
                EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN, EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MAX);
        Pet worstPet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MIN,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MAX);
        Pet middlePet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MAX,
                MIDDLE_REPRODUCTION_COOLDOWN);
        Pet bestPet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN);
        Pet deadBestPet = createPet(EtpetsBalance.PET_TRAITS_MAX_ENERGY_MAX,
                EtpetsBalance.PET_TRAITS_MOVEMENT_COST_MODIFIER_MIN,
                EtpetsBalance.PET_TRAITS_REPRODUCTION_COOLDOWN_MIN);
        deadBestPet.die();

        // The middle pet has a genome quality score of 0.5, the best pet one of 1.0.
        assertAll(
                () -> assertEquals(Optional.of(livingPetShapes.getFirst()), EtpetsMainView.resolveAgentShape(
                        worstPet, livingPetShapes, deadPetShapes, petEggShapes)),
                () -> assertEquals(Optional.of(livingPetShapes.get(4)), EtpetsMainView.resolveAgentShape(
                        middlePet, livingPetShapes, deadPetShapes, petEggShapes)),
                () -> assertEquals(Optional.of(livingPetShapes.getLast()), EtpetsMainView.resolveAgentShape(
                        bestPet, livingPetShapes, deadPetShapes, petEggShapes)),
                () -> assertEquals(Optional.of(deadPetShapes.getLast()), EtpetsMainView.resolveAgentShape(
                        deadBestPet, livingPetShapes, deadPetShapes, petEggShapes)),
                () -> assertEquals(Optional.of(petEggShapes.get(7)), EtpetsMainView.resolveAgentShape(
                        createPetEgg(7), livingPetShapes, deadPetShapes, petEggShapes)),
                () -> assertEquals(Optional.empty(), EtpetsMainView.resolveAgentShape(
                        NoAgent.NO_AGENT, livingPetShapes, deadPetShapes, petEggShapes))
        );
    }

}
