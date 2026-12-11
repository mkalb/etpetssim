package de.mkalb.etpetssim.simulations.langton.viewmodel;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonRulePresetHexagon;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonRulePresetSquare;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonRulePresetTriangle;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static de.mkalb.etpetssim.simulations.langton.model.LangtonConstraints.MOVEMENT_RULES_DEFAULT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Execution(ExecutionMode.SAME_THREAD)
final class LangtonRulePropertyTest {

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
    }

    @Test
    void testConstructor() {
        LangtonRuleProperty ruleProperty = new LangtonRuleProperty();

        assertAll(
                () -> assertEquals(MOVEMENT_RULES_DEFAULT, ruleProperty.stringProperty().get()),
                () -> assertEquals("", ruleProperty.labelProperty().get()),
                () -> assertEquals(LangtonRulePresetTriangle.EMPTY,
                        ruleProperty.presetTriangleProperty().property().getValue()),
                () -> assertEquals(LangtonRulePresetSquare.EMPTY,
                        ruleProperty.presetSquareProperty().property().getValue()),
                () -> assertEquals(LangtonRulePresetHexagon.EMPTY,
                        ruleProperty.presetHexagonProperty().property().getValue())
        );
    }

    @SuppressWarnings("SpellCheckingInspection")
    @ParameterizedTest
    @CsvSource({
            "RL,          SQUARE,   RL",
            "' lr2 ',     SQUARE,   LR2",
            "CFBL1R1,     HEXAGON,  NNULR",
            "RLU,         TRIANGLE, RLU"
    })
    void testComputeRuleAndUpdateProperties(String input, CellShape cellShape, String expectedRuleString) {
        LangtonRuleProperty ruleProperty = new LangtonRuleProperty();
        ruleProperty.stringProperty().set(input);

        LangtonMovementRules rules = ruleProperty.computeRuleAndUpdateProperties(cellShape);

        assertAll(
                () -> assertEquals(LangtonMovementRules.parse(expectedRuleString), rules),
                () -> assertEquals(expectedRuleString, ruleProperty.stringProperty().get()),
                () -> assertEquals(expectedRuleString, ruleProperty.labelProperty().get())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "'',     SQUARE",
            "R,      SQUARE",
            "RX,     SQUARE",
            "RLN,    TRIANGLE",
            "RL2,    TRIANGLE"
    })
    void testComputeRuleAndUpdatePropertiesReturnsDefaultForInvalidInput(String input, CellShape cellShape) {
        LangtonRuleProperty ruleProperty = new LangtonRuleProperty();
        ruleProperty.stringProperty().set(input);

        LangtonMovementRules rules = ruleProperty.computeRuleAndUpdateProperties(cellShape);

        assertAll(
                () -> assertEquals(LangtonMovementRules.parse(MOVEMENT_RULES_DEFAULT), rules),
                () -> assertEquals(MOVEMENT_RULES_DEFAULT, ruleProperty.stringProperty().get()),
                () -> assertEquals(MOVEMENT_RULES_DEFAULT, ruleProperty.labelProperty().get())
        );
    }

    @Test
    void testApplyPreset() {
        LangtonRuleProperty ruleProperty = new LangtonRuleProperty();
        ruleProperty.labelProperty().set("RL");

        ruleProperty.presetSquareProperty().property().setValue(LangtonRulePresetSquare.RLR);
        String squareRuleString = ruleProperty.stringProperty().get();
        ruleProperty.presetHexagonProperty().property().setValue(LangtonRulePresetHexagon.R2RR);
        String hexagonRuleString = ruleProperty.stringProperty().get();
        ruleProperty.presetTriangleProperty().property().setValue(LangtonRulePresetTriangle.URR);
        String triangleRuleString = ruleProperty.stringProperty().get();

        assertAll(
                () -> assertEquals(LangtonRulePresetSquare.RLR.ruleString(), squareRuleString),
                () -> assertEquals(LangtonRulePresetHexagon.R2RR.ruleString(), hexagonRuleString),
                () -> assertEquals(LangtonRulePresetTriangle.URR.ruleString(), triangleRuleString),
                () -> assertEquals("", ruleProperty.labelProperty().get())
        );
    }

    @Test
    void testApplyPresetReappliesSelectedPreset() {
        LangtonRuleProperty ruleProperty = new LangtonRuleProperty();
        ruleProperty.presetSquareProperty().property().setValue(LangtonRulePresetSquare.RLR);
        ruleProperty.stringProperty().set("RL");

        ruleProperty.applyPreset(LangtonRulePresetSquare.RLR);

        assertEquals(LangtonRulePresetSquare.RLR.ruleString(), ruleProperty.stringProperty().get());
    }

    @Test
    void testApplyPresetKeepsRuleTextForEmptyPreset() {
        LangtonRuleProperty ruleProperty = new LangtonRuleProperty();
        ruleProperty.presetSquareProperty().property().setValue(LangtonRulePresetSquare.RLR);
        ruleProperty.stringProperty().set("RL");
        ruleProperty.labelProperty().set("RL");

        ruleProperty.presetSquareProperty().property().setValue(LangtonRulePresetSquare.EMPTY);

        assertAll(
                () -> assertEquals("RL", ruleProperty.stringProperty().get()),
                () -> assertEquals("RL", ruleProperty.labelProperty().get())
        );
    }

}
