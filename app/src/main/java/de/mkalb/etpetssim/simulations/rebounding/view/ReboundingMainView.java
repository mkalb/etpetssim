package de.mkalb.etpetssim.simulations.rebounding.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingConfig;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingSimulationManager;
import de.mkalb.etpetssim.simulations.rebounding.model.ReboundingStatistics;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.Rebounder;
import de.mkalb.etpetssim.simulations.rebounding.model.entity.ReboundingEntity;
import de.mkalb.etpetssim.simulations.rebounding.shared.ReboundingUserActionContext;
import de.mkalb.etpetssim.simulations.rebounding.viewmodel.ReboundingEditToolBarViewModel;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.PolygonShape;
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

    /**
     * The minimum inner radius of a cell in pixels for the chevron of a rebounder; in smaller cells, the chevron would
     * be hard to recognize.
     */
    private static final double MIN_CHEVRON_INNER_RADIUS = 4.0d;

    private final ReboundingEditToolBarViewModel editToolBarViewModel;
    private final PolygonShape chevronShape;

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
        chevronShape = createChevronShape(renderDescriptorRegistry
                .requireByDescriptorId(ReboundingEntity.DESCRIPTOR_ID_GROUND)
                .colorOrFallback());
    }

    private static PolygonShape createChevronShape(Color cutoutColor) {
        return new PolygonShape(List.of(
                PolygonShape.Part.of(cutoutColor,
                        0.0d, -0.66d, 0.62d, 0.02d, 0.62d, 0.46d, 0.0d, -0.2d, -0.62d, 0.46d,
                        -0.62d, 0.02d)));
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, ReboundingConfig config, CellDimension cellDimension) {
        Color backgroundColor = renderDescriptorRegistry
                .requireByDescriptorId(ReboundingEntity.DESCRIPTOR_ID_GROUND)
                .colorOrFallback();
        editToolBarViewModel.updateAvailableDirections(config);
        painters.base().fillCanvasBackground(backgroundColor);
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
        painters.dynamic().clearCanvasBackground();

        currentGridModel.nonDefaultCells()
                .forEach(cell -> drawCell(painters.dynamic(), cell));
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

    private void drawCell(FXGridCanvasPainter painter, GridCell<ReboundingEntity> cell) {
        CellDimension cellDimension = painter.cellDimension();
        Color color = renderDescriptorRegistry
                .requireByDescriptorId(cell.descriptorId())
                .colorOrFallback();
        // Only rebounders are drawn as circles, so that walls stay closed and differ from them in shape
        if ((cell.entity() instanceof Rebounder rebounder) && isInnerCircleVisible(cellDimension)) {
            painter.drawCellInnerCircle(cell.coordinate(), color, null, NO_STROKE_LINE_WIDTH, StrokeType.INSIDE);
            if (cellDimension.innerRadius() >= MIN_CHEVRON_INNER_RADIUS) {
                painter.drawPolygonShapeInCell(cell.coordinate(), chevronShape, rebounder.direction());
            }
        } else {
            painter.drawCell(cell.coordinate(), color, null, NO_STROKE_LINE_WIDTH);
        }
    }

}
