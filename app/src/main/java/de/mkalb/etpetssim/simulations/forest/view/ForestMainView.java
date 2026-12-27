package de.mkalb.etpetssim.simulations.forest.view;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.shared.NoUserActionContext;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.CellDrawer;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.view.EntityRenderDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.forest.model.ForestConfig;
import de.mkalb.etpetssim.simulations.forest.model.ForestSimulationManager;
import de.mkalb.etpetssim.simulations.forest.model.ForestStatistics;
import de.mkalb.etpetssim.simulations.forest.model.entity.ForestEntity;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.PolygonShape;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Main view of the Forest-fire model.
 */
public final class ForestMainView
        extends AbstractMainView<
        ForestEntity,
        GridCell<ForestEntity>,
        WritableGridModel<ForestEntity>,
        ForestConfig,
        ForestStatistics,
        ForestSimulationManager,
        NoUserActionContext,
        ForestObservationView> {

    private static final String FOREST_TOOL_ID_CYCLE_STATE = "forest.cycleState";
    private static final String FOREST_TOOLBAR_CYCLE_STATE = "forest.toolbar.cyclestate";
    private static final String FOREST_TOOLBAR_CYCLE_STATE_TOOLTIP = "forest.toolbar.cyclestate.tooltip";

    private static final Color SELECTED_STROKE_COLOR = Color.WHITE;
    /**
     * The color of the tree trunk. It is not the border color of the tree, because the bordered display modes would
     * then draw it around the trees.
     */
    private static final Color TRUNK_COLOR = Color.web("#8b5a2b");

    private final PolygonShape treeShape;
    private final PolygonShape burningTreeShape;
    private @Nullable CellDrawer<ForestEntity> cellDrawer;

    public ForestMainView(MainViewModel<ForestEntity, GridCell<ForestEntity>, WritableGridModel<ForestEntity>,
                                  ForestConfig, ForestStatistics, ForestSimulationManager,
                                  NoUserActionContext> viewModel,
                          GridEntityDescriptorRegistry entityDescriptorRegistry,
                          ForestConfigView configView,
                          ControlView controlView,
                          ForestObservationView observationView) {
        super(viewModel,
                configView,
                controlView,
                observationView,
                entityDescriptorRegistry);
        EntityRenderDescriptor burningDescriptor = renderDescriptorRegistry
                .requireByDescriptorId(ForestEntity.BURNING.descriptorId());
        treeShape = createTreeShape(renderDescriptorRegistry
                .requireByDescriptorId(ForestEntity.TREE.descriptorId())
                .colorOrFallback());
        burningTreeShape = createBurningTreeShape(
                burningDescriptor.colorOrFallback(),
                burningDescriptor.borderColorOrFallback(),
                renderDescriptorRegistry
                        .requireByDescriptorId(ForestEntity.EMPTY.descriptorId())
                        .colorOrFallback());
    }

    private static PolygonShape createTreeShape(Color crownColor) {
        return new PolygonShape(List.of(
                // Trunk
                PolygonShape.Part.of(TRUNK_COLOR,
                        -0.11d, 0.25d, 0.11d, 0.25d, 0.14d, 0.95d, -0.14d, 0.95d),
                // Crown
                PolygonShape.Part.of(crownColor,
                        0.0d, -0.94d, 0.26d, -0.9d, 0.42d, -0.72d, 0.64d, -0.62d, 0.76d, -0.36d,
                        0.7d, -0.16d, 0.8d, 0.06d, 0.7d, 0.3d, 0.46d, 0.42d, 0.22d, 0.36d,
                        0.0d, 0.44d, -0.22d, 0.36d, -0.46d, 0.42d, -0.7d, 0.3d, -0.8d, 0.06d,
                        -0.7d, -0.16d, -0.76d, -0.36d, -0.64d, -0.62d, -0.42d, -0.72d, -0.26d, -0.9d)));
    }

    private static PolygonShape createBurningTreeShape(Color innerFlamesColor, Color outerFlamesColor,
                                                       Color charredTreeColor) {
        return new PolygonShape(List.of(
                // Outer flames
                PolygonShape.Part.of(outerFlamesColor,
                        -0.42d, 0.9d, -0.76d, 0.6d, -0.9d, 0.1d, -0.68d, -0.42d, -0.56d, -0.06d,
                        -0.36d, -0.72d, -0.18d, -0.42d, 0.06d, -0.99d, 0.26d, -0.4d, 0.46d, -0.66d,
                        0.58d, -0.04d, 0.76d, -0.3d, 0.88d, 0.2d, 0.74d, 0.62d, 0.42d, 0.9d),
                // Inner flames
                PolygonShape.Part.of(innerFlamesColor,
                        -0.34d, 0.86d, -0.6d, 0.5d, -0.66d, 0.16d, -0.46d, 0.22d, -0.32d, -0.3d,
                        -0.16d, -0.1d, 0.04d, -0.6d, 0.2d, -0.06d, 0.38d, -0.24d, 0.46d, 0.22d,
                        0.64d, 0.1d, 0.58d, 0.52d, 0.34d, 0.86d),
                // Charred tree
                PolygonShape.Part.of(charredTreeColor,
                        -0.09d, 0.92d, -0.06d, 0.42d, -0.36d, 0.1d, -0.29d, 0.04d, -0.05d, 0.24d,
                        -0.03d, -0.26d, 0.05d, -0.26d, 0.06d, 0.1d, 0.28d, -0.06d, 0.33d, 0.01d,
                        0.07d, 0.3d, 0.09d, 0.92d)));
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, ForestConfig config, CellDimension cellDimension) {
        Color backgroundColor = renderDescriptorRegistry
                .requireByDescriptorId(ForestEntity.EMPTY.descriptorId())
                .colorOrFallback();
        painters.base().fillCanvasBackground(backgroundColor);

        double strokeLineWidth = computeStrokeLineWidth(cellDimension);
        double circleStrokeLineWidth = computeCircleStrokeLineWidth(cellDimension);

        cellDrawer = switch (resolveCellDisplayMode(config.cellDisplayMode(), cellDimension)) {
            case CellDisplayMode.SHAPE -> (descriptor, painter, cell, _) ->
                    painter.drawCell(
                            cell.coordinate(),
                            descriptor.color(),
                            null,
                            NO_STROKE_LINE_WIDTH);
            case CellDisplayMode.SHAPE_BORDERED -> (descriptor, painter, cell, _) ->
                    painter.drawCell(
                            cell.coordinate(),
                            descriptor.color(),
                            descriptor.borderColorAsOptional().orElse(backgroundColor),
                            strokeLineWidth);
            case CellDisplayMode.CIRCLE -> (descriptor, painter, cell, _) ->
                    painter.drawCellInnerCircle(
                            cell.coordinate(),
                            descriptor.color(),
                            null,
                            NO_STROKE_LINE_WIDTH,
                            StrokeType.INSIDE);
            case CellDisplayMode.CIRCLE_BORDERED -> (descriptor, painter, cell, _) ->
                    painter.drawCellInnerCircle(
                            cell.coordinate(),
                            descriptor.color(),
                            descriptor.borderColorAsOptional().orElse(backgroundColor),
                            circleStrokeLineWidth,
                            StrokeType.INSIDE);
            case CellDisplayMode.EMOJI -> {
                Font emojiFont = Objects.requireNonNull(cellEmojiFont);
                yield (descriptor, painter, cell, _) ->
                        painter.drawCenteredTextInCell(
                                cell.coordinate(),
                                descriptor.entityDescriptor().emojiAsOptional().orElse("#"),
                                descriptor.colorOrFallback(),
                                emojiFont);
            }
            case CellDisplayMode.SYMBOL -> (_, painter, cell, _) ->
                    painter.drawPolygonShapeInCell(
                            cell.coordinate(),
                            cell.entity().isBurning() ? burningTreeShape : treeShape);
        };
    }

    @Override
    protected void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                 @Nullable GridCell<ForestEntity> oldGridCell,
                                                 @Nullable GridCell<ForestEntity> newGridCell) {
        if (oldGridCell != null) {
            painter.clearCanvasBackground();
        }
        if (newGridCell != null) {
            drawSelectionMarker(painter, newGridCell.coordinate(), SELECTED_STROKE_COLOR);
        }
    }

    @Override
    protected void drawSimulation(CanvasPainters painters,
                                  WritableGridModel<ForestEntity> currentGridModel,
                                  int stepCount,
                                  int lastDrawnStepCount) {
        CellDrawer<ForestEntity> drawer = cellDrawer;
        if (drawer == null) {
            AppLogger.warn("ForestMainView: Skipping canvas draw: drawer is not initialized");
            return;
        }

        painters.dynamic().clearCanvasBackground();

        Consumer<GridCell<ForestEntity>> drawCell = cell -> drawer.draw(
                renderDescriptorRegistry.requireByDescriptorId(cell.descriptorId()),
                painters.dynamic(), cell, stepCount);

        // draw tree cells first
        currentGridModel.filteredCells(ForestEntity::isTree)
                .forEach(drawCell);

        // then draw burning cells on top for better visibility
        currentGridModel.filteredCells(ForestEntity::isBurning)
                .forEach(drawCell);
    }

    @Override
    protected List<SimulationUserActionDescriptor<NoUserActionContext>> createUserActionDescriptors() {
        return List.of(new SimulationUserActionDescriptor<>(
                FOREST_TOOL_ID_CYCLE_STATE,
                NoUserActionContext.NO_CONTEXT,
                SimulationUserActionScope.SELECTED_CELL,
                FOREST_TOOLBAR_CYCLE_STATE,
                FOREST_TOOLBAR_CYCLE_STATE_TOOLTIP));
    }

}
