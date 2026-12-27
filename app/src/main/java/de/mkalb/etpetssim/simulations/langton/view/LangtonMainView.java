package de.mkalb.etpetssim.simulations.langton.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.CellDrawer;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.view.EntityRenderDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.langton.model.LangtonCell;
import de.mkalb.etpetssim.simulations.langton.model.LangtonConfig;
import de.mkalb.etpetssim.simulations.langton.model.LangtonGridModel;
import de.mkalb.etpetssim.simulations.langton.model.LangtonSimulationManager;
import de.mkalb.etpetssim.simulations.langton.model.LangtonStatistics;
import de.mkalb.etpetssim.simulations.langton.model.entity.Ant;
import de.mkalb.etpetssim.simulations.langton.model.entity.AntEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.LangtonEntity;
import de.mkalb.etpetssim.simulations.langton.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.langton.shared.LangtonUserActionContext;
import de.mkalb.etpetssim.simulations.langton.viewmodel.LangtonEditToolBarViewModel;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.PolygonShape;
import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Main view of Langton's ant.
 */
public final class LangtonMainView
        extends AbstractMainView<
        LangtonEntity,
        LangtonCell,
        LangtonGridModel,
        LangtonConfig,
        LangtonStatistics,
        LangtonSimulationManager,
        LangtonUserActionContext,
        LangtonObservationView> {

    private static final String LANGTON_TOOL_ID_ADD_ANT = "langton.addAnt";
    private static final String LANGTON_TOOL_ID_REMOVE_ANT = "langton.removeAnt";
    private static final String LANGTON_TOOLBAR_ADD_ANT_DIRECTION = "langton.toolbar.addant.direction";
    private static final String LANGTON_TOOLBAR_ADD_ANT_DIRECTION_TOOLTIP = "langton.toolbar.addant.direction.tooltip";
    private static final String LANGTON_TOOLBAR_ADD_ANT = "langton.toolbar.addant";
    private static final String LANGTON_TOOLBAR_ADD_ANT_TOOLTIP = "langton.toolbar.addant.tooltip";
    private static final String LANGTON_TOOLBAR_REMOVE_ANT = "langton.toolbar.removeant";
    private static final String LANGTON_TOOLBAR_REMOVE_ANT_TOOLTIP = "langton.toolbar.removeant.tooltip";

    private static final Color SELECTED_STROKE_COLOR = Color.RED;
    /**
     * The minimum inner radius of a cell in pixels for the shape of an ant; in smaller cells, the shape would be hard
     * to recognize.
     */
    private static final double MIN_ANT_SHAPE_INNER_RADIUS = 8.0d;

    private final LangtonEditToolBarViewModel editToolBarViewModel;
    private final PolygonShape antShape;
    private @Nullable CellDrawer<TerrainConstant> cellTerrainDrawer;
    private @Nullable CellDrawer<AntEntity> cellAntDrawer;
    private @Nullable LangtonConfig currentConfig;

    public LangtonMainView(MainViewModel<LangtonEntity, LangtonCell, LangtonGridModel, LangtonConfig,
                                   LangtonStatistics, LangtonSimulationManager, LangtonUserActionContext> viewModel,
                           LangtonEditToolBarViewModel editToolBarViewModel,
                           GridEntityDescriptorRegistry entityDescriptorRegistry,
                           LangtonConfigView configView,
                           ControlView controlView,
                           LangtonObservationView observationView) {
        super(viewModel,
                configView,
                controlView,
                observationView,
                entityDescriptorRegistry);
        this.editToolBarViewModel = editToolBarViewModel;
        EntityRenderDescriptor antDescriptor = renderDescriptorRegistry
                .requireByDescriptorId(LangtonEntity.DESCRIPTOR_ID_ANT);
        antShape = createAntShape(antDescriptor.borderColorOrFallback(), antDescriptor.colorOrFallback());
    }

    private static PolygonShape createAntShape(Color bodyColor, Color eyeColor) {
        return new PolygonShape(List.of(
                // Front leg, right
                PolygonShape.Part.of(bodyColor,
                        0.11d, -0.05d, 0.46d, -0.22d, 0.64d, -0.6d, 0.56d, -0.64d, 0.38d, -0.3d,
                        0.05d, -0.15d),
                // Front leg, left
                PolygonShape.Part.of(bodyColor,
                        -0.05d, -0.15d, -0.38d, -0.3d, -0.56d, -0.64d, -0.64d, -0.6d, -0.46d, -0.22d,
                        -0.11d, -0.05d),
                // Middle leg, right
                PolygonShape.Part.of(bodyColor,
                        0.1d, 0.06d, 0.49d, 0.02d, 0.82d, 0.23d, 0.86d, 0.17d, 0.51d, -0.08d,
                        0.1d, -0.06d),
                // Middle leg, left
                PolygonShape.Part.of(bodyColor,
                        -0.1d, -0.06d, -0.51d, -0.08d, -0.86d, 0.17d, -0.82d, 0.23d, -0.49d, 0.02d,
                        -0.1d, 0.06d),
                // Hind leg, right
                PolygonShape.Part.of(bodyColor,
                        0.06d, 0.13d, 0.4d, 0.27d, 0.56d, 0.71d, 0.64d, 0.69d, 0.48d, 0.21d,
                        0.1d, 0.03d),
                // Hind leg, left
                PolygonShape.Part.of(bodyColor,
                        -0.1d, 0.03d, -0.48d, 0.21d, -0.64d, 0.69d, -0.56d, 0.71d, -0.4d, 0.27d,
                        -0.06d, 0.13d),
                // Antenna, right
                PolygonShape.Part.of(bodyColor,
                        0.11d, -0.54d, 0.2d, -0.75d, 0.37d, -0.83d, 0.35d, -0.89d, 0.14d, -0.81d,
                        0.03d, -0.58d),
                // Antenna, left
                PolygonShape.Part.of(bodyColor,
                        -0.03d, -0.58d, -0.14d, -0.81d, -0.35d, -0.89d, -0.37d, -0.83d, -0.2d, -0.75d,
                        -0.11d, -0.54d),
                // Abdomen
                PolygonShape.Part.of(bodyColor,
                        0.0d, 0.16d, 0.15d, 0.22d, 0.28d, 0.42d, 0.27d, 0.64d, 0.15d, 0.86d,
                        0.0d, 0.94d, -0.15d, 0.86d, -0.27d, 0.64d, -0.28d, 0.42d, -0.15d, 0.22d),
                // Thorax
                PolygonShape.Part.of(bodyColor,
                        0.0d, -0.24d, 0.11d, -0.18d, 0.16d, -0.03d, 0.1d, 0.14d, 0.0d, 0.22d,
                        -0.1d, 0.14d, -0.16d, -0.03d, -0.11d, -0.18d),
                // Head
                PolygonShape.Part.of(bodyColor,
                        0.0d, -0.66d, 0.09d, -0.66d, 0.2d, -0.56d, 0.24d, -0.4d, 0.14d, -0.24d,
                        0.0d, -0.2d, -0.14d, -0.24d, -0.24d, -0.4d, -0.2d, -0.56d, -0.09d, -0.66d),
                // Eye, right
                PolygonShape.Part.of(eyeColor,
                        0.13d, -0.52d, 0.18d, -0.47d, 0.13d, -0.41d, 0.08d, -0.47d),
                // Eye, left
                PolygonShape.Part.of(eyeColor,
                        -0.08d, -0.47d, -0.13d, -0.41d, -0.18d, -0.47d, -0.13d, -0.52d)));
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, LangtonConfig config, CellDimension cellDimension) {
        currentConfig = config;
        Color backgroundColor = renderDescriptorRegistry
                .requireByDescriptorId(TerrainConstant.UNVISITED.descriptorId())
                .colorOrFallback();
        editToolBarViewModel.updateAvailableDirections(config);
        painters.base().fillCanvasBackground(backgroundColor);

        // Half the shared width, because a wide border in the background color breaks up the patterns
        double strokeLineWidth = computeStrokeLineWidth(cellDimension) / 2.0d;

        cellTerrainDrawer = switch (config.cellDisplayMode()) {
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
                            backgroundColor,
                            strokeLineWidth);
            case CellDisplayMode.CIRCLE, CellDisplayMode.CIRCLE_BORDERED, CellDisplayMode.EMOJI,
                 CellDisplayMode.SYMBOL ->
                    throw new IllegalArgumentException("cellDisplayMode must be SHAPE or SHAPE_BORDERED, but was: "
                            + config.cellDisplayMode());
        };
        cellAntDrawer = (descriptor, painter, cell, _) -> drawAnt(descriptor, painter, cell, cellDimension);
    }

    @Override
    protected void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                 @Nullable LangtonCell oldGridCell,
                                                 @Nullable LangtonCell newGridCell) {
        if (oldGridCell != null) {
            painter.clearCanvasBackground();
        }
        if (newGridCell != null) {
            drawSelectionMarker(painter, newGridCell.coordinate(), SELECTED_STROKE_COLOR);
        }
    }

    @Override
    protected void drawSimulation(CanvasPainters painters,
                                  LangtonGridModel currentGridModel,
                                  int stepCount,
                                  int lastDrawnStepCount) {
        if ((cellTerrainDrawer == null) || (cellAntDrawer == null)) {
            AppLogger.warn("LangtonMainView: Skipping canvas draw: cell drawers are not initialized");
            return;
        }

        painters.dynamic().clearCanvasBackground();

        var terrainModel = currentGridModel.terrainModel();
        var antModel = currentGridModel.antModel();

        if ((lastDrawnStepCount + 1) < stepCount) {
            terrainModel.nonDefaultCells()
                    .forEach(terrainCell -> cellTerrainDrawer.draw(
                            renderDescriptorRegistry.requireByDescriptorId(terrainCell.descriptorId()),
                            painters.base(), terrainCell, stepCount));
            antModel.nonDefaultCells()
                    .forEach(antCell -> cellAntDrawer.draw(
                            renderDescriptorRegistry.requireByDescriptorId(antCell.descriptorId()),
                            painters.dynamic(), antCell, stepCount));
        } else {
            for (GridCell<AntEntity> antCell : antModel.nonDefaultCells()) {
                GridCell<TerrainConstant> terrainCell = terrainModel.getGridCell(antCell.coordinate());
                cellTerrainDrawer.draw(
                        renderDescriptorRegistry.requireByDescriptorId(terrainCell.descriptorId()),
                        painters.base(), terrainCell, stepCount);
                cellAntDrawer.draw(
                        renderDescriptorRegistry.requireByDescriptorId(antCell.descriptorId()),
                        painters.dynamic(), antCell, stepCount);
            }
        }
    }

    @Override
    protected List<SimulationUserActionDescriptor<LangtonUserActionContext>> createUserActionDescriptors() {
        return List.of(
                new SimulationUserActionDescriptor<>(
                        LANGTON_TOOL_ID_REMOVE_ANT,
                        LangtonUserActionContext.FixedAction.REMOVE_ANT,
                        SimulationUserActionScope.SELECTED_CELL,
                        LANGTON_TOOLBAR_REMOVE_ANT,
                        LANGTON_TOOLBAR_REMOVE_ANT_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        LANGTON_TOOL_ID_ADD_ANT,
                        SimulationUserActionScope.SELECTED_CELL,
                        LANGTON_TOOLBAR_ADD_ANT,
                        LANGTON_TOOLBAR_ADD_ANT_TOOLTIP,
                        () -> resolveSelectedAddAntContext().map(Function.identity())));
    }

    @Override
    protected Node createEditToolBarOptionPanel(ObjectProperty<String> selectedToolId) {
        return createOptionPanel(createConfigDependentChoiceOptionBox(
                editToolBarViewModel.directionChoices(),
                direction -> AppLocalization.getText(direction.nameResourceKey()),
                LANGTON_TOOLBAR_ADD_ANT_DIRECTION,
                LANGTON_TOOLBAR_ADD_ANT_DIRECTION_TOOLTIP,
                LANGTON_TOOL_ID_ADD_ANT,
                selectedToolId));
    }

    private void drawAnt(EntityRenderDescriptor descriptor,
                         FXGridCanvasPainter painter,
                         GridCell<AntEntity> cell,
                         CellDimension cellDimension) {
        if ((cellDimension.innerRadius() >= MIN_ANT_SHAPE_INNER_RADIUS)
                && (cell.entity() instanceof Ant ant)) {
            painter.drawCell(cell.coordinate(), descriptor.color(), null, NO_STROKE_LINE_WIDTH);
            painter.drawPolygonShapeInCell(cell.coordinate(), antShape, ant.direction());
        } else if (cellDimension.innerRadius() > 2.0d) {
            painter.drawCellInnerCircle(cell.coordinate(), descriptor.color(), null, NO_STROKE_LINE_WIDTH,
                    StrokeType.INSIDE);
        } else {
            painter.drawCell(cell.coordinate(), descriptor.color(), null, NO_STROKE_LINE_WIDTH);
        }
    }

    private Optional<LangtonUserActionContext.AddAnt> resolveSelectedAddAntContext() {
        LangtonConfig config = currentConfig;
        if (config == null) {
            return Optional.empty();
        }
        return editToolBarViewModel.resolveSelectedAddAntContext(config, selectedCoordinate());
    }

    private @Nullable GridCoordinate selectedCoordinate() {
        LangtonCell selectedCell = viewModel.selectedGridCellProperty().get();
        return (selectedCell == null) ? null : selectedCell.coordinate();
    }

}
