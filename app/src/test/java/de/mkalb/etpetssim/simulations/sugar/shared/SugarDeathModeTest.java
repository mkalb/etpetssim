package de.mkalb.etpetssim.simulations.sugar.shared;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static de.mkalb.etpetssim.testsupport.LocalizationTestSupport.assertKeysInAllBundles;

final class SugarDeathModeTest {

    @Test
    void testLabelResourceKey() {
        assertKeysInAllBundles(List.of(SugarDeathMode.labelResourceKey()));
    }

    @Test
    void testResourceKey() {
        assertKeysInAllBundles(Arrays.stream(SugarDeathMode.values()).map(SugarDeathMode::resourceKey).toList());
    }

}
