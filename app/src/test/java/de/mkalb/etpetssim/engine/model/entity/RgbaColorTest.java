package de.mkalb.etpetssim.engine.model.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class RgbaColorTest {

    @Test
    void testRecord() {
        RgbaColor minimum = new RgbaColor(0, 0, 0, 0.0d);
        RgbaColor maximum = new RgbaColor(255, 255, 255, 1.0d);
        RgbaColor mixed = new RgbaColor(1, 2, 3, 0.5d);

        assertAll(
                () -> assertEquals(0, minimum.red()),
                () -> assertEquals(0.0d, minimum.alpha(), 0.0d),
                () -> assertEquals(255, maximum.red()),
                () -> assertEquals(1.0d, maximum.alpha(), 0.0d),
                () -> assertEquals(1, mixed.red()),
                () -> assertEquals(2, mixed.green()),
                () -> assertEquals(3, mixed.blue()),
                () -> assertEquals(0.5d, mixed.alpha(), 0.0d)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 0, 0", "256, 0, 0",
            "0, -1, 0", "0, 256, 0",
            "0, 0, -1", "0, 0, 256"
    })
    void testConstructorRejectsInvalidComponent(int red, int green, int blue) {
        assertThrows(IllegalArgumentException.class, () -> new RgbaColor(red, green, blue, 1.0d));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1d, 1.1d, Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void testConstructorRejectsInvalidAlpha(double alpha) {
        assertThrows(IllegalArgumentException.class, () -> new RgbaColor(0, 0, 0, alpha));
    }

    @Test
    void testOf() {
        assertEquals(new RgbaColor(46, 139, 87, 1.0d), RgbaColor.of(46, 139, 87));
    }

    @ParameterizedTest
    @ValueSource(strings = {"#2e8bff", "#2E8BFF"})
    void testParseHex(String hex) {
        assertEquals(new RgbaColor(46, 139, 255, 1.0d), RgbaColor.parseHex(hex));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "2e8b57", "#2e8b5", "#2e8b577", "#2e8b57ff", "#2e8b5g", "#fff", " #2e8b57", "red"})
    void testParseHexRejectsInvalidFormat(String hex) {
        assertThrows(IllegalArgumentException.class, () -> RgbaColor.parseHex(hex));
    }

    @Test
    void testParseHexWithAlpha() {
        assertEquals(new RgbaColor(46, 139, 87, 0.5d), RgbaColor.parseHex("#2e8b57", 0.5d));
    }

    @Test
    void testParseHexWithAlphaRejectsInvalidAlpha() {
        assertThrows(IllegalArgumentException.class, () -> RgbaColor.parseHex("#2e8b57", 1.1d));
    }

}
