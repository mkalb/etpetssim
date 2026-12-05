package de.mkalb.etpetssim.ui;

import de.mkalb.etpetssim.core.AppLogger;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class InputIntegerIntervalPropertyTest {

    private static final int MIN_VALUE = 0;
    private static final int MAX_VALUE = 20;
    private static final int STEP = 5;
    private static final int INITIAL_LOWER = 5;
    private static final int INITIAL_UPPER = 15;
    private static final int OFF_STEP_LOW = 11;
    private static final int OFF_STEP_MID = 14;
    private static final int EXPECTED_STEP_MID = 15;
    private static final int ABOVE_MAX = 25;
    private static final int BELOW_MIN = -5;

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
    }

    private static InputIntegerIntervalProperty createProperty() {
        return InputIntegerIntervalProperty.of(INITIAL_LOWER, INITIAL_UPPER, MIN_VALUE, MAX_VALUE, STEP);
    }

    private static InputIntegerIntervalProperty createRecord(int lower, int upper, int min, int max, int step) {
        return new InputIntegerIntervalProperty(new SimpleIntegerProperty(lower), new SimpleIntegerProperty(upper), min,
                max, step);
    }

    @Test
    void testRecord() {
        IntegerProperty lowerProperty = new SimpleIntegerProperty(INITIAL_LOWER);
        IntegerProperty upperProperty = new SimpleIntegerProperty(INITIAL_UPPER);

        InputIntegerIntervalProperty property = new InputIntegerIntervalProperty(lowerProperty, upperProperty,
                MIN_VALUE, MAX_VALUE, STEP);

        assertAll(
                () -> assertSame(lowerProperty, property.lowerProperty()),
                () -> assertSame(upperProperty, property.upperProperty()),
                () -> assertEquals(MIN_VALUE, property.min()),
                () -> assertEquals(MAX_VALUE, property.max()),
                () -> assertEquals(STEP, property.step()),
                () -> assertEquals(MIN_VALUE,
                        createRecord(MIN_VALUE, MAX_VALUE, MIN_VALUE, MAX_VALUE, STEP).getLower()),
                () -> assertEquals(MAX_VALUE,
                        createRecord(MIN_VALUE, MAX_VALUE, MIN_VALUE, MAX_VALUE, STEP).getUpper()),
                () -> assertEquals(INITIAL_LOWER,
                        createRecord(INITIAL_LOWER, INITIAL_LOWER, MIN_VALUE, MAX_VALUE, STEP).getUpper())
        );
    }

    @Test
    void testConstructorRejectsInvalidBounds() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(MIN_VALUE, MIN_VALUE, MIN_VALUE, MIN_VALUE, STEP)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(INITIAL_LOWER, INITIAL_UPPER, MIN_VALUE, MAX_VALUE, 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(INITIAL_LOWER, INITIAL_UPPER, MIN_VALUE, MAX_VALUE + 1, STEP))
        );
    }

    @Test
    void testConstructorRejectsInvalidValues() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(OFF_STEP_MID, INITIAL_UPPER, MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(INITIAL_LOWER, OFF_STEP_MID, MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(BELOW_MIN, INITIAL_UPPER, MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> createRecord(INITIAL_LOWER, ABOVE_MAX, MIN_VALUE, MAX_VALUE, STEP))
        );
    }

    @Test
    void testConstructorRejectsLowerAboveUpper() {
        assertThrows(IllegalArgumentException.class,
                () -> createRecord(INITIAL_UPPER, INITIAL_LOWER, MIN_VALUE, MAX_VALUE, STEP));
    }

    @Test
    void testOf() {
        InputIntegerIntervalProperty property = createProperty();

        assertAll(
                () -> assertEquals(INITIAL_LOWER, property.getLower()),
                () -> assertEquals(INITIAL_UPPER, property.getUpper()),
                () -> assertEquals(MIN_VALUE, property.min()),
                () -> assertEquals(MAX_VALUE, property.max()),
                () -> assertEquals(STEP, property.step())
        );
    }

    @Test
    void testOfRejectsInvalidArguments() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> InputIntegerIntervalProperty.of(INITIAL_UPPER, INITIAL_LOWER, MIN_VALUE, MAX_VALUE,
                                STEP)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> InputIntegerIntervalProperty.of(INITIAL_LOWER, ABOVE_MAX, MIN_VALUE, MAX_VALUE, STEP))
        );
    }

    @Test
    void testIsInvalidInterval() {
        assertAll(
                () -> assertFalse(InputIntegerIntervalProperty.isInvalidInterval(MIN_VALUE, MAX_VALUE, MIN_VALUE,
                        MAX_VALUE, STEP)),
                () -> assertFalse(InputIntegerIntervalProperty.isInvalidInterval(INITIAL_LOWER, INITIAL_LOWER,
                        MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertTrue(InputIntegerIntervalProperty.isInvalidInterval(INITIAL_UPPER, INITIAL_LOWER,
                        MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertTrue(InputIntegerIntervalProperty.isInvalidInterval(OFF_STEP_LOW, INITIAL_UPPER,
                        MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertTrue(InputIntegerIntervalProperty.isInvalidInterval(INITIAL_LOWER, OFF_STEP_MID,
                        MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertTrue(InputIntegerIntervalProperty.isInvalidInterval(BELOW_MIN, INITIAL_UPPER,
                        MIN_VALUE, MAX_VALUE, STEP)),
                () -> assertTrue(InputIntegerIntervalProperty.isInvalidInterval(INITIAL_LOWER, ABOVE_MAX,
                        MIN_VALUE, MAX_VALUE, STEP))
        );
    }

    @Test
    void testAsStringBinding() {
        InputIntegerIntervalProperty property = createProperty();

        var binding = property.asStringBinding("%1$d - %2$d");
        String initialBinding = binding.get();
        property.setUpper(MAX_VALUE);
        String afterUpperChange = binding.get();
        property.setLower(MIN_VALUE);

        assertAll(
                () -> assertEquals("5 - 15", initialBinding),
                () -> assertEquals("5 - 20", afterUpperChange),
                () -> assertEquals("0 - 20", binding.get()),
                () -> assertEquals("Age", property.asStringBinding("Age").get())
        );
    }

    @Test
    void testSetLower() {
        InputIntegerIntervalProperty property = createProperty();

        property.setLower(INITIAL_UPPER);

        assertAll(
                () -> assertEquals(INITIAL_UPPER, property.getLower()),
                () -> assertEquals(INITIAL_UPPER, property.getUpper())
        );
    }

    @Test
    void testSetLowerAcceptsInvalidValue() {
        InputIntegerIntervalProperty property = createProperty();

        property.setLower(BELOW_MIN);
        int belowMin = property.getLower();
        property.setLower(INITIAL_UPPER + STEP);

        assertAll(
                () -> assertEquals(BELOW_MIN, belowMin),
                () -> assertEquals(INITIAL_UPPER + STEP, property.getLower())
        );
    }

    @Test
    void testSetUpper() {
        InputIntegerIntervalProperty property = createProperty();

        property.setUpper(INITIAL_LOWER);

        assertAll(
                () -> assertEquals(INITIAL_LOWER, property.getLower()),
                () -> assertEquals(INITIAL_LOWER, property.getUpper())
        );
    }

    @Test
    void testSetUpperAcceptsInvalidValue() {
        InputIntegerIntervalProperty property = createProperty();

        property.setUpper(ABOVE_MAX);
        int aboveMax = property.getUpper();
        property.setUpper(INITIAL_LOWER - STEP);

        assertAll(
                () -> assertEquals(ABOVE_MAX, aboveMax),
                () -> assertEquals(INITIAL_LOWER - STEP, property.getUpper())
        );
    }

    @Test
    void testAdjustValue() {
        InputIntegerIntervalProperty property = createProperty();

        assertAll(
                () -> assertEquals(MIN_VALUE, property.adjustValue(MIN_VALUE)),
                // The other value of the interval does not limit the result.
                () -> assertEquals(MAX_VALUE, property.adjustValue(MAX_VALUE)),
                () -> assertEquals(10, property.adjustValue(OFF_STEP_LOW)),
                () -> assertEquals(EXPECTED_STEP_MID, property.adjustValue(OFF_STEP_MID)),
                () -> assertEquals(MAX_VALUE, property.adjustValue(ABOVE_MAX)),
                () -> assertEquals(MIN_VALUE, property.adjustValue(BELOW_MIN))
        );
    }

}
