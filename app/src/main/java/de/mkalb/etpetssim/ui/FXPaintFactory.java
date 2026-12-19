package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates and adjusts JavaFX {@link Paint} objects: colors converted from {@link RgbaColor}, colors with adjusted
 * brightness or opacity, brightness variant maps, and gradients; also defines the shared background and border colors.
 */
public final class FXPaintFactory {

    public static final Color BACKGROUND_COLOR = Color.web("#1a2233");
    public static final Color BORDER_COLOR = Color.web("#00eaff");

    private FXPaintFactory() {
    }

    /**
     * Converts a toolkit-independent color to a JavaFX color with the same red, green, blue, and alpha values.
     *
     * @param color the color to convert
     * @return the JavaFX color
     */
    public static Color toColor(RgbaColor color) {
        return Color.rgb(color.red(), color.green(), color.blue(), color.alpha());
    }

    /**
     * Computes a map of brightness variants for a base color.
     *
     * <p>For each integer value in the range {@code [minInclusive, maxInclusive]}, assigns a color variant based on
     * brightness adjustment. All values within a group share the same color.
     * The brightness adjustment is distributed linearly from the base color (factor 1.0) up to
     * {@code 1.0 + maxFactorDelta}. If {@code maxFactorDelta} is positive, colors are brightened; if negative, colors
     * are darkened.
     * The number of groups determines how many distinct brightness levels are used.
     * The distribution ensures all values are covered, and groups are as evenly sized as possible.
     *
     * @param baseColor      the base color to adjust
     * @param minInclusive   the lower bound (inclusive)
     * @param maxInclusive   the upper bound (inclusive)
     * @param groupCount     the number of brightness groups
     * @param maxFactorDelta the total brightness change (positive to brighten, negative to darken)
     * @return an unmodifiable map from integer value to color variant
     * @throws IllegalArgumentException if the range is invalid or contains more than {@code Integer.MAX_VALUE}
     *                                  values, {@code groupCount} is less than 1, or {@code maxFactorDelta} is
     *                                  outside the range [-1.0, 10.0]
     */
    @SuppressWarnings("ExtractMethodRecommender")
    public static Map<Integer, Color> computeBrightnessVariantsMap(
            Color baseColor,
            int minInclusive,
            int maxInclusive,
            int groupCount,
            double maxFactorDelta) {
        long valueCount = ((long) maxInclusive - minInclusive) + 1;
        if (valueCount < 1) {
            throw new IllegalArgumentException("maxInclusive must be >= minInclusive, but was: minInclusive="
                    + minInclusive + ", maxInclusive=" + maxInclusive);
        }
        if (valueCount > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("maxInclusive - minInclusive must be < Integer.MAX_VALUE, but was: "
                    + "minInclusive=" + minInclusive + ", maxInclusive=" + maxInclusive);
        }
        int range = Math.toIntExact(valueCount);
        if (groupCount < 1) {
            throw new IllegalArgumentException("groupCount must be >= 1, but was: " + groupCount);
        }
        if (Double.isNaN(maxFactorDelta) || (maxFactorDelta < -1.0d) || (maxFactorDelta > 10.0d)) {
            throw new IllegalArgumentException("maxFactorDelta must be in [-1.0, 10.0], but was: " + maxFactorDelta);
        }

        int effectiveGroupCount = Math.min(groupCount, range);
        int baseGroupSize = range / effectiveGroupCount;
        int remainder = range % effectiveGroupCount;
        double brightnessStep = (effectiveGroupCount > 1) ? (maxFactorDelta / (effectiveGroupCount - 1)) : 0.0d;

        Map<Integer, Color> map = HashMap.newHashMap(range);
        int groupStart = minInclusive;
        for (int groupIndex = 0; groupIndex < effectiveGroupCount; groupIndex++) {
            double groupIndexFactor = 1.0d + (groupIndex * brightnessStep);
            Color groupColor = adjustBrightness(baseColor, groupIndexFactor);

            int currentGroupSize = baseGroupSize + ((groupIndex < remainder) ? 1 : 0);
            for (int offset = 0; offset < currentGroupSize; offset++) {
                map.put(groupStart + offset, groupColor);
            }
            groupStart += currentGroupSize;
        }

        return Collections.unmodifiableMap(map);
    }

    /**
     * Returns a new {@link Color} with adjusted brightness.
     *
     * <p>A factor greater than 1.0 brightens the color, less than 1.0 darkens it.
     *
     * @param baseColor the base color to adjust
     * @param factor    the brightness factor
     * @return a new color with adjusted brightness
     * @throws IllegalArgumentException if {@code factor} is not finite
     */
    public static Color adjustBrightness(Color baseColor, double factor) {
        if (!Double.isFinite(factor)) {
            throw new IllegalArgumentException("factor must be finite, but was: " + factor);
        }
        double r = Math.clamp(baseColor.getRed() * factor, 0.0d, 1.0d);
        double g = Math.clamp(baseColor.getGreen() * factor, 0.0d, 1.0d);
        double b = Math.clamp(baseColor.getBlue() * factor, 0.0d, 1.0d);
        return new Color(r, g, b, baseColor.getOpacity());
    }

    /**
     * Creates a horizontal linear gradient from left to right.
     *
     * @param leftColor  the color at the left edge
     * @param rightColor the color at the right edge
     * @return a horizontal LinearGradient
     */
    public static Paint createHorizontalGradient(Color leftColor, Color rightColor) {
        return new LinearGradient(
                0, 0, 1, 0, // Horizontal.
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, leftColor),
                new Stop(1, rightColor)
        );
    }

    /**
     * Creates a vertical linear gradient from top to bottom.
     *
     * @param topColor    the color at the top edge
     * @param bottomColor the color at the bottom edge
     * @return a vertical LinearGradient
     */
    public static Paint createVerticalGradient(Color topColor, Color bottomColor) {
        return new LinearGradient(
                0, 0, 0, 1, // Vertical.
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, topColor),
                new Stop(1, bottomColor)
        );
    }

    /**
     * Creates a radial gradient from the center to the edge.
     *
     * @param centerColor the color at the center of the gradient
     * @param edgeColor   the color at the edge of the gradient
     * @return a RadialGradient from centerColor to edgeColor
     */
    public static Paint createRadialGradient(Color centerColor, Color edgeColor) {
        return new RadialGradient(
                0, 0, // Focus angle, focus distance.
                0.5, 0.5, // Center X, center Y (relative).
                0.5, // Radius (relative).
                true, // Proportional.
                CycleMethod.NO_CYCLE,
                new Stop(0, centerColor),
                new Stop(1, edgeColor)
        );
    }

    /**
     * Returns a new {@link Color} with the same RGB values as the given base color,
     * but with the specified alpha (opacity).
     *
     * <p>The red, green, and blue components are preserved, while the opacity is set to {@code alpha}.
     *
     * @param baseColor the base color whose RGB values are used
     * @param alpha     the alpha value (opacity) in the range [0.0, 1.0]
     * @return a new Color with the specified alpha
     * @throws IllegalArgumentException if {@code alpha} is not in the range [0.0, 1.0]
     */
    public static Color adjustColorAlpha(Color baseColor, double alpha) {
        if (Double.isNaN(alpha) || (alpha < 0.0) || (alpha > 1.0)) {
            throw new IllegalArgumentException("alpha must be in [0.0, 1.0], but was: " + alpha);
        }
        return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                alpha
        );
    }

}
