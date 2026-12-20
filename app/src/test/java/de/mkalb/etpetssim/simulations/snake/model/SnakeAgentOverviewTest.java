package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridEdgeBehavior;
import de.mkalb.etpetssim.engine.GridSize;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.GridTopology;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.model.strategy.SnakeMoveStrategies;
import de.mkalb.etpetssim.testsupport.LocalizationTestSupport;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class SnakeAgentOverviewTest {

    private static final GridCoordinate FIRST_HEAD = new GridCoordinate(5, 5);
    private static final GridCoordinate SECOND_HEAD = new GridCoordinate(1, 1);
    private static final GridCoordinate SECOND_SEGMENT = new GridCoordinate(0, 1);

    private static SnakeHead createSnakeHead(int id) {
        return new SnakeHead(id, SnakeMoveStrategies.strategies().getFirst(), 1, -1);
    }

    @SuppressWarnings("TestMethodWithoutAssertion")
    @Test
    void testValueLabelKeys() {
        List<String> keys = new ArrayList<>(SnakeAgentOverview.valueLabelKeys());
        keys.add(SnakeAgentOverview.STATUS_KEY_ALIVE);
        keys.add(SnakeAgentOverview.STATUS_KEY_DEAD);

        LocalizationTestSupport.assertKeysInAllBundles(keys);
    }

    @Test
    void testCreateRows() {
        GridStructure structure = new GridStructure(new GridTopology(CellShape.SQUARE, GridEdgeBehavior.BLOCK_XY),
                new GridSize(8, 8));
        SparseGridModel<SnakeEntity> model = new SparseGridModel<>(structure, TerrainConstant.GROUND);
        SnakeHead deadHead = createSnakeHead(2);
        deadHead.move(SECOND_SEGMENT, CompassDirection.E, 0, 30);
        deadHead.die();
        model.setEntity(SECOND_HEAD, deadHead);
        model.setEntity(SECOND_SEGMENT, TerrainConstant.SNAKE_SEGMENT);
        model.setEntity(FIRST_HEAD, createSnakeHead(1));
        model.setEntity(new GridCoordinate(3, 3), TerrainConstant.WALL);
        model.setEntity(new GridCoordinate(4, 4), TerrainConstant.GROWTH_FOOD);

        assertEquals(List.of(
                        new AgentOverviewRow(1, FIRST_HEAD, SnakeAgentOverview.STATUS_KEY_ALIVE, List.of(0, 0)),
                        new AgentOverviewRow(2, SECOND_HEAD, SnakeAgentOverview.STATUS_KEY_DEAD, List.of(1, 30))),
                SnakeAgentOverview.createRows(model));
    }

}
