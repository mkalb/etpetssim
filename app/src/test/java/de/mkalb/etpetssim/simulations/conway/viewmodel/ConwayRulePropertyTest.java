package de.mkalb.etpetssim.simulations.conway.viewmodel;

import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetHexagon;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetSquare;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetSquareEdges;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetTriangle;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetTriangleEdges;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayTransitionRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ConwayRulePropertyTest {

    private static List<ConwayTransitionRules> recordRules(ConwayRuleProperty ruleProperty) {
        List<ConwayTransitionRules> recordedRules = new ArrayList<>();
        ruleProperty.setRulesChangedListener(recordedRules::add);
        return recordedRules;
    }

    @Test
    void testConstructor() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();

        assertAll(
                () -> assertEquals("", ruleProperty.stringProperty().get()),
                () -> assertEquals("", ruleProperty.labelProperty().get()),
                () -> assertEquals(ConwayRulePresetTriangle.EMPTY,
                        ruleProperty.presetTriangleProperty().property().getValue()),
                () -> assertEquals(ConwayRulePresetTriangleEdges.EMPTY,
                        ruleProperty.presetTriangleEdgesProperty().property().getValue()),
                () -> assertEquals(ConwayRulePresetSquare.EMPTY,
                        ruleProperty.presetSquareProperty().property().getValue()),
                () -> assertEquals(ConwayRulePresetSquareEdges.EMPTY,
                        ruleProperty.presetSquareEdgesProperty().property().getValue()),
                () -> assertEquals(ConwayRulePresetHexagon.EMPTY,
                        ruleProperty.presetHexagonProperty().property().getValue())
        );
    }

    @Test
    void testSetRulesChangedListener() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.stringProperty().set("23/3");
        ruleProperty.stringProperty().set("B36/S23");

        assertEquals(List.of(ConwayTransitionRules.parse("23/3"), ConwayTransitionRules.parse("23/36")),
                recordedRules);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "23", "B3/23", "2 3/3"})
    void testSetRulesChangedListenerIgnoresBlankAndInvalidInput(String input) {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        ruleProperty.stringProperty().set("1/1");
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.stringProperty().set(input);

        assertTrue(recordedRules.isEmpty());
    }

    @Test
    void testSetRulesChangedListenerReplacesPreviousListener() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        List<ConwayTransitionRules> firstRecordedRules = recordRules(ruleProperty);
        List<ConwayTransitionRules> secondRecordedRules = recordRules(ruleProperty);

        ruleProperty.stringProperty().set("23/3");

        assertAll(
                () -> assertTrue(firstRecordedRules.isEmpty()),
                () -> assertEquals(List.of(ConwayTransitionRules.parse("23/3")), secondRecordedRules)
        );
    }

    @Test
    void testPresetProperties() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.presetSquareProperty().property().setValue(ConwayRulePresetSquare.HIGHLIFE);
        String squareRuleString = ruleProperty.stringProperty().get();
        ruleProperty.presetHexagonProperty().property().setValue(ConwayRulePresetHexagon.HEX_LIFE);
        String hexagonRuleString = ruleProperty.stringProperty().get();
        ruleProperty.presetTriangleProperty().property().setValue(ConwayRulePresetTriangle.TRI_25_3);
        String triangleRuleString = ruleProperty.stringProperty().get();
        ruleProperty.presetTriangleEdgesProperty().property().setValue(ConwayRulePresetTriangleEdges.TRI_SNOWFLAKE);
        String triangleEdgesRuleString = ruleProperty.stringProperty().get();
        ruleProperty.presetSquareEdgesProperty().property().setValue(ConwayRulePresetSquareEdges.ULAM_WARBURTON);
        String squareEdgesRuleString = ruleProperty.stringProperty().get();

        assertAll(
                () -> assertEquals(ConwayRulePresetSquare.HIGHLIFE.ruleString(), squareRuleString),
                () -> assertEquals(ConwayRulePresetHexagon.HEX_LIFE.ruleString(), hexagonRuleString),
                () -> assertEquals(ConwayRulePresetTriangle.TRI_25_3.ruleString(), triangleRuleString),
                () -> assertEquals(ConwayRulePresetTriangleEdges.TRI_SNOWFLAKE.ruleString(), triangleEdgesRuleString),
                () -> assertEquals(ConwayRulePresetSquareEdges.ULAM_WARBURTON.ruleString(), squareEdgesRuleString),
                () -> assertEquals(List.of(
                        ConwayTransitionRules.parse(squareRuleString),
                        ConwayTransitionRules.parse(hexagonRuleString),
                        ConwayTransitionRules.parse(triangleRuleString),
                        ConwayTransitionRules.parse(triangleEdgesRuleString),
                        ConwayTransitionRules.parse(squareEdgesRuleString)), recordedRules)
        );
    }

    @Test
    void testPresetPropertiesNotifyForUnchangedRuleText() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        ruleProperty.stringProperty().set(ConwayRulePresetSquare.HIGHLIFE.ruleString());
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.presetSquareProperty().property().setValue(ConwayRulePresetSquare.HIGHLIFE);

        assertEquals(List.of(ConwayTransitionRules.parse(ConwayRulePresetSquare.HIGHLIFE.ruleString())),
                recordedRules);
    }

    @Test
    void testPresetPropertiesKeepTextForEmptyPreset() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        ruleProperty.presetSquareProperty().property().setValue(ConwayRulePresetSquare.HIGHLIFE);
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.presetSquareProperty().property().setValue(ConwayRulePresetSquare.EMPTY);

        assertAll(
                () -> assertEquals(ConwayRulePresetSquare.HIGHLIFE.ruleString(), ruleProperty.stringProperty().get()),
                () -> assertTrue(recordedRules.isEmpty())
        );
    }

    @Test
    void testApplyRuleText() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.applyRuleText("B36/S23");

        assertAll(
                () -> assertEquals("B36/S23", ruleProperty.stringProperty().get()),
                () -> assertEquals(List.of(ConwayTransitionRules.parse("23/36")), recordedRules)
        );
    }

    @Test
    void testApplyRuleTextNotifiesForUnchangedText() {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        ruleProperty.stringProperty().set("23/3");
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.applyRuleText("23/3");
        ruleProperty.applyRuleText("23/3");

        assertEquals(List.of(ConwayTransitionRules.parse("23/3"), ConwayTransitionRules.parse("23/3")),
                recordedRules);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void testApplyRuleTextKeepsTextForBlankText(String input) {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        ruleProperty.stringProperty().set("23/3");
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.applyRuleText(input);

        assertAll(
                () -> assertEquals("23/3", ruleProperty.stringProperty().get()),
                () -> assertTrue(recordedRules.isEmpty())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"23", "B3/23"})
    void testApplyRuleTextIgnoresInvalidInput(String input) {
        ConwayRuleProperty ruleProperty = new ConwayRuleProperty();
        ruleProperty.stringProperty().set(input);
        List<ConwayTransitionRules> recordedRules = recordRules(ruleProperty);

        ruleProperty.applyRuleText(input);

        assertTrue(recordedRules.isEmpty());
    }

}
