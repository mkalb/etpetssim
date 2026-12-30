package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.hasAttributesWithinRanges;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SugarSimulationManagerTest {

    private static final int STEPS = 100;

    private static SugarSimulationManager createManager(Consumer<ConfigValues> change) {
        ConfigValues values = new ConfigValues();
        change.accept(values);
        return new SugarSimulationManager(values.toConfig());
    }

    private static int sugarAmountAt(SugarSimulationManager manager, GridCoordinate coordinate) {
        if (manager.currentGridModel().resourceModel().getEntity(coordinate) instanceof Sugar sugar) {
            return sugar.currentAmount();
        }
        return 0;
    }

    private static List<Agent> agents(SugarSimulationManager manager) {
        return manager.currentGridModel().agentModel().nonDefaultCells().stream()
                .map(GridCell::entity)
                .map(Agent.class::cast)
                .toList();
    }

    private static List<String> describeAgentsWithoutAge(SugarSimulationManager manager) {
        return manager.currentGridModel().agentModel().nonDefaultCells().stream()
                .map(cell -> describeAgentWithoutAge(cell.coordinate(), (Agent) cell.entity()))
                .sorted()
                .toList();
    }

    private static String describeAgentWithoutAge(GridCoordinate coordinate, Agent agent) {
        return coordinate.toDisplayString() + "=" + List.of(agent.visionRange(), agent.metabolismRate(),
                agent.maxAge(), agent.currentEnergy());
    }

    private static List<String> describeCells(SugarSimulationManager manager) {
        var model = manager.currentGridModel();
        return Stream.concat(model.resourceModel().nonDefaultCells().stream(),
                        model.agentModel().nonDefaultCells().stream())
                .map(cell -> cell.coordinate().toDisplayString() + "=" + cell.entity())
                .sorted()
                .toList();
    }

    private static void executeSteps(SugarSimulationManager manager, int count) {
        manager.executeSteps(count, false, () -> {
        });
    }

    @Test
    void testConstructor() {
        SugarSimulationManager manager = createManager(_ -> {
        });
        SugarConfig config = manager.config();
        var model = manager.currentGridModel();
        SugarStatistics statistics = manager.statistics();
        List<Agent> agents = agents(manager);

        assertAll(
                () -> assertEquals(Math.round(SugarConstraints.AGENT_PERCENT_DEFAULT * manager.structure().cellCount()),
                        agents.size()),
                () -> assertTrue(agents.stream().allMatch(agent -> hasAttributesWithinRanges(agent, config))),
                () -> assertEquals(model.resourceModel().countEntities(SugarEntity::isNotEmpty),
                        statistics.resourceCells()),
                () -> assertEquals(agents.size(), statistics.agentCells()),
                () -> assertEquals(0, statistics.stepCount())
        );
    }

    @Test
    void testConstructorDrawsStartAgesWithReplacement() {
        List<Agent> agents = agents(createManager(v -> v.deathMode = SugarDeathMode.REPLACEMENT));

        assertAll(
                () -> assertTrue(agents.stream().allMatch(agent ->
                        (agent.ageAtStepCount(0) >= 0) && (agent.ageAtStepCount(0) < agent.maxAge()))),
                () -> assertTrue(agents.stream().mapToInt(agent -> agent.ageAtStepCount(0)).distinct().count() > 1)
        );
    }

    @Test
    void testConstructorIgnoresStartAgesWithPermadeath() {
        SugarSimulationManager permadeath = createManager(v -> v.deathMode = SugarDeathMode.PERMADEATH);
        SugarSimulationManager replacement = createManager(v -> v.deathMode = SugarDeathMode.REPLACEMENT);

        assertAll(
                () -> assertTrue(agents(permadeath).stream().allMatch(agent -> agent.ageAtStepCount(0) == 0)),
                () -> assertEquals(describeAgentsWithoutAge(replacement), describeAgentsWithoutAge(permadeath))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "SQUARE,  38, 12, 4",
            "SQUARE,  12, 38, 4",
            "SQUARE,  43, 12, 4",
            "SQUARE,  44, 12, 3",
            "SQUARE,  42, 16, 4",
            "SQUARE,  43, 17, 3",
            "SQUARE,  38, 35, 1",
            "SQUARE,  38, 36, 0",
            "SQUARE,  25, 25, 1",
            "SQUARE,   0,  0, 0",
            "SQUARE,  49, 49, 0",
            "HEXAGON, 38, 12, 4",
            "HEXAGON, 38,  7, 4",
            "HEXAGON, 38,  6, 3",
            "HEXAGON, 44, 12, 4",
            "HEXAGON, 45, 12, 3",
            "HEXAGON, 41, 16, 4",
            "HEXAGON, 42, 17, 3",
            "HEXAGON, 25, 25, 2",
            "HEXAGON,  0,  0, 0",
            "HEXAGON, 49, 49, 0"
    })
    void testConstructorPlacesSugarBands(CellShape cellShape, int x, int y, int expectedSugarAmount) {
        SugarSimulationManager manager = createManager(v -> v.cellShape = cellShape);

        // The peaks lie at (38, 12) and (12, 38); the capacity falls by 1 every 6 edge neighbor distances.
        assertEquals(expectedSugarAmount, sugarAmountAt(manager, new GridCoordinate(x, y)));
    }

    @Test
    void testConstructorPlacesSugarBandsWithToleranceAtBandLimit() {
        SugarSimulationManager manager = createManager(v -> {
            v.cellShape = CellShape.HEXAGON;
            v.gridHeight = 60;
            v.sugarPeaks = 1;
            v.sugarBandWidth = 9;
        });

        // The peak lies at (25, 30); the rounded distance of 27 rows is slightly less than 3 band widths.
        assertEquals(1, sugarAmountAt(manager, new GridCoordinate(25, 3)));
    }

    @Test
    void testConstructorPlacesSameSugarForAllEdgeBehaviors() {
        List<String> expected = describeCells(createManager(v -> v.agentPercent = 0.0d));

        Stream<Executable> checks = SugarConstraints.GRID_EDGE_BEHAVIOR_VALUES.stream()
                .map(gridEdgeBehavior -> () -> assertEquals(expected, describeCells(createManager(v -> {
                    v.gridEdgeBehavior = gridEdgeBehavior;
                    v.agentPercent = 0.0d;
                })), gridEdgeBehavior.name()));
        assertAll(checks);
    }

    @Test
    void testExecuteStepsIsReproducibleWithSameSeed() {
        SugarSimulationManager first = createManager(_ -> {
        });
        SugarSimulationManager second = createManager(_ -> {
        });
        SugarSimulationManager otherSeed = createManager(v -> v.seed = 2L);

        executeSteps(first, STEPS);
        executeSteps(second, STEPS);
        executeSteps(otherSeed, STEPS);

        assertAll(
                () -> assertEquals(describeCells(first), describeCells(second)),
                () -> assertEquals(first.statistics().toString(), second.statistics().toString()),
                () -> assertEquals(STEPS, second.statistics().stepCount()),
                () -> assertNotEquals(describeCells(first), describeCells(otherSeed))
        );
    }

    @Test
    void testExecuteStepsShrinksPopulationWithPermadeath() {
        SugarSimulationManager manager = createManager(v -> v.deathMode = SugarDeathMode.PERMADEATH);
        int agentCellsInitial = manager.statistics().agentCells();

        executeSteps(manager, STEPS);

        assertAll(
                () -> assertTrue(manager.statistics().agentCells() < agentCellsInitial),
                () -> assertEquals(agents(manager).size(), manager.statistics().agentCells())
        );
    }

    private static final class ConfigValues {

        CellShape cellShape = SugarConstraints.CELL_SHAPE_DEFAULT;
        GridEdgeBehavior gridEdgeBehavior = SugarConstraints.GRID_EDGE_BEHAVIOR_DEFAULT;
        int gridHeight = SugarConstraints.GRID_HEIGHT_DEFAULT;
        long seed = 1L;
        double agentPercent = SugarConstraints.AGENT_PERCENT_DEFAULT;
        int sugarPeaks = SugarConstraints.SUGAR_PEAKS_DEFAULT;
        int sugarBandWidth = SugarConstraints.SUGAR_BAND_WIDTH_DEFAULT;
        SugarDeathMode deathMode = SugarConstraints.DEATH_MODE_DEFAULT;

        SugarConfig toConfig() {
            return new SugarConfig(cellShape, gridEdgeBehavior, SugarConstraints.GRID_WIDTH_DEFAULT,
                    gridHeight, SugarConstraints.CELL_EDGE_LENGTH_DEFAULT,
                    SugarConstraints.CELL_DISPLAY_MODE_DEFAULT, seed, agentPercent, sugarPeaks, sugarBandWidth,
                    SugarConstraints.MAX_SUGAR_AMOUNT_DEFAULT, SugarConstraints.AGENT_INITIAL_ENERGY_LOWER_DEFAULT,
                    SugarConstraints.AGENT_INITIAL_ENERGY_UPPER_DEFAULT, SugarConstraints.NEIGHBORHOOD_MODE_DEFAULT,
                    deathMode, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT,
                    SugarConstraints.AGENT_METABOLISM_RATE_LOWER_DEFAULT,
                    SugarConstraints.AGENT_METABOLISM_RATE_UPPER_DEFAULT,
                    SugarConstraints.AGENT_VISION_RANGE_LOWER_DEFAULT,
                    SugarConstraints.AGENT_VISION_RANGE_UPPER_DEFAULT, SugarConstraints.AGENT_MAX_AGE_LOWER_DEFAULT,
                    SugarConstraints.AGENT_MAX_AGE_UPPER_DEFAULT);
        }

    }

}
