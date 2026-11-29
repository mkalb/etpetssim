package de.mkalb.etpetssim.simulations.langton.viewmodel;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConfig;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonMovementRules;
import javafx.beans.property.SimpleObjectProperty;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class LangtonConfigViewModelTest {

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
    }

    private static LangtonConfigViewModel createViewModel(CellShape cellShape) {
        LangtonConfigViewModel viewModel = new LangtonConfigViewModel(
                new SimpleObjectProperty<>(SimulationState.READY));
        viewModel.cellShapeProperty().property().setValue(cellShape);
        return viewModel;
    }

    @Test
    void testCreateConfig() {
        LangtonConfigViewModel viewModel = createViewModel(CellShape.HEXAGON);
        viewModel.ruleProperty().stringProperty().set("r2nl");

        LangtonConfig config = viewModel.createConfig();

        assertAll(
                () -> assertTrue(config.isValid()),
                () -> assertEquals(CellShape.HEXAGON, config.cellShape()),
                () -> assertEquals(LangtonMovementRules.parse("R2NL"), config.movementRules()),
                () -> assertEquals("R2NL", viewModel.ruleProperty().stringProperty().get())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "RL,      SQUARE,   false",
            "CFB,     SQUARE,   false",
            "L2R2NU,  HEXAGON,  false",
            "RLU,     TRIANGLE, false",
            "'',      SQUARE,   true",
            "R,       SQUARE,   true",
            "RX,      SQUARE,   true",
            "RLN,     TRIANGLE, true",
            "R2L,     TRIANGLE, true"
    })
    void testIsRuleStringInvalid(String ruleString, CellShape cellShape, boolean expectedIssues) {
        LangtonConfigViewModel viewModel = createViewModel(cellShape);

        viewModel.ruleProperty().stringProperty().set(ruleString);

        assertEquals(expectedIssues, viewModel.hasConfigValidationIssuesProperty().get());
    }

    @Test
    void testIsRuleStringInvalidAfterCellShapeChange() {
        LangtonConfigViewModel viewModel = createViewModel(CellShape.SQUARE);
        viewModel.ruleProperty().stringProperty().set("RNL");
        boolean issuesForSquare = viewModel.hasConfigValidationIssuesProperty().get();

        viewModel.cellShapeProperty().property().setValue(CellShape.TRIANGLE);

        assertAll(
                () -> assertFalse(issuesForSquare),
                () -> assertTrue(viewModel.hasConfigValidationIssuesProperty().get()),
                () -> assertFalse(viewModel.configValidationMessageProperty().get().isEmpty())
        );
    }

}
