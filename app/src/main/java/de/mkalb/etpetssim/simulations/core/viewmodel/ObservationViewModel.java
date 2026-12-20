package de.mkalb.etpetssim.simulations.core.viewmodel;

import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.entity.GridEntity;
import de.mkalb.etpetssim.simulations.core.model.AgentOverviewRow;
import de.mkalb.etpetssim.simulations.core.model.SimulationStatistics;
import de.mkalb.etpetssim.simulations.core.model.StatisticsExtrema;
import de.mkalb.etpetssim.simulations.core.model.StatisticsSample;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * View model of the observation state: statistics, extrema, history, agent overview, and the selected grid cell.
 *
 * @param <ENT> entity type stored in grid cells
 * @param <GC>  grid cell type used for cell selection
 * @param <STA> statistics type exposed to observation views
 */
public final class ObservationViewModel<
        ENT extends GridEntity,
        GC extends GridCellView<ENT>,
        STA extends SimulationStatistics> {

    private final ObjectProperty<@Nullable STA> statistics = new SimpleObjectProperty<>();
    private final ObjectProperty<@Nullable GC> selectedGridCell = new SimpleObjectProperty<>();
    private final ObjectProperty<StatisticsExtrema> statisticsExtrema =
            new SimpleObjectProperty<>(StatisticsExtrema.empty());
    private final ReadOnlyObjectWrapper<List<StatisticsSample>> statisticsHistory =
            new ReadOnlyObjectWrapper<>(List.of());
    private final BooleanProperty agentOverviewExpanded = new SimpleBooleanProperty();
    private final ReadOnlyObjectWrapper<List<AgentOverviewRow>> agentRows = new ReadOnlyObjectWrapper<>(List.of());
    private final ReadOnlyBooleanWrapper agentRowsPending = new ReadOnlyBooleanWrapper();
    private final ReadOnlyBooleanWrapper agentSelectionEnabled = new ReadOnlyBooleanWrapper();
    private final ReadOnlyObjectWrapper<@Nullable Long> selectedAgentId = new ReadOnlyObjectWrapper<>();

    /**
     * Returns the current statistics snapshot.
     *
     * @return the statistics snapshot, or empty before initialization or after a reset
     */
    public Optional<STA> getStatistics() {
        return Optional.ofNullable(statistics.get());
    }

    public void setStatistics(STA statistics) {
        this.statistics.set(statistics);
    }

    /**
     * Returns the current statistic extrema snapshot.
     *
     * @return the latest extrema, or an empty snapshot before any step executes
     */
    public StatisticsExtrema getStatisticsExtrema() {
        return statisticsExtrema.get();
    }

    /**
     * Updates the extrema snapshot exposed to observation views.
     *
     * @param extrema the latest extrema snapshot from the simulation manager
     */
    public void setStatisticsExtrema(StatisticsExtrema extrema) {
        statisticsExtrema.set(extrema);
    }

    /**
     * Exposes the current statistics history snapshot as an observable property.
     *
     * @return read-only property containing an immutable ordered list of samples, oldest first
     */
    public ReadOnlyObjectProperty<List<StatisticsSample>> statisticsHistoryProperty() {
        return statisticsHistory.getReadOnlyProperty();
    }

    /**
     * Updates the history snapshot exposed to observation views.
     *
     * <p>The list must already be an immutable defensive copy captured on the producing thread.
     *
     * @param history immutable ordered list of samples from the simulation manager
     */
    public void setStatisticsHistory(List<StatisticsSample> history) {
        statisticsHistory.set(history);
    }

    /**
     * Resets the statistics snapshot, extrema, and history to their initial empty state.
     *
     * <p>Call this on restart and during shutdown so a stale statistics snapshot (which may keep a
     * {@code GridStructure} of a finished simulation strongly reachable) is released, together with its extrema and
     * history.
     */
    public void resetStatistics() {
        statisticsExtrema.set(StatisticsExtrema.empty());
        statisticsHistory.set(List.of());
        statistics.set(null);
    }

    /**
     * Exposes whether the agent overview is expanded; the main view model provides rows only while it is.
     *
     * @return mutable property that is {@code false} initially
     */
    public BooleanProperty agentOverviewExpandedProperty() {
        return agentOverviewExpanded;
    }

    public boolean isAgentOverviewExpanded() {
        return agentOverviewExpanded.get();
    }

    /**
     * Exposes the rows of the agent overview.
     *
     * @return read-only property containing an immutable list of snapshots sorted by ID
     */
    public ReadOnlyObjectProperty<List<AgentOverviewRow>> agentRowsProperty() {
        return agentRows.getReadOnlyProperty();
    }

    /**
     * Updates the rows of the agent overview, which are then no longer pending.
     *
     * @param rows immutable list of snapshots sorted by ID
     */
    public void setAgentRows(List<AgentOverviewRow> rows) {
        agentRowsPending.set(false);
        agentRows.set(rows);
    }

    /**
     * Exposes whether the rows are missing only because a batch run does not allow reading the model.
     *
     * @return read-only property that is {@code true} until the batch run provides the rows or fails
     */
    public ReadOnlyBooleanProperty agentRowsPendingProperty() {
        return agentRowsPending.getReadOnlyProperty();
    }

    public void setAgentRowsPending(boolean pending) {
        agentRowsPending.set(pending);
    }

    /**
     * Exposes whether the simulation state allows selecting an agent.
     *
     * @return read-only property that is {@code false} initially
     */
    public ReadOnlyBooleanProperty agentSelectionEnabledProperty() {
        return agentSelectionEnabled.getReadOnlyProperty();
    }

    public void setAgentSelectionEnabled(boolean enabled) {
        agentSelectionEnabled.set(enabled);
    }

    /**
     * Exposes the ID of the selected agent, which stays the same while the agent moves.
     *
     * @return read-only property that is {@code null} if no cell or a cell without an agent is selected
     */
    public ReadOnlyObjectProperty<@Nullable Long> selectedAgentIdProperty() {
        return selectedAgentId.getReadOnlyProperty();
    }

    public @Nullable Long getSelectedAgentId() {
        return selectedAgentId.get();
    }

    public void setSelectedAgentId(@Nullable Long agentId) {
        selectedAgentId.set(agentId);
    }

    /**
     * Binds the selected-cell property to the given property of the main view model, replacing any previous
     * binding.
     *
     * @param property source property to bind from
     */
    public void bindSelectedGridCellProperty(ObjectProperty<@Nullable GC> property) {
        if (selectedGridCell.isBound()) {
            selectedGridCell.unbind();
        }
        selectedGridCell.bind(property);
    }

    public ObjectProperty<@Nullable GC> selectedGridCellProperty() {
        return selectedGridCell;
    }

}
