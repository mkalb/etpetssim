package de.mkalb.etpetssim.simulations.conway.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.neighborhood.NeighborhoodMode;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePreset;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetSquareEdges;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetTriangle;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayRulePresetTriangleEdges;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayTransitionRules;
import de.mkalb.etpetssim.simulations.conway.viewmodel.ConwayConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Execution(ExecutionMode.SAME_THREAD)
final class ConwayConfigViewTest {

    private static final String HINT_KEY_SINGLE_CELL = "conway.config.alivepercent.hint.singlecell";
    private static final String LABEL_KEY_BIRTH = "conway.config.rules.birth";
    private static final String LABEL_KEY_SURVIVE = "conway.config.rules.survive";

    @BeforeAll
    static void setUpBeforeAll() {
        AppLogger.initializeForTesting();
        if (!AppLocalization.isInitialized()) {
            AppLocalization.initialize("en_US", Locale.US);
        }
        FXTestSupport.ensureStarted();
    }

    private static ComboBox<?> visiblePresetComboBox(Scene scene) {
        List<ComboBox<?>> comboBoxes = scene.getRoot().lookupAll(".combo-box").stream()
                .filter(Node::isVisible)
                .<ComboBox<?>>map(node -> (ComboBox<?>) node)
                .filter(comboBox -> comboBox.getItems().getFirst() instanceof ConwayRulePreset)
                .toList();
        assertEquals(1, comboBoxes.size());
        return comboBoxes.getFirst();
    }

    private static GridPane transitionRulesPane(Region configRegion) {
        Scene scene = new Scene(configRegion);
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        return assertInstanceOf(GridPane.class,
                scene.lookup("." + ConwayStyleClasses.CONWAY_TRANSITIONRULES_GRIDPANE));
    }

    private static Stream<String> createRowTexts(String rowKey) {
        return IntStream.rangeClosed(ConwayTransitionRules.MIN_NEIGHBOR_COUNT, ConwayTransitionRules.MAX_NEIGHBOR_COUNT)
                .mapToObj(count -> AppLocalization.getText(rowKey) + " " + count);
    }

    @Test
    void testBuildConfigRegionSetsAccessibleTextsOfRuleCheckBoxes() {
        FXTestSupport.runAndWait(() -> {
            var viewModel = new ConwayConfigViewModel(new SimpleObjectProperty<>(SimulationState.READY));
            List<String> expectedTexts = Stream.concat(
                    createRowTexts(LABEL_KEY_SURVIVE),
                    createRowTexts(LABEL_KEY_BIRTH)).toList();

            Region configRegion = new ConwayConfigView(viewModel).buildConfigRegion();
            List<String> accessibleTexts = transitionRulesPane(configRegion).getChildren().stream()
                    .filter(CheckBox.class::isInstance)
                    .map(Node::getAccessibleText)
                    .toList();

            assertEquals(expectedTexts, accessibleTexts);
        });
    }

    @Test
    void testBuildConfigRegionShowsMatchingPresetListAndHint() {
        FXTestSupport.runAndWait(() -> {
            var viewModel = new ConwayConfigViewModel(new SimpleObjectProperty<>(SimulationState.READY));
            var ruleProperty = viewModel.ruleProperty();
            Scene scene = new Scene(new ConwayConfigView(viewModel).buildConfigRegion());
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            Label hint = assertInstanceOf(Label.class,
                    scene.lookup("." + ConwayStyleClasses.CONWAY_DENSITY_HINT_LABEL));
            String singleCellHint = AppLocalization.getText(HINT_KEY_SINGLE_CELL);

            viewModel.cellShapeProperty().setValue(CellShape.TRIANGLE);
            assertEquals(List.of(ConwayRulePresetTriangle.values()), visiblePresetComboBox(scene).getItems());
            assertFalse(hint.isVisible());
            ruleProperty.presetTriangleProperty().setValue(ConwayRulePresetTriangle.SIERPINSKI);
            assertTrue(hint.isVisible());
            assertTrue(hint.getText().contains(ConwayRulePresetTriangle.SIERPINSKI.displayName()));

            viewModel.neighborhoodModeProperty().setValue(NeighborhoodMode.EDGES_ONLY);
            assertEquals(List.of(ConwayRulePresetTriangleEdges.values()), visiblePresetComboBox(scene).getItems());
            assertFalse(hint.isVisible());
            ruleProperty.presetTriangleEdgesProperty().setValue(ConwayRulePresetTriangleEdges.TRI_FRACTAL);
            assertTrue(hint.isVisible());
            assertEquals(singleCellHint, hint.getText());

            viewModel.cellShapeProperty().setValue(CellShape.SQUARE);
            assertEquals(List.of(ConwayRulePresetSquareEdges.values()), visiblePresetComboBox(scene).getItems());
            assertFalse(hint.isVisible());
            ruleProperty.presetSquareEdgesProperty().setValue(ConwayRulePresetSquareEdges.ULAM_WARBURTON);
            assertEquals(singleCellHint, hint.getText());
        });
    }

}
