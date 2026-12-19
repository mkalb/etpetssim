package de.mkalb.etpetssim.engine.model.entity;

import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Immutable color in the RGB color space with an alpha component, independent of a UI toolkit.
 *
 * <p>It only carries the color values of entity descriptors; color calculations belong to the rendering code.
 *
 * @param red   red component
 * @param green green component
 * @param blue  blue component
 * @param alpha opacity, from transparent to opaque
 */
public record RgbaColor(int red, int green, int blue, double alpha) {

    private static final int COMPONENT_MAX = 255;
    private static final double ALPHA_OPAQUE = 1.0d;
    private static final Pattern HEX_PATTERN = Pattern.compile("#[0-9a-fA-F]{6}");

    /**
     * Creates a color from its components.
     *
     * @throws IllegalArgumentException if {@code red}, {@code green}, or {@code blue} is outside the range [0, 255],
     *                                  or {@code alpha} is outside the range [0.0, 1.0] or not a number
     */
    public RgbaColor {
        checkComponent("red", red);
        checkComponent("green", green);
        checkComponent("blue", blue);
        if (Double.isNaN(alpha) || (alpha < 0.0d) || (alpha > ALPHA_OPAQUE)) {
            throw new IllegalArgumentException("alpha must be in [0.0, 1.0], but was: " + alpha);
        }
    }

    /**
     * Returns an opaque color.
     *
     * @param red   red component in the range [0, 255]
     * @param green green component in the range [0, 255]
     * @param blue  blue component in the range [0, 255]
     * @return the color with an alpha of {@code 1.0}
     * @throws IllegalArgumentException if a component is outside the range [0, 255]
     */
    public static RgbaColor of(int red, int green, int blue) {
        return new RgbaColor(red, green, blue, ALPHA_OPAQUE);
    }

    /**
     * Parses an opaque color in hex notation.
     *
     * @param hex color as {@code #rrggbb}, in uppercase or lowercase
     * @return the color with an alpha of {@code 1.0}
     * @throws IllegalArgumentException if {@code hex} does not have the format {@code #rrggbb}
     */
    public static RgbaColor parseHex(String hex) {
        return parseHex(hex, ALPHA_OPAQUE);
    }

    /**
     * Parses a color in hex notation and combines it with an alpha value.
     *
     * @param hex   color as {@code #rrggbb}, in uppercase or lowercase
     * @param alpha opacity in the range [0.0, 1.0]
     * @return the color with the given alpha
     * @throws IllegalArgumentException if {@code hex} does not have the format {@code #rrggbb}, or {@code alpha} is
     *                                  outside the range [0.0, 1.0] or not a number
     */
    public static RgbaColor parseHex(String hex, double alpha) {
        if (!HEX_PATTERN.matcher(hex).matches()) {
            throw new IllegalArgumentException("hex must have the format #rrggbb, but was: " + hex);
        }
        return new RgbaColor(
                HexFormat.fromHexDigits(hex, 1, 3),
                HexFormat.fromHexDigits(hex, 3, 5),
                HexFormat.fromHexDigits(hex, 5, 7),
                alpha);
    }

    private static void checkComponent(String name, int value) {
        if ((value < 0) || (value > COMPONENT_MAX)) {
            throw new IllegalArgumentException(name + " must be in [0, " + COMPONENT_MAX + "], but was: " + value);
        }
    }

}
