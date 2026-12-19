package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class FXPaintFactoryTest {

    private static final double DELTA = 0.000_001d;
    private static final Color BASE_COLOR = Color.color(0.2d, 0.4d, 0.6d, 0.8d);

    private static void assertColorEquals(Color expected, Color actual) {
        assertAll(
                () -> assertEquals(expected.getRed(), actual.getRed(), DELTA),
                () -> assertEquals(expected.getGreen(), actual.getGreen(), DELTA),
                () -> assertEquals(expected.getBlue(), actual.getBlue(), DELTA),
                () -> assertEquals(expected.getOpacity(), actual.getOpacity(), DELTA)
        );
    }

    @Test
    void testToColor() {
        assertAll(
                () -> assertEquals(Color.SEAGREEN, FXPaintFactory.toColor(RgbaColor.of(46, 139, 87))),
                () -> assertEquals(Color.rgb(1, 2, 3, 0.5d), FXPaintFactory.toColor(new RgbaColor(1, 2, 3, 0.5d))),
                () -> assertEquals(Color.TRANSPARENT, FXPaintFactory.toColor(new RgbaColor(0, 0, 0, 0.0d)))
        );
    }

    @Test
    void testComputeBrightnessVariantsMap() {
        Map<Integer, Color> variants = FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 1, 3, 5, 1.0d);
        Map<Integer, Color> unevenGroups = FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 1, 5, 2, -0.5d);
        Color darkened = FXPaintFactory.adjustBrightness(BASE_COLOR, 0.5d);

        assertAll(
                () -> assertEquals(Set.of(1, 2, 3), variants.keySet()),
                () -> assertColorEquals(BASE_COLOR, variants.get(1)),
                () -> assertColorEquals(FXPaintFactory.adjustBrightness(BASE_COLOR, 1.5d), variants.get(2)),
                () -> assertColorEquals(FXPaintFactory.adjustBrightness(BASE_COLOR, 2.0d), variants.get(3)),
                () -> assertEquals(Set.of(1, 2, 3, 4, 5), unevenGroups.keySet()),
                () -> assertColorEquals(BASE_COLOR, unevenGroups.get(1)),
                () -> assertColorEquals(BASE_COLOR, unevenGroups.get(3)),
                () -> assertColorEquals(darkened, unevenGroups.get(4)),
                () -> assertColorEquals(darkened, unevenGroups.get(5)),
                () -> assertThrows(UnsupportedOperationException.class, variants::clear)
        );
    }

    @Test
    void testComputeBrightnessVariantsMapCoversRangeEndingAtMaxValue() {
        Map<Integer, Color> variants = FXPaintFactory.computeBrightnessVariantsMap(
                BASE_COLOR, Integer.MAX_VALUE - 2, Integer.MAX_VALUE, 2, 1.0d);

        assertEquals(Set.of(Integer.MAX_VALUE - 2, Integer.MAX_VALUE - 1, Integer.MAX_VALUE), variants.keySet());
    }

    @Test
    void testComputeBrightnessVariantsMapRejectsInvalidArguments() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 3, 1, 1, 0.0d)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, Integer.MIN_VALUE,
                                Integer.MAX_VALUE, 1, 0.0d)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 1, 3, 0, 0.0d)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 1, 3, 1, Double.NaN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 1, 3, 1, -1.1d)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.computeBrightnessVariantsMap(BASE_COLOR, 1, 3, 1, 10.1d))
        );
    }

    @Test
    void testAdjustBrightness() {
        Color brightened = FXPaintFactory.adjustBrightness(BASE_COLOR, 2.0d);
        Color darkened = FXPaintFactory.adjustBrightness(BASE_COLOR, 0.5d);

        assertAll(
                () -> assertEquals(0.4d, brightened.getRed(), DELTA),
                () -> assertEquals(0.8d, brightened.getGreen(), DELTA),
                () -> assertEquals(1.0d, brightened.getBlue(), DELTA),
                () -> assertEquals(BASE_COLOR.getOpacity(), brightened.getOpacity(), DELTA),
                () -> assertEquals(0.1d, darkened.getRed(), DELTA),
                () -> assertEquals(0.2d, darkened.getGreen(), DELTA),
                () -> assertEquals(0.3d, darkened.getBlue(), DELTA),
                () -> assertEquals(BASE_COLOR.getOpacity(), darkened.getOpacity(), DELTA)
        );
    }

    @Test
    void testAdjustBrightnessRejectsNonFiniteFactor() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.adjustBrightness(BASE_COLOR, Double.NaN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.adjustBrightness(BASE_COLOR, Double.POSITIVE_INFINITY))
        );
    }

    @Test
    void testCreateHorizontalGradient() {
        LinearGradient horizontal = (LinearGradient) FXPaintFactory.createHorizontalGradient(Color.RED, Color.BLUE);

        assertAll(
                () -> assertEquals(0.0d, horizontal.getStartX(), DELTA),
                () -> assertEquals(1.0d, horizontal.getEndX(), DELTA),
                () -> assertEquals(0.0d, horizontal.getStartY(), DELTA),
                () -> assertEquals(0.0d, horizontal.getEndY(), DELTA),
                () -> assertTrue(horizontal.isProportional()),
                () -> assertEquals(List.of(new Stop(0, Color.RED), new Stop(1, Color.BLUE)), horizontal.getStops())
        );
    }

    @Test
    void testCreateVerticalGradient() {
        LinearGradient vertical = (LinearGradient) FXPaintFactory.createVerticalGradient(Color.RED, Color.BLUE);

        assertAll(
                () -> assertEquals(0.0d, vertical.getStartX(), DELTA),
                () -> assertEquals(0.0d, vertical.getEndX(), DELTA),
                () -> assertEquals(0.0d, vertical.getStartY(), DELTA),
                () -> assertEquals(1.0d, vertical.getEndY(), DELTA),
                () -> assertTrue(vertical.isProportional()),
                () -> assertEquals(List.of(new Stop(0, Color.RED), new Stop(1, Color.BLUE)), vertical.getStops())
        );
    }

    @Test
    void testCreateRadialGradient() {
        RadialGradient radial = (RadialGradient) FXPaintFactory.createRadialGradient(Color.RED, Color.BLUE);

        assertAll(
                () -> assertEquals(0.5d, radial.getCenterX(), DELTA),
                () -> assertEquals(0.5d, radial.getCenterY(), DELTA),
                () -> assertEquals(List.of(new Stop(0, Color.RED), new Stop(1, Color.BLUE)), radial.getStops())
        );
    }

    @Test
    void testAdjustColorAlpha() {
        Color adjusted = FXPaintFactory.adjustColorAlpha(BASE_COLOR, 0.25d);

        assertAll(
                () -> assertEquals(BASE_COLOR.getRed(), adjusted.getRed(), DELTA),
                () -> assertEquals(BASE_COLOR.getGreen(), adjusted.getGreen(), DELTA),
                () -> assertEquals(BASE_COLOR.getBlue(), adjusted.getBlue(), DELTA),
                () -> assertEquals(0.25d, adjusted.getOpacity(), DELTA)
        );
    }

    @Test
    void testAdjustColorAlphaRejectsInvalidAlpha() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.adjustColorAlpha(BASE_COLOR, -0.1d)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.adjustColorAlpha(BASE_COLOR, 1.1d)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> FXPaintFactory.adjustColorAlpha(BASE_COLOR, Double.NaN))
        );
    }

}
