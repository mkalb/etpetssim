package de.mkalb.etpetssim.simulations.core.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable snapshot of one agent on the grid for the agent overview.
 *
 * @param id         the ID of the agent
 * @param coordinate the coordinate of the cell that represents the agent
 * @param statusKey  the localization key of the status; the overview sorts the status by this key
 * @param values     the values of the simulation-specific columns in display order; {@code null} for an unknown value
 */
public record AgentOverviewRow(long id,
                               GridCoordinate coordinate,
                               String statusKey,
                               List<@Nullable Integer> values) {

    public AgentOverviewRow {
        // List.copyOf(..) rejects the null elements of unknown values
        values = Collections.unmodifiableList(new ArrayList<>(values));
    }

}
