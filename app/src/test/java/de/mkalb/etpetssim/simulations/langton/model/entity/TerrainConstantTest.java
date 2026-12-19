package de.mkalb.etpetssim.simulations.langton.model.entity;

import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static de.mkalb.etpetssim.testsupport.LocalizationTestSupport.assertDescriptorKeysInAllBundles;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TerrainConstantTest {

    private static final double MIN_CONTRAST_RATIO = 3.0d;
    private static final int LAST_STATE_WITH_MIN_CONTRAST = 11;

    @SuppressWarnings("InsertLiteralUnderscores")
    private static double computeRelativeLuminance(TerrainConstant constant) {
        RgbaColor color = Objects.requireNonNull(constant.descriptorSpec().color());
        return (0.2126d * computeLinearChannel(color.red() / 255.0d))
                + (0.7152d * computeLinearChannel(color.green() / 255.0d))
                + (0.0722d * computeLinearChannel(color.blue() / 255.0d));
    }

    @SuppressWarnings("InsertLiteralUnderscores")
    private static double computeLinearChannel(double channel) {
        return (channel <= 0.04045d) ? (channel / 12.92d) : Math.pow((channel + 0.055d) / 1.055d, 2.4d);
    }

    private static double computeContrastRatio(TerrainConstant first, TerrainConstant second) {
        double firstLuminance = computeRelativeLuminance(first);
        double secondLuminance = computeRelativeLuminance(second);
        return (Math.max(firstLuminance, secondLuminance) + 0.05d)
                / (Math.min(firstLuminance, secondLuminance) + 0.05d);
    }

    private static Executable createContrastCheck(int firstRuleIndex, int secondRuleIndex) {
        TerrainConstant first = TerrainConstant.requireByRuleIndex(firstRuleIndex);
        TerrainConstant second = TerrainConstant.requireByRuleIndex(secondRuleIndex);
        double contrastRatio = computeContrastRatio(first, second);
        return () -> assertTrue(contrastRatio >= MIN_CONTRAST_RATIO, first + "/" + second + ": " + contrastRatio);
    }

    @Test
    void testDescriptorSpec() {
        List<TerrainConstant> constants = List.of(TerrainConstant.values());
        List<String> descriptorIds = constants.stream().map(TerrainConstant::descriptorId).toList();
        assertAll(
                () -> assertEquals(descriptorIds.size(), Set.copyOf(descriptorIds).size()),
                () -> assertDescriptorKeysInAllBundles(constants)
        );
    }

    @Test
    void testColorsContrastBetweenNeighboringStates() {
        Stream<Executable> neighborChecks = IntStream.range(0, LAST_STATE_WITH_MIN_CONTRAST)
                .mapToObj(ruleIndex -> createContrastCheck(ruleIndex, ruleIndex + 1));
        // Rules with three colors cycle from state 2 back to state 0.
        assertAll(Stream.concat(neighborChecks, Stream.of(createContrastCheck(2, 0))));
    }

    @Test
    void testRequireByRuleIndex() {
        Stream<Executable> checks = Arrays.stream(TerrainConstant.values())
                .map(constant -> () -> assertSame(constant,
                        TerrainConstant.requireByRuleIndex(constant.ruleIndex())));
        assertAll(checks);
    }

    @Test
    void testRequireByRuleIndexRejectsUnknownIndex() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> TerrainConstant.requireByRuleIndex(-2)),
                () -> assertThrows(IllegalArgumentException.class, () -> TerrainConstant.requireByRuleIndex(16))
        );
    }

}
