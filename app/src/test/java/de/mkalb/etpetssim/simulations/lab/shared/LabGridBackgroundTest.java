package de.mkalb.etpetssim.simulations.lab.shared;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static de.mkalb.etpetssim.testsupport.LocalizationTestSupport.assertKeysInAllBundles;

final class LabGridBackgroundTest {

    @Test
    void testLabelResourceKey() {
        assertKeysInAllBundles(List.of(LabGridBackground.labelResourceKey()));
    }

    @Test
    void testResourceKey() {
        assertKeysInAllBundles(Arrays.stream(LabGridBackground.values()).map(LabGridBackground::resourceKey).toList());
    }

}
