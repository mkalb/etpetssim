package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.INITIAL_ENERGY;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.MAX_AGE;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.METABOLISM_RATE;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createConfig;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createGridModel;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class SugarAgentLogicTest {

    private static final GridCoordinate AGENT_COORDINATE = new GridCoordinate(3, 3);
    private static final int STEP_INDEX = 5;

    private static SugarStatistics apply(SugarGridModel model, SugarConfig config) {
        return apply(model, config, new Random(1L));
    }

    private static SugarStatistics apply(SugarGridModel model, SugarConfig config, Random random) {
        SugarStatistics statistics = new SugarStatistics(model.structure());
        statistics.adjustAgentCells(model.agentModel().nonDefaultCells().size());
        SugarAgentLogic.apply(model, config, random, STEP_INDEX, statistics);
        return statistics;
    }

    private static GridCoordinate computeTargetCoordinate(SugarConfig config,
                                                          Map<GridCoordinate, Integer> sugarAmounts,
                                                          Random random) {
        SugarGridModel model = createGridModel(config);
        Agent agent = new Agent(INITIAL_ENERGY, 0);
        model.agentModel().setEntity(AGENT_COORDINATE, agent);
        sugarAmounts.forEach((coordinate, amount) ->
                model.resourceModel().setEntity(coordinate, new Sugar(10, amount)));

        apply(model, config, random);

        return model.agentModel().nonDefaultCells().getFirst().coordinate();
    }

    @Test
    void testApplyMovesAgentDirectlyToMostSugar() {
        SugarConfig config = createConfig(2, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);
        SugarGridModel model = createGridModel(config);
        Agent agent = new Agent(INITIAL_ENERGY, 0);
        model.agentModel().setEntity(AGENT_COORDINATE, agent);
        model.resourceModel().setEntity(new GridCoordinate(4, 3), new Sugar(10, 3));
        model.resourceModel().setEntity(new GridCoordinate(3, 1), new Sugar(10, 8));

        apply(model, config);

        assertAll(
                () -> assertSame(agent, model.agentModel().getEntity(new GridCoordinate(3, 1))),
                () -> assertTrue(model.agentModel().isDefaultEntity(AGENT_COORDINATE)),
                () -> assertEquals((INITIAL_ENERGY + 8) - METABOLISM_RATE, agent.currentEnergy())
        );
    }

    @Test
    void testApplySeesThroughOccupiedCell() {
        SugarConfig config = createConfig(2, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);
        SugarGridModel model = createGridModel(config);
        Agent agent = new Agent(INITIAL_ENERGY, 0);
        model.agentModel().setEntity(AGENT_COORDINATE, agent);
        GridCoordinate blockerCoordinate = new GridCoordinate(3, 2);
        Agent blocker = new Agent(INITIAL_ENERGY, 0);
        model.agentModel().setEntity(blockerCoordinate, blocker);
        model.resourceModel().setEntity(blockerCoordinate, new Sugar(10, 10));
        model.resourceModel().setEntity(new GridCoordinate(3, 1), new Sugar(10, 8));

        apply(model, config);

        assertAll(
                () -> assertSame(agent, model.agentModel().getEntity(new GridCoordinate(3, 1))),
                () -> assertSame(blocker, model.agentModel().getEntity(blockerCoordinate))
        );
    }

    @Test
    void testApplyPrefersNearestCellOnTie() {
        SugarConfig config = createConfig(3, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);

        GridCoordinate target = computeTargetCoordinate(config,
                Map.of(new GridCoordinate(3, 0), 5, new GridCoordinate(5, 3), 5), new Random(1L));

        assertEquals(new GridCoordinate(5, 3), target);
    }

    @Test
    void testApplyChoosesRandomCellAmongEquallyNearCells() {
        SugarConfig config = createConfig(2, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);
        Map<GridCoordinate, Integer> sugarAmounts = Map.of(
                new GridCoordinate(2, 3), 5,
                new GridCoordinate(4, 3), 5,
                new GridCoordinate(3, 5), 5);

        Random random = new Random(1L);

        Set<GridCoordinate> targets = IntStream.range(0, 30)
                .mapToObj(_ -> computeTargetCoordinate(config, sugarAmounts, random))
                .collect(Collectors.toSet());

        assertEquals(Set.of(new GridCoordinate(2, 3), new GridCoordinate(4, 3)), targets);
    }

    @Test
    void testApplyStaysOnTieWithOwnCell() {
        SugarConfig config = createConfig(2, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);

        GridCoordinate target = computeTargetCoordinate(config,
                Map.of(AGENT_COORDINATE, 5, new GridCoordinate(4, 3), 5), new Random(1L));

        assertEquals(AGENT_COORDINATE, target);
    }

    @Test
    void testApplyHarvestsSugarOfTargetCell() {
        SugarConfig config = createConfig(1, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);
        SugarGridModel model = createGridModel(config);
        Agent agent = new Agent(INITIAL_ENERGY, 0);
        model.agentModel().setEntity(AGENT_COORDINATE, agent);
        GridCoordinate sugarCoordinate = new GridCoordinate(4, 3);
        Sugar sugar = new Sugar(10, 5);
        model.resourceModel().setEntity(sugarCoordinate, sugar);

        apply(model, config);

        assertAll(
                () -> assertSame(agent, model.agentModel().getEntity(sugarCoordinate)),
                () -> assertEquals((INITIAL_ENERGY + 5) - METABOLISM_RATE, agent.currentEnergy()),
                () -> assertEquals(0, sugar.currentAmount())
        );
    }

    @Test
    void testApplyReplacesAgentWithoutEnergy() {
        SugarConfig config = createConfig(1, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);
        SugarGridModel model = createGridModel(config);
        Agent agent = new Agent(METABOLISM_RATE, 0);
        model.agentModel().setEntity(AGENT_COORDINATE, agent);

        SugarStatistics statistics = apply(model, config);

        List<GridCell<AgentEntity>> agentCells = model.agentModel().nonDefaultCells();
        assertAll(
                () -> assertEquals(1, agentCells.size()),
                () -> assertNotSame(agent, agentCells.getFirst().entity()),
                () -> assertEquals(INITIAL_ENERGY, ((Agent) agentCells.getFirst().entity()).currentEnergy()),
                () -> assertEquals(1, statistics.agentCells())
        );
    }

    @Test
    void testApplyReplacesAgentAtMaxAge() {
        SugarConfig config = createConfig(1, SugarConstraints.SUGAR_REGENERATION_RATE_DEFAULT);
        SugarGridModel model = createGridModel(config);
        Agent agent = new Agent(INITIAL_ENERGY * 10, STEP_INDEX - MAX_AGE);
        model.agentModel().setEntity(AGENT_COORDINATE, agent);

        SugarStatistics statistics = apply(model, config);

        List<GridCell<AgentEntity>> agentCells = model.agentModel().nonDefaultCells();
        assertAll(
                () -> assertEquals(1, agentCells.size()),
                () -> assertNotSame(agent, agentCells.getFirst().entity()),
                () -> assertEquals(1, statistics.agentCells())
        );
    }

}
