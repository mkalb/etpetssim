package de.mkalb.etpetssim.simulations.rebounding.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.CellDrawer;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConfig;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingSimulationManager;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingStatistics;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import de.mkalb.etpetssim.simulations.rebounding.shared.ReboundingUserActionContext;
import de.mkalb.etpetssim.simulations.rebounding.viewmodel.ReboundingEditToolBarViewModel;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/**
 * Main view of the Rebound arena.
 */
public final class ReboundingMainView
        extends AbstractMainView<
        ReboundingEntity,
        GridCell<ReboundingEntity>,
        WritableGridModel<ReboundingEntity>,
        ReboundingConfig,
        ReboundingStatistics,
        ReboundingSimulationManager,
        ReboundingUserActionContext,
        ReboundingObservationView> {

    private static final Color SELECTED_STROKE_COLOR = Color.WHITE;
    private static final String REBOUNDING_TOOL_ID_ADD_REBOUNDER = "rebounding.addRebounder";
    private static final String REBOUNDING_TOOL_ID_ADD_WALL = "rebounding.addWall";
    private static final String REBOUNDING_TOOL_ID_FILL_WALLS = "rebounding.fillWalls";
    private static final String REBOUNDING_TOOL_ID_REMOVE_REBOUNDER = "rebounding.removeRebounder";
    private static final String REBOUNDING_TOOL_ID_REMOVE_WALL = "rebounding.removeWall";
    private static final String REBOUNDING_TOOLBAR_ADD_REBOUNDER = "rebounding.toolbar.addrebounder";
    private static final String REBOUNDING_TOOLBAR_ADD_REBOUNDER_DIRECTION =
            "rebounding.toolbar.addrebounder.direction";
    private static final String REBOUNDING_TOOLBAR_ADD_REBOUNDER_DIRECTION_TOOLTIP =
            "rebounding.toolbar.addrebounder.direction.tooltip";
    private static final String REBOUNDING_TOOLBAR_ADD_REBOUNDER_TOOLTIP = "rebounding.toolbar.addrebounder.tooltip";
    private static final String REBOUNDING_TOOLBAR_ADD_WALL = "rebounding.toolbar.addwall";
    private static final String REBOUNDING_TOOLBAR_ADD_WALL_TOOLTIP = "rebounding.toolbar.addwall.tooltip";
    private static final String REBOUNDING_TOOLBAR_FILL_WALLS = "rebounding.toolbar.fillwalls";
    private static final String REBOUNDING_TOOLBAR_FILL_WALLS_TOOLTIP = "rebounding.toolbar.fillwalls.tooltip";
    private static final String REBOUNDING_TOOLBAR_REMOVE_REBOUNDER = "rebounding.toolbar.removerebounder";
    private static final String REBOUNDING_TOOLBAR_REMOVE_REBOUNDER_TOOLTIP =
            "rebounding.toolbar.removerebounder.tooltip";
    private static final String REBOUNDING_TOOLBAR_REMOVE_WALL = "rebounding.toolbar.removewall";
    private static final String REBOUNDING_TOOLBAR_REMOVE_WALL_TOOLTIP = "rebounding.toolbar.removewall.tooltip";

    private final ReboundingEditToolBarViewModel editToolBarViewModel;
    private @Nullable CellDrawer<ReboundingEntity> cellDrawer;

    public ReboundingMainView(MainViewModel<ReboundingEntity, GridCell<ReboundingEntity>,
                                      WritableGridModel<ReboundingEntity>, ReboundingConfig, ReboundingStatistics,
                                      ReboundingSimulationManager, ReboundingUserActionContext> viewModel,
                              ReboundingEditToolBarViewModel editToolBarViewModel,
                              GridEntityDescriptorRegistry entityDescriptorRegistry,
                              ReboundingConfigView configView,
                              ControlView controlView,
                              ReboundingObservationView observationView) {
        super(viewModel,
                configView,
                controlView,
                observationView,
                entityDescriptorRegistry);
        this.editToolBarViewModel = editToolBarViewModel;
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, ReboundingConfig config, CellDimension cellDimension) {
        Color backgroundColor = renderDescriptorRegistry
                .requireByDescriptorId(ReboundingEntity.DESCRIPTOR_ID_GROUND)
                .colorOrFallback();
        editToolBarViewModel.updateAvailableDirections(config);
        painters.base().fillCanvasBackground(backgroundColor);

        cellDrawer = switch (resolveCellDisplayMode(config.cellDisplayMode(), cellDimension)) {
            case SHAPE -> (descriptor, painter, cell, _) ->
                    painter.drawCell(
                            cell.coordinate(),
                            descriptor.colorOrFallback(),
                            null,
                            NO_STROKE_LINE_WIDTH);
            case CIRCLE -> (descriptor, painter, cell, _) -> {
                // Only rebounders are drawn as circles, so that walls stay closed and differ from them in shape
                if (cell.entity().isRebounder()) {
                    painter.drawCellInnerCircle(
                            cell.coordinate(),
                            descriptor.colorOrFallback(),
                            null,
                            NO_STROKE_LINE_WIDTH,
                            StrokeType.INSIDE);
                } else {
                    painter.drawCell(
                            cell.coordinate(),
                            descriptor.colorOrFallback(),
                            null,
                            NO_STROKE_LINE_WIDTH);
                }
            };
            case SHAPE_BORDERED, CIRCLE_BORDERED, EMOJI, SYMBOL -> throw new IllegalArgumentException(
                    "cellDisplayMode must be SHAPE or CIRCLE, but was: " + config.cellDisplayMode());
        };
    }

    @Override
    protected void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                 @Nullable GridCell<ReboundingEntity> oldGridCell,
                                                 @Nullable GridCell<ReboundingEntity> newGridCell) {
        if (oldGridCell != null) {
            painter.clearCanvasBackground();
        }
        if (newGridCell != null) {
            drawSelectionMarker(painter, newGridCell.coordinate(), SELECTED_STROKE_COLOR);
        }
    }

    @Override
    protected void drawSimulation(CanvasPainters painters,
                                  WritableGridModel<ReboundingEntity> currentGridModel,
                                  int stepCount,
                                  int lastDrawnStepCount) {
        if (cellDrawer == null) {
            AppLogger.warn("ReboundingMainView: Skipping canvas draw: cellDrawer is not initialized");
            return;
        }

        painters.dynamic().clearCanvasBackground();

        currentGridModel.nonDefaultCells()
                .forEach(cell -> cellDrawer.draw(
                        renderDescriptorRegistry.requireByDescriptorId(cell.descriptorId()),
                        painters.dynamic(), cell, stepCount));
    }

    @Override
    protected List<SimulationUserActionDescriptor<ReboundingUserActionContext>> createUserActionDescriptors() {
        return List.of(
                new SimulationUserActionDescriptor<>(
                        REBOUNDING_TOOL_ID_ADD_WALL,
                        ReboundingUserActionContext.FixedAction.ADD_WALL,
                        SimulationUserActionScope.SELECTED_CELL,
                        REBOUNDING_TOOLBAR_ADD_WALL,
                        REBOUNDING_TOOLBAR_ADD_WALL_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        REBOUNDING_TOOL_ID_REMOVE_WALL,
                        ReboundingUserActionContext.FixedAction.REMOVE_WALL,
                        SimulationUserActionScope.SELECTED_CELL,
                        REBOUNDING_TOOLBAR_REMOVE_WALL,
                        REBOUNDING_TOOLBAR_REMOVE_WALL_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        REBOUNDING_TOOL_ID_REMOVE_REBOUNDER,
                        ReboundingUserActionContext.FixedAction.REMOVE_REBOUNDER,
                        SimulationUserActionScope.SELECTED_CELL,
                        REBOUNDING_TOOLBAR_REMOVE_REBOUNDER,
                        REBOUNDING_TOOLBAR_REMOVE_REBOUNDER_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        REBOUNDING_TOOL_ID_FILL_WALLS,
                        ReboundingUserActionContext.FixedAction.FILL_WALLS,
                        SimulationUserActionScope.GLOBAL,
                        REBOUNDING_TOOLBAR_FILL_WALLS,
                        REBOUNDING_TOOLBAR_FILL_WALLS_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        REBOUNDING_TOOL_ID_ADD_REBOUNDER,
                        SimulationUserActionScope.SELECTED_CELL,
                        REBOUNDING_TOOLBAR_ADD_REBOUNDER,
                        REBOUNDING_TOOLBAR_ADD_REBOUNDER_TOOLTIP,
                        () -> editToolBarViewModel.resolveSelectedAddRebounderContext()
                                .map(Function.identity())));
    }

    @Override
    protected Node createEditToolBarOptionPanel(ObjectProperty<String> selectedToolId) {
        return createOptionPanel(createConfigDependentChoiceOptionBox(
                editToolBarViewModel.directionChoices(),
                direction -> AppLocalization.getText(direction.nameResourceKey()),
                REBOUNDING_TOOLBAR_ADD_REBOUNDER_DIRECTION,
                REBOUNDING_TOOLBAR_ADD_REBOUNDER_DIRECTION_TOOLTIP,
                REBOUNDING_TOOL_ID_ADD_REBOUNDER,
                selectedToolId));
    }

}
