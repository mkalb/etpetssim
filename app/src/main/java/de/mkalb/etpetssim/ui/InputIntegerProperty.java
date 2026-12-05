package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLogger;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * Represents an integer property with a defined range and step size.
 *
 * <p>Encapsulates an {@link IntegerProperty} and enforces value constraints:
 * <ul>
 *   <li>The value must be between {@code min} and {@code max} (inclusive).</li>
 *   <li>The value must be a multiple of {@code step} starting from {@code min}.</li>
 * </ul>
 *
 * <p>Use {@link #of(int, int, int, int)} to create instances with validation.
 *
 * <p>The record wraps the given property without copying it; bindings and listeners on the property stay effective.
 *
 * @param property the underlying {@link IntegerProperty}
 * @param min      the minimum allowed value (inclusive)
 * @param max      the maximum allowed value (inclusive)
 * @param step     the step size for valid values
 */
public record InputIntegerProperty(IntegerProperty property, int min, int max, int step) {

    /**
     * Creates an input property with a range and step size.
     *
     * @throws IllegalArgumentException if {@code min} is not less than {@code max}, if {@code step} is not positive,
     *                                  if {@code max - min} is not divisible by {@code step}, or if the value of
     *                                  {@code property} is not valid
     */
    public InputIntegerProperty {
        checkBounds(min, max, step);
        if (isInvalidValue(property.get(), min, max, step)) {
            throw new IllegalArgumentException("property value must be in [min, max] and a multiple of step from min, "
                    + "but was: value=" + property.get() + ", min=" + min + ", max=" + max + ", step=" + step);
        }
    }

    /**
     * Creates a new {@code InputIntegerProperty} with the specified initial value, range, and step.
     *
     * <p>Validation is performed by the canonical constructor.
     *
     * @param initialValue the initial value
     * @param min          the minimum allowed value
     * @param max          the maximum allowed value
     * @param step         the step size
     * @return a new {@code InputIntegerProperty}
     * @throws IllegalArgumentException if any argument is invalid
     */
    public static InputIntegerProperty of(int initialValue, int min, int max, int step) {
        var property = new SimpleIntegerProperty(initialValue) {
            @Override
            public void set(int newValue) {
                if (isInvalidValue(newValue, min, max, step)) {
                    AppLogger.errorf("InputIntegerProperty: Invalid value set: %d, min: %d, max: %d, step: %d",
                            newValue, min, max, step);
                }
                // The value is set even if it is invalid.
                super.set(newValue);
            }
        };
        return new InputIntegerProperty(property, min, max, step);
    }

    /**
     * Checks the range and step of an integer input.
     *
     * @param min  the minimum allowed value
     * @param max  the maximum allowed value
     * @param step the step size
     * @throws IllegalArgumentException if {@code min} is not less than {@code max}, if {@code step} is not positive,
     *                                  or if {@code max - min} is not divisible by {@code step}
     */
    static void checkBounds(int min, int max, int step) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be < max, but was: min=" + min + ", max=" + max);
        }
        if (step <= 0) {
            throw new IllegalArgumentException("step must be > 0, but was: " + step);
        }
        if ((((long) max - min) % step) != 0) {
            throw new IllegalArgumentException("max - min must be a multiple of step, but was: min=" + min
                    + ", max=" + max + ", step=" + step);
        }
    }

    /**
     * Checks if a value is invalid for the given range and step.
     *
     * @param value the value to check
     * @param min   the minimum allowed value
     * @param max   the maximum allowed value
     * @param step  the step size
     * @return {@code true} if the value is invalid, {@code false} otherwise
     */
    static boolean isInvalidValue(int value, int min, int max, int step) {
        return (value < min) || (value > max) || ((((long) value - min) % step) != 0);
    }

    /**
     * Clamps a value to the given range and rounds it to the nearest multiple of {@code step} starting from
     * {@code min}. If the value is exactly between two multiples, the lower one is chosen.
     *
     * @param newValue the value to adjust
     * @param min      the minimum allowed value
     * @param max      the maximum allowed value
     * @param step     the step size
     * @return the adjusted value
     */
    static int adjustValue(int newValue, int min, int max, int step) {
        int clamped = Math.clamp(newValue, min, max);
        long delta = (long) clamped - min;
        long lowerOffset = (delta / step) * step;
        long upperOffset = Math.min(lowerOffset + step, (long) max - min);

        if ((delta - lowerOffset) <= (upperOffset - delta)) {
            return Math.toIntExact(min + lowerOffset);
        }
        return Math.toIntExact(min + upperOffset);
    }

    /**
     * Returns the property as an {@link ObjectProperty}.
     *
     * <p>Each call returns a new wrapper that is bidirectionally bound to the property. JavaFX holds such bindings
     * only weakly, so the caller must keep the wrapper referenced as long as it uses it, e.g., for a listener.
     *
     * @return the property as an {@link ObjectProperty}
     */
    public ObjectProperty<Integer> asObjectProperty() {
        return property.asObject();
    }

    /**
     * Returns a {@link StringBinding} for the property using the given format.
     *
     * @param format the format string
     * @return a {@link StringBinding} representing the property value
     */
    public StringBinding asStringBinding(String format) {
        return property.asString(format);
    }

    public int getValue() {
        return property.get();
    }

    /**
     * Sets the property value.
     *
     * <p>An invalid value is logged via {@link AppLogger} and still set, if this instance was created by a factory
     * method.
     *
     * @param value the value to set
     */
    public void setValue(int value) {
        property.set(value);
    }

    /**
     * Clamps a value to the range and rounds it to the nearest multiple of {@code step} starting from {@code min}.
     * If the value is exactly between two multiples, the lower one is chosen.
     *
     * @param newValue the value to adjust
     * @return the adjusted value
     */
    public int adjustValue(int newValue) {
        return adjustValue(newValue, min, max, step);
    }

}
