package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLogger;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * Represents an integer interval of a lower and an upper value with a common range and step size.
 *
 * <p>Encapsulates two {@link IntegerProperty} values and enforces value constraints:
 * <ul>
 *   <li>Both values must be between {@code min} and {@code max} (inclusive).</li>
 *   <li>Both values must be a multiple of {@code step} starting from {@code min}.</li>
 *   <li>The lower value must not be greater than the upper value; equal values form an interval of one value.</li>
 * </ul>
 *
 * <p>Use {@link #of(int, int, int, int, int)} to create instances with validation.
 *
 * <p>The record wraps the given properties without copying them; bindings and listeners on the properties stay
 * effective.
 *
 * @param lowerProperty the underlying {@link IntegerProperty} of the lower value
 * @param upperProperty the underlying {@link IntegerProperty} of the upper value
 * @param min           the minimum allowed value (inclusive)
 * @param max           the maximum allowed value (inclusive)
 * @param step          the step size for valid values
 */
public record InputIntegerIntervalProperty(
        IntegerProperty lowerProperty,
        IntegerProperty upperProperty,
        int min,
        int max,
        int step) {

    /**
     * Creates an input interval property with a range and step size.
     *
     * @throws IllegalArgumentException if {@code min} is not less than {@code max}, if {@code step} is not positive,
     *                                  if {@code max - min} is not divisible by {@code step}, if the value of
     *                                  {@code lowerProperty} or {@code upperProperty} is not valid, or if the lower
     *                                  value is greater than the upper value
     */
    public InputIntegerIntervalProperty {
        InputIntegerProperty.checkBounds(min, max, step);
        if (isInvalidInterval(lowerProperty.get(), upperProperty.get(), min, max, step)) {
            throw new IllegalArgumentException("lower and upper must be in [min, max], multiples of step from min, "
                    + "and lower <= upper, but was: lower=" + lowerProperty.get() + ", upper=" + upperProperty.get()
                    + ", min=" + min + ", max=" + max + ", step=" + step);
        }
    }

    /**
     * Creates a new {@code InputIntegerIntervalProperty} with the specified initial values, range, and step.
     *
     * <p>Validation is performed by the canonical constructor. The created properties log an invalid later value,
     * including a lower value greater than the upper value, via {@link AppLogger} and still set it. To move the
     * interval beyond its current bounds, set the value on that side first (e.g., the upper value before the lower
     * value to move it up); otherwise, the intermediate interval is logged as invalid.
     *
     * @param initialLower the initial lower value
     * @param initialUpper the initial upper value
     * @param min          the minimum allowed value
     * @param max          the maximum allowed value
     * @param step         the step size
     * @return a new {@code InputIntegerIntervalProperty}
     * @throws IllegalArgumentException if any argument is invalid
     */
    public static InputIntegerIntervalProperty of(int initialLower, int initialUpper, int min, int max, int step) {
        var values = new LoggingIntervalValues(initialLower, initialUpper, min, max, step);
        return new InputIntegerIntervalProperty(values.lower, values.upper, min, max, step);
    }

    /**
     * Checks if an interval is invalid for the given range and step.
     *
     * @param lower the lower value to check
     * @param upper the upper value to check
     * @param min   the minimum allowed value
     * @param max   the maximum allowed value
     * @param step  the step size
     * @return {@code true} if a value is invalid or {@code lower} is greater than {@code upper}, {@code false}
     * otherwise
     */
    static boolean isInvalidInterval(int lower, int upper, int min, int max, int step) {
        return InputIntegerProperty.isInvalidValue(lower, min, max, step)
                || InputIntegerProperty.isInvalidValue(upper, min, max, step)
                || (lower > upper);
    }

    /**
     * Returns a {@link StringBinding} for both values using the given format.
     *
     * <p>The format receives the lower value as the first argument ({@code %1$d}) and the upper value as the second
     * argument ({@code %2$d}).
     *
     * @param format the format string
     * @return a {@link StringBinding} representing both values
     */
    public StringBinding asStringBinding(String format) {
        return Bindings.createStringBinding(() -> String.format(format, lowerProperty.get(), upperProperty.get()),
                lowerProperty, upperProperty);
    }

    public int getLower() {
        return lowerProperty.get();
    }

    /**
     * Sets the lower value.
     *
     * <p>An invalid value, including one greater than the upper value, is logged via {@link AppLogger} and still set,
     * if this instance was created by a factory method.
     *
     * @param value the value to set
     */
    public void setLower(int value) {
        lowerProperty.set(value);
    }

    public int getUpper() {
        return upperProperty.get();
    }

    /**
     * Sets the upper value.
     *
     * <p>An invalid value, including one less than the lower value, is logged via {@link AppLogger} and still set,
     * if this instance was created by a factory method.
     *
     * @param value the value to set
     */
    public void setUpper(int value) {
        upperProperty.set(value);
    }

    /**
     * Clamps a value to the range and rounds it to the nearest multiple of {@code step} starting from {@code min}.
     * If the value is exactly between two multiples, the lower one is chosen.
     *
     * <p>The result is not limited by the other value of the interval.
     *
     * @param newValue the value to adjust
     * @return the adjusted value
     */
    public int adjustValue(int newValue) {
        return InputIntegerProperty.adjustValue(newValue, min, max, step);
    }

    /**
     * Holds the two properties created by {@link #of(int, int, int, int, int)}, so that each one can check its new
     * value against the other one.
     */
    private static final class LoggingIntervalValues {

        private final IntegerProperty lower;
        private final IntegerProperty upper;

        @SuppressWarnings("ClassNestingDepth")
        private LoggingIntervalValues(int initialLower, int initialUpper, int min, int max, int step) {
            lower = new SimpleIntegerProperty(initialLower) {
                @Override
                public void set(int newValue) {
                    // Qualified access, because upper is assigned after this property; set is called only later.
                    logIfInvalid(newValue, LoggingIntervalValues.this.upper.get(), min, max, step);
                    // The value is set even if it is invalid.
                    super.set(newValue);
                }
            };
            upper = new SimpleIntegerProperty(initialUpper) {
                @Override
                public void set(int newValue) {
                    logIfInvalid(lower.get(), newValue, min, max, step);
                    // The value is set even if it is invalid.
                    super.set(newValue);
                }
            };
        }

        private static void logIfInvalid(int lower, int upper, int min, int max, int step) {
            if (isInvalidInterval(lower, upper, min, max, step)) {
                AppLogger.errorf("InputIntegerIntervalProperty: Invalid interval set: lower=%d, upper=%d, min=%d, "
                        + "max=%d, step=%d", lower, upper, min, max, step);
            }
        }

    }

}
