package de.mkalb.etpetssim.simulations.conway.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.simulations.conway.shared.ConwayTransitionRules;
import de.mkalb.etpetssim.simulations.conway.viewmodel.ConwayConfigViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationState;
import de.mkalb.etpetssim.testsupport.FXTestSupport;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@Execution(ExecutionMode.SAME_THREAD)
final class ConwayConfigViewTest {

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

}
