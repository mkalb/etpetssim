package de.mkalb.etpetssim.simulations.snake.model;

import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.ReadableGridModel;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Rows and value columns of the agent overview of Snake.
 */
public final class SnakeAgentOverview {

    static final String STATUS_KEY_ALIVE = "snake.observation.status.alive";
    static final String STATUS_KEY_DEAD = "snake.observation.status.dead";

    private static final List<String> VALUE_LABEL_KEYS = List.of(
            "snake.observation.snake.segmentcount",
            "snake.observation.snake.points");

    private SnakeAgentOverview() {
    }

    /**
     * Returns the localization keys of the value columns.
     *
     * @return the unmodifiable keys in the order of {@link AgentOverviewRow#values()}
     */
    public static List<String> valueLabelKeys() {
        return VALUE_LABEL_KEYS;
    }

    /**
     * Creates one row for each snake on the grid, living or dead, with the cell of its head.
     *
     * @param model the grid model to read
     * @return the rows sorted by ID
     */
    public static List<AgentOverviewRow> createRows(ReadableGridModel<SnakeEntity> model) {
        List<AgentOverviewRow> rows = new ArrayList<>();
        for (GridCell<SnakeEntity> cell : model.filteredCells(SnakeEntity::isAgent)) {
            if (cell.entity() instanceof SnakeHead head) {
                rows.add(new AgentOverviewRow(
                        head.id(),
                        cell.coordinate(),
                        head.isDead() ? STATUS_KEY_DEAD : STATUS_KEY_ALIVE,
                        List.of(head.segmentCount(), head.points())));
            }
        }
        rows.sort(Comparator.comparingLong(AgentOverviewRow::id));
        return List.copyOf(rows);
    }

}
