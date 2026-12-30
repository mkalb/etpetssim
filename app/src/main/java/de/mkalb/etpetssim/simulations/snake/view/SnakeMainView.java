package de.mkalb.etpetssim.simulations.snake.view;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.GridCell;
import de.mkalb.etpetssim.engine.model.WritableGridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.engine.neighborhood.CompassDirection;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.view.EntityRenderDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.snake.model.SnakeConfig;
import de.mkalb.etpetssim.simulations.snake.model.SnakeLookup;
import de.mkalb.etpetssim.simulations.snake.model.SnakeSimulationManager;
import de.mkalb.etpetssim.simulations.snake.model.SnakeStatistics;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeEntity;
import de.mkalb.etpetssim.simulations.snake.model.entity.SnakeHead;
import de.mkalb.etpetssim.simulations.snake.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.snake.shared.SnakeUserActionContext;
import de.mkalb.etpetssim.simulations.snake.viewmodel.SnakeEditToolBarViewModel;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.PolygonShape;
import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Main view of Snake.
 */
public final class SnakeMainView
        extends AbstractMainView<
        SnakeEntity,
        GridCell<SnakeEntity>,
        WritableGridModel<SnakeEntity>,
        SnakeConfig,
        SnakeStatistics,
        SnakeSimulationManager,
        SnakeUserActionContext,
        SnakeObservationView> {

    private static final String SNAKE_TOOLBAR_ADD_FOOD = "snake.toolbar.addfood";
    private static final String SNAKE_TOOLBAR_ADD_FOOD_TOOLTIP = "snake.toolbar.addfood.tooltip";
    private static final String SNAKE_TOOLBAR_ADD_SNAKE = "snake.toolbar.addsnake";
    private static final String SNAKE_TOOLBAR_ADD_SNAKE_STRATEGY = "snake.toolbar.addsnake.strategy";
    private static final String SNAKE_TOOLBAR_ADD_SNAKE_STRATEGY_TOOLTIP = "snake.toolbar.addsnake.strategy.tooltip";
    private static final String SNAKE_TOOLBAR_ADD_SNAKE_TOOLTIP = "snake.toolbar.addsnake.tooltip";
    private static final String SNAKE_TOOLBAR_ADD_WALL = "snake.toolbar.addwall";
    private static final String SNAKE_TOOLBAR_ADD_WALL_TOOLTIP = "snake.toolbar.addwall.tooltip";
    private static final String SNAKE_TOOLBAR_REMOVE_FOOD = "snake.toolbar.removefood";
    private static final String SNAKE_TOOLBAR_REMOVE_FOOD_TOOLTIP = "snake.toolbar.removefood.tooltip";
    private static final String SNAKE_TOOLBAR_REMOVE_SNAKE = "snake.toolbar.removesnake";
    private static final String SNAKE_TOOLBAR_REMOVE_SNAKE_TOOLTIP = "snake.toolbar.removesnake.tooltip";
    private static final String SNAKE_TOOLBAR_REMOVE_WALL = "snake.toolbar.removewall";
    private static final String SNAKE_TOOLBAR_REMOVE_WALL_TOOLTIP = "snake.toolbar.removewall.tooltip";
    private static final String SNAKE_TOOL_ID_ADD_FOOD = "snake.addFood";
    private static final String SNAKE_TOOL_ID_ADD_SNAKE = "snake.addSnake";
    private static final String SNAKE_TOOL_ID_ADD_WALL = "snake.addWall";
    private static final String SNAKE_TOOL_ID_REMOVE_FOOD = "snake.removeFood";
    private static final String SNAKE_TOOL_ID_REMOVE_SNAKE = "snake.removeSnake";
    private static final String SNAKE_TOOL_ID_REMOVE_WALL = "snake.removeWall";

    // Entity dead colors are derived from the alive colors using two warm dead hues.
    private static final double DEAD_HEAD_HUE = 4.0d;
    private static final double DEAD_SEGMENT_HUE = 22.0d;
    private static final double DEAD_SATURATION = 0.45d;
    private static final double DEAD_FILL_BRIGHTNESS_FACTOR = 0.75d;
    private static final double DEAD_BORDER_BRIGHTNESS_FACTOR = 0.55d;

    /**
     * The minimum inner radius of a cell in pixels for the shape of a snake head; in smaller cells, the shape would be
     * hard to recognize, and the head fills the cell.
     */
    private static final double SNAKE_HEAD_SHAPE_INNER_RADIUS_MIN = 5.0d;

    private static final Color SELECTED_STROKE_COLOR = Color.PINK;

    private final SnakeEditToolBarViewModel editToolBarViewModel;
    private final SnakeColors aliveColors;
    private final SnakeColors deadColors;
    private final PolygonShape aliveHeadShape;
    private final PolygonShape deadHeadShape;

    public SnakeMainView(MainViewModel<SnakeEntity, GridCell<SnakeEntity>, WritableGridModel<SnakeEntity>,
                                 SnakeConfig, SnakeStatistics, SnakeSimulationManager,
                                 SnakeUserActionContext> viewModel,
                         SnakeEditToolBarViewModel editToolBarViewModel,
                         GridEntityDescriptorRegistry entityDescriptorRegistry,
                         SnakeConfigView configView,
                         ControlView controlView,
                         SnakeObservationView observationView) {
        super(viewModel,
                configView,
                controlView,
                observationView,
                entityDescriptorRegistry);
        this.editToolBarViewModel = editToolBarViewModel;

        // Alive colors are defined in EntityDescriptors.
        var headDescriptor = renderDescriptorRegistry.requireByDescriptorId(SnakeEntity.DESCRIPTOR_ID_SNAKE_HEAD);
        var segmentDescriptor = renderDescriptorRegistry.requireByDescriptorId(SnakeEntity.DESCRIPTOR_ID_SNAKE_SEGMENT);
        aliveColors = new SnakeColors(
                Objects.requireNonNull(headDescriptor.color()),
                Objects.requireNonNull(segmentDescriptor.color()),
                Objects.requireNonNull(segmentDescriptor.borderColor()));
        deadColors = toDeadColors(aliveColors);

        Color groundColor = renderDescriptorRegistry
                .requireByDescriptorId(SnakeEntity.DESCRIPTOR_ID_GROUND)
                .colorOrFallback();
        aliveHeadShape = createHeadShape(aliveColors.head(), groundColor);
        deadHeadShape = createHeadShape(deadColors.head(), groundColor);
    }

    private static PolygonShape createHeadShape(Color bodyColor, Color eyeColor) {
        return new PolygonShape(List.of(
                // Head
                PolygonShape.Part.of(bodyColor,
                        0.0d, -1.0d, 0.42d, -0.93d, 0.76d, -0.67d, 0.98d, -0.26d, 0.98d, 0.3d,
                        0.56d, 1.0d, -0.56d, 1.0d, -0.98d, 0.3d, -0.98d, -0.26d, -0.76d, -0.67d,
                        -0.42d, -0.93d),
                // Eye, right
                PolygonShape.Part.of(eyeColor,
                        0.52d, -0.58d, 0.73d, -0.37d, 0.52d, -0.16d, 0.31d, -0.37d),
                // Eye, left
                PolygonShape.Part.of(eyeColor,
                        -0.31d, -0.37d, -0.52d, -0.16d, -0.73d, -0.37d, -0.52d, -0.58d),
                // Nostril, right
                PolygonShape.Part.of(eyeColor,
                        0.18d, -0.865d, 0.255d, -0.79d, 0.18d, -0.715d, 0.105d, -0.79d),
                // Nostril, left
                PolygonShape.Part.of(eyeColor,
                        -0.105d, -0.79d, -0.18d, -0.715d, -0.255d, -0.79d, -0.18d, -0.865d)));
    }

    private static SnakeColors toDeadColors(SnakeColors aliveColors) {
        return new SnakeColors(
                toDeadColor(aliveColors.head(), DEAD_HEAD_HUE, DEAD_FILL_BRIGHTNESS_FACTOR),
                toDeadColor(aliveColors.segment(), DEAD_SEGMENT_HUE, DEAD_FILL_BRIGHTNESS_FACTOR),
                toDeadColor(aliveColors.segmentBorder(), DEAD_SEGMENT_HUE, DEAD_BORDER_BRIGHTNESS_FACTOR));
    }

    private static Color toDeadColor(Color aliveColor, double deadHue, double brightnessFactor) {
        return Color.hsb(deadHue, DEAD_SATURATION, aliveColor.getBrightness() * brightnessFactor);
    }

    private static void drawFood(FXGridCanvasPainter painter, CellDimension cellDimension,
                                 GridCoordinate coordinate, EntityRenderDescriptor foodDescriptor) {
        if (isInnerCircleVisible(cellDimension)) {
            // The full shape width, because the thinner circle width is too faint here
            painter.drawCellInnerCircle(coordinate, foodDescriptor.color(), foodDescriptor.borderColor(),
                    computeStrokeLineWidth(cellDimension), StrokeType.INSIDE);
        } else {
            painter.drawCell(coordinate, foodDescriptor.color(), null, NO_STROKE_LINE_WIDTH);
        }
    }

    private static void drawSegment(FXGridCanvasPainter painter, CellDimension cellDimension,
                                    GridCoordinate coordinate, Color color, Color borderColor) {
        // The border lies completely inside the cell. It has half the usual width, because a border centered on the
        // cell edge also covers only half of its width inside the cell.
        double strokeLineWidth = computeStrokeLineWidth(cellDimension) / 2.0d;
        double scale = 1.0d - (strokeLineWidth / (2.0d * cellDimension.innerRadius()));
        painter.drawScaledCell(coordinate, color, borderColor, strokeLineWidth, scale);
    }

    private static void drawSnakeOutline(FXGridCanvasPainter painter, GridCell<SnakeHead> headCell) {
        drawSegmentOutlines(painter, headCell.entity());
        drawCellOutline(painter, headCell.coordinate());
    }

    private static void drawSegmentOutlines(FXGridCanvasPainter painter, SnakeHead head) {
        for (GridCoordinate coordinate : head.currentSegments()) {
            drawCellOutline(painter, coordinate);
        }
    }

    private static void drawCellOutline(FXGridCanvasPainter painter, GridCoordinate coordinate) {
        painter.drawCell(coordinate, null, SELECTED_STROKE_COLOR, SELECTED_STROKE_LINE_WIDTH);
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, SnakeConfig config, CellDimension cellDimension) {
        Color backgroundColor = renderDescriptorRegistry
                .requireByDescriptorId(SnakeEntity.DESCRIPTOR_ID_GROUND)
                .colorOrFallback();
        painters.base().fillCanvasBackground(backgroundColor);
    }

    @Override
    protected void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                 @Nullable GridCell<SnakeEntity> oldGridCell,
                                                 @Nullable GridCell<SnakeEntity> newGridCell) {
        if (oldGridCell != null) {
            painter.clearCanvasBackground();
        }
        if (newGridCell != null) {
            drawSelectionMarker(painter, newGridCell.coordinate(), SELECTED_STROKE_COLOR);
            if (newGridCell.entity() instanceof SnakeHead head) {
                drawSegmentOutlines(painter, head);
            } else if (newGridCell.entity() == TerrainConstant.SNAKE_SEGMENT) {
                SnakeLookup.findHeadCellBySegment(viewModel.getCurrentGridModel(), newGridCell.coordinate())
                        .ifPresent(headCell -> drawSnakeOutline(painter, headCell));
            }
        }
    }

    @Override
    protected void drawSimulation(CanvasPainters painters,
                                  WritableGridModel<SnakeEntity> currentGridModel,
                                  int stepCount,
                                  int lastDrawnStepCount) {
        painters.dynamic().clearCanvasBackground();

        var wallDescriptor = renderDescriptorRegistry.requireByDescriptorId(SnakeEntity.DESCRIPTOR_ID_WALL);
        var growthFoodDescriptor = renderDescriptorRegistry
                .requireByDescriptorId(SnakeEntity.DESCRIPTOR_ID_GROWTH_FOOD);
        CellDimension cellDimension = painters.dynamic().cellDimension();
        double wallStrokeLineWidth = computeStrokeLineWidth(cellDimension);

        currentGridModel.filteredCoordinates(SnakeEntity::isWall)
                .forEach(coordinate ->
                        painters.dynamic().drawCell(coordinate, wallDescriptor.color(), wallDescriptor.borderColor(),
                                wallStrokeLineWidth));
        currentGridModel.filteredCoordinates(SnakeEntity::isFood)
                .forEach(coordinate -> drawFood(painters.dynamic(), cellDimension, coordinate, growthFoodDescriptor));

        // All segments before all heads, so that no segment covers the head of an adjacent snake
        var snakeCells = currentGridModel.filteredCells(SnakeEntity::isAgent);
        for (var cell : snakeCells) {
            if (cell.entity() instanceof SnakeHead head) {
                drawSegments(painters.dynamic(), cellDimension, head);
            }
        }
        for (var cell : snakeCells) {
            if (cell.entity() instanceof SnakeHead head) {
                drawHead(painters.dynamic(), cellDimension, cell.coordinate(), head);
            }
        }
    }

    @Override
    protected List<SimulationUserActionDescriptor<SnakeUserActionContext>> createUserActionDescriptors() {
        return List.of(
                new SimulationUserActionDescriptor<>(
                        SNAKE_TOOL_ID_ADD_WALL,
                        SnakeUserActionContext.FixedAction.ADD_WALL,
                        SimulationUserActionScope.SELECTED_CELL,
                        SNAKE_TOOLBAR_ADD_WALL,
                        SNAKE_TOOLBAR_ADD_WALL_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        SNAKE_TOOL_ID_REMOVE_WALL,
                        SnakeUserActionContext.FixedAction.REMOVE_WALL,
                        SimulationUserActionScope.SELECTED_CELL,
                        SNAKE_TOOLBAR_REMOVE_WALL,
                        SNAKE_TOOLBAR_REMOVE_WALL_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        SNAKE_TOOL_ID_ADD_FOOD,
                        SnakeUserActionContext.FixedAction.ADD_FOOD,
                        SimulationUserActionScope.SELECTED_CELL,
                        SNAKE_TOOLBAR_ADD_FOOD,
                        SNAKE_TOOLBAR_ADD_FOOD_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        SNAKE_TOOL_ID_REMOVE_FOOD,
                        SnakeUserActionContext.FixedAction.REMOVE_FOOD,
                        SimulationUserActionScope.SELECTED_CELL,
                        SNAKE_TOOLBAR_REMOVE_FOOD,
                        SNAKE_TOOLBAR_REMOVE_FOOD_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        SNAKE_TOOL_ID_REMOVE_SNAKE,
                        SnakeUserActionContext.FixedAction.REMOVE_SNAKE,
                        SimulationUserActionScope.SELECTED_CELL,
                        SNAKE_TOOLBAR_REMOVE_SNAKE,
                        SNAKE_TOOLBAR_REMOVE_SNAKE_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        SNAKE_TOOL_ID_ADD_SNAKE,
                        SimulationUserActionScope.SELECTED_CELL,
                        SNAKE_TOOLBAR_ADD_SNAKE,
                        SNAKE_TOOLBAR_ADD_SNAKE_TOOLTIP,
                        () -> Optional.of(editToolBarViewModel.getSelectedStrategy())
                                .map(SnakeUserActionContext.AddSnake::new)
                                .map(Function.identity())));
    }

    @Override
    protected Node createEditToolBarOptionPanel(ObjectProperty<String> selectedToolId) {
        return createOptionPanel(createChoiceOptionBox(
                editToolBarViewModel.selectedStrategyProperty(),
                SNAKE_TOOLBAR_ADD_SNAKE_STRATEGY,
                SNAKE_TOOLBAR_ADD_SNAKE_STRATEGY_TOOLTIP,
                SNAKE_TOOL_ID_ADD_SNAKE,
                selectedToolId));
    }

    private void drawSegments(FXGridCanvasPainter painter, CellDimension cellDimension, SnakeHead head) {
        SnakeColors colors = head.isDead() ? deadColors : aliveColors;
        for (GridCoordinate coordinate : head.currentSegments()) {
            drawSegment(painter, cellDimension, coordinate, colors.segment(), colors.segmentBorder());
        }
    }

    private void drawHead(FXGridCanvasPainter painter, CellDimension cellDimension,
                          GridCoordinate headCoordinate, SnakeHead head) {
        SnakeColors colors = head.isDead() ? deadColors : aliveColors;
        Optional<CompassDirection> direction = head.direction();
        if (cellDimension.innerRadius() < SNAKE_HEAD_SHAPE_INNER_RADIUS_MIN) {
            painter.drawCell(headCoordinate, colors.head(), null, NO_STROKE_LINE_WIDTH);
        } else if (direction.isPresent()) {
            painter.drawPolygonShapeInCell(headCoordinate, head.isDead() ? deadHeadShape : aliveHeadShape,
                    direction.get());
        } else {
            painter.drawCellInnerCircle(headCoordinate, colors.head(), null, NO_STROKE_LINE_WIDTH, StrokeType.INSIDE);
        }
    }

    private record SnakeColors(
            Color head,
            Color segment,
            Color segmentBorder) {
    }

}
