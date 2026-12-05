package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.DefaultSimulationExecutor;
import de.mkalb.etpetssim.engine.executor.TimedSimulationExecutor;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.neighborhood.CellNeighborhoods;
import de.mkalb.etpetssim.engine.neighborhood.EdgeBehaviorAction;
import de.mkalb.etpetssim.engine.support.GridInitializer;
import de.mkalb.etpetssim.engine.support.GridInitializers;
import de.mkalb.etpetssim.simulations.core.model.AbstractSimulationManager;
import de.mkalb.etpetssim.simulations.core.model.SimulationInitializationCancellation;
import de.mkalb.etpetssim.simulations.sugar.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import static de.mkalb.etpetssim.engine.support.WorkCheckpoints.isCancellationCheckpoint;

/**
 * Simulation manager of Sugarscape.
 */
public final class SugarSimulationManager
        extends AbstractSimulationManager<SugarEntity, SugarGridModel, SugarConfig, SugarStatistics> {

    private final GridStructure structure;
    private final SugarStatistics statistics;
    private final TimedSimulationExecutor<SugarEntity, SugarGridModel> executor;

    public SugarSimulationManager(SugarConfig config) {
        this(config, SimulationInitializationCancellation.none());
    }

    public SugarSimulationManager(SugarConfig config, SimulationInitializationCancellation cancellation) {
        super(config, SugarStatistics.metrics());
        cancellation.checkCanceled();

        structure = config.createGridStructure();
        statistics = new SugarStatistics(structure);
        var random = new Random(config.seed());
        var model = new SugarGridModel(structure,
                new SparseGridModel<>(structure, NoResource.NO_RESOURCE),
                new SparseGridModel<>(structure, NoAgent.NO_AGENT));

        var runner = new SugarStepRunner(model, config, random);
        var terminationCondition = new SugarTerminationCondition();
        executor = new TimedSimulationExecutor<>(new DefaultSimulationExecutor<>(runner, runner::model,
                terminationCondition, statistics));

        initializeGrid(model, random, cancellation);
        cancellation.checkCanceled();
        initializeStatistics(model);
        recordInitialStatisticsSample();
    }

    /**
     * Maps a fraction ({@code 0.0} to {@code 1.0}) to an integer index in the range {@code [0, size - 1]}.
     * Rounds down when the fraction is below {@code 0.5}, otherwise up, and clamps the result.
     *
     * @param size     the dimension size (number of cells)
     * @param fraction the fraction between {@code 0.0} and {@code 1.0}
     * @return the clamped index in {@code [0, size - 1]}
     */
    @SuppressWarnings("NumericCastThatLosesPrecision")
    private static int computeClampedIndex(int size, double fraction) {
        int count = (int) ((fraction < 0.5d) ? Math.floor(size * fraction) : Math.ceil(size * fraction));
        return Math.clamp(count, 0, size - 1);
    }

    @Override
    public GridStructure structure() {
        return structure;
    }

    @Override
    public SugarStatistics statistics() {
        return statistics;
    }

    @Override
    protected void updateStatistics() {
        statistics.setStepCount(executor.stepCount());
    }

    @Override
    protected TimedSimulationExecutor<SugarEntity, SugarGridModel> executor() {
        return executor;
    }

    private void initializeGrid(SugarGridModel model,
                                Random random,
                                SimulationInitializationCancellation cancellation) {
        initializeGridSugar(model, cancellation);
        initializeGridAgent(model, random, cancellation);
    }

    private List<GridCoordinate> computeSugarPeakCoordinates() {
        int width = structure.size().width();
        int height = structure.size().height();
        List<GridCoordinate> peakCoordinates = new ArrayList<>();

        if (config().sugarPeaks() > 0) {
            if ((config().sugarPeaks() % 2) == 1) {
                peakCoordinates.add(new GridCoordinate(
                        computeClampedIndex(width, SugarBalance.PEAK_POSITION_CENTER),
                        computeClampedIndex(height, SugarBalance.PEAK_POSITION_CENTER)));
            }
            if (config().sugarPeaks() >= 2) {
                peakCoordinates.add(new GridCoordinate(
                        computeClampedIndex(width, SugarBalance.PEAK_POSITION_THREE_QUARTERS),
                        computeClampedIndex(height, SugarBalance.PEAK_POSITION_QUARTER)));
                peakCoordinates.add(new GridCoordinate(
                        computeClampedIndex(width, SugarBalance.PEAK_POSITION_QUARTER),
                        computeClampedIndex(height, SugarBalance.PEAK_POSITION_THREE_QUARTERS)));
            }
            if (config().sugarPeaks() >= 4) {
                peakCoordinates.add(new GridCoordinate(
                        computeClampedIndex(width, SugarBalance.PEAK_POSITION_QUARTER),
                        computeClampedIndex(height, SugarBalance.PEAK_POSITION_QUARTER)));
                peakCoordinates.add(new GridCoordinate(
                        computeClampedIndex(width, SugarBalance.PEAK_POSITION_THREE_QUARTERS),
                        computeClampedIndex(height, SugarBalance.PEAK_POSITION_THREE_QUARTERS)));
            }
        }

        return peakCoordinates;
    }

    /**
     * Places sugar in bands around the peaks: the capacity of a cell is the maximum capacity minus 1 per band width
     * of steps from the nearest peak, counted by a breadth-first search over the neighbors. Cells with a capacity of
     * 0 or less stay bare terrain. Every cell starts with its full capacity.
     *
     * @param model        the grid model whose resource model receives the sugar
     * @param cancellation the cancellation of the initialization
     */
    private void initializeGridSugar(SugarGridModel model,
                                     SimulationInitializationCancellation cancellation) {
        int maxSugarAmount = config().maxSugarAmount();
        int bandWidth = config().sugarBandWidth();
        // The first distance at which the capacity reaches 0
        int bareDistance = maxSugarAmount * bandWidth;

        Set<GridCoordinate> visited = new HashSet<>();
        Queue<GridCoordinate> queue = new ArrayDeque<>();
        for (GridCoordinate peak : computeSugarPeakCoordinates()) {
            if (visited.add(peak)) {
                queue.add(peak);
            }
        }

        int distance = 0;
        int index = 0;
        while (!queue.isEmpty() && (distance < bareDistance)) {
            int sugarCapacity = maxSugarAmount - (distance / bandWidth);
            int levelSize = queue.size();
            for (int i = 0; i < levelSize; i++) {
                if (isCancellationCheckpoint(index)) {
                    cancellation.checkCanceled();
                }
                index++;
                GridCoordinate current = queue.remove();
                model.resourceModel().setEntity(current, new Sugar(sugarCapacity, sugarCapacity));
                for (var result : CellNeighborhoods.neighborEdgeBehaviorResults(current, config().neighborhoodMode(),
                        structure)) {
                    // Only VALID, not WRAPPED: the landscape does not wrap around the grid edges, so that it is the
                    // same for all edge behaviors and the corners far from both peaks stay desert.
                    if ((result.action() == EdgeBehaviorAction.VALID) && visited.add(result.mapped())) {
                        queue.add(result.mapped());
                    }
                }
            }
            distance++;
        }
    }

    private void initializeGridAgent(SugarGridModel model,
                                     Random random,
                                     SimulationInitializationCancellation cancellation) {
        int stepIndexOfSpawn = -1;
        GridInitializer<AgentEntity> agentGridInitializer =
                GridInitializers.fillWithPercent(
                        config().agentPercent(),
                        () -> SugarAgentLogic.createAgent(config(), random, stepIndexOfSpawn),
                        NoAgent.NO_AGENT,
                        random,
                        cancellation::checkCanceled);
        agentGridInitializer.initialize(model.agentModel());
    }

    private void initializeStatistics(SugarGridModel model) {
        int resourceCellsInitial = Math.toIntExact(model.resourceModel().countEntities(SugarEntity::isNotEmpty));
        int agentCellsInitial = Math.toIntExact(model.agentModel().countEntities(SugarEntity::isNotEmpty));
        statistics.initializeStartupCellCounts(resourceCellsInitial, agentCellsInitial);
    }

}
