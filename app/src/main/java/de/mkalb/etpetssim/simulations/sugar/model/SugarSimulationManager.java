package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridGeometry;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.DefaultSimulationExecutor;
import de.mkalb.etpetssim.engine.executor.TimedSimulationExecutor;
import de.mkalb.etpetssim.engine.model.SparseGridModel;
import de.mkalb.etpetssim.engine.support.GridInitializer;
import de.mkalb.etpetssim.engine.support.GridInitializers;
import de.mkalb.etpetssim.simulations.core.model.AbstractSimulationManager;
import de.mkalb.etpetssim.simulations.core.model.SimulationInitializationCancellation;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarDeathMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static de.mkalb.etpetssim.engine.support.WorkCheckpoints.isCancellationCheckpoint;

/**
 * Simulation manager of Sugarscape.
 */
public final class SugarSimulationManager
        extends AbstractSimulationManager<SugarEntity, SugarGridModel, SugarConfig, SugarStatistics> {

    /**
     * Tolerance of the quotient of distance and band width, because a rounded distance can lie slightly below the band
     * limit that it reaches exactly.
     */
    private static final double BAND_LIMIT_TOLERANCE = 1.0e-9d;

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
     * Computes the sugar capacity of a cell: the maximum capacity minus 1 per band width of distance from the nearest
     * peak. The distance is the Euclidean distance between the cell centers in multiples of the distance between two
     * edge neighbors. It ignores the edge behavior, so that the landscape is the same for all edge behaviors.
     *
     * @param coordinate      the coordinate of the cell
     * @param peakCoordinates the coordinates of the sugar peaks
     * @return the sugar capacity; 0 or less for bare terrain
     */
    @SuppressWarnings("NumericCastThatLosesPrecision")
    private int computeSugarCapacity(GridCoordinate coordinate, List<GridCoordinate> peakCoordinates) {
        CellShape cellShape = config().cellShape();
        double centerDistance = Double.POSITIVE_INFINITY;
        for (GridCoordinate peakCoordinate : peakCoordinates) {
            centerDistance = Math.min(centerDistance,
                    GridGeometry.computeCenterDistance(peakCoordinate, coordinate, cellShape));
        }
        double distance = centerDistance / GridGeometry.computeEdgeNeighborDistance(cellShape);
        int band = (int) Math.floor((distance / config().sugarBandWidth()) + BAND_LIMIT_TOLERANCE);
        return config().maxSugarAmount() - band;
    }

    /**
     * Places sugar in round bands around the peaks. Cells with a capacity of 0 or less stay bare terrain. Every sugar
     * cell starts with its full capacity.
     *
     * @param model        the grid model whose resource model receives the sugar
     * @param cancellation the cancellation of the initialization
     */
    private void initializeGridSugar(SugarGridModel model,
                                     SimulationInitializationCancellation cancellation) {
        List<GridCoordinate> peakCoordinates = computeSugarPeakCoordinates();
        int index = 0;
        for (GridCoordinate coordinate : structure.coordinatesList()) {
            if (isCancellationCheckpoint(index)) {
                cancellation.checkCanceled();
            }
            index++;
            int sugarCapacity = computeSugarCapacity(coordinate, peakCoordinates);
            if (sugarCapacity > 0) {
                model.resourceModel().setEntity(coordinate, new Sugar(sugarCapacity, sugarCapacity));
            }
        }
    }

    private void initializeGridAgent(SugarGridModel model,
                                     Random random,
                                     SimulationInitializationCancellation cancellation) {
        GridInitializer<AgentEntity> agentGridInitializer =
                GridInitializers.fillWithPercent(
                        config().agentPercent(),
                        () -> createInitialAgent(random),
                        NoAgent.NO_AGENT,
                        random,
                        cancellation::checkCanceled);
        agentGridInitializer.initialize(model.agentModel());
    }

    private Agent createInitialAgent(Random random) {
        Agent agent = SugarAgentLogic.createAgent(config(), random, -1);
        // Drawn in both death modes, so that a seed gives the same initial agents in both.
        int startAge = random.nextInt(agent.maxAge());
        if (config().deathMode() == SugarDeathMode.PERMADEATH) {
            return agent;
        }
        // The initial agents spawn before the first step, so that they start with a random age.
        return new Agent(agent.visionRange(), agent.metabolismRate(), agent.maxAge(), agent.currentEnergy(),
                -1 - startAge);
    }

    private void initializeStatistics(SugarGridModel model) {
        statistics.initializeStartupCellCounts(SugarCensus.from(model));
    }

}
