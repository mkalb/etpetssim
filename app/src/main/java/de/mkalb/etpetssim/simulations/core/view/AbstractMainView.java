package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.CellShape;
import de.mkalb.etpetssim.engine.EdgeBehavior;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.GridStructure;
import de.mkalb.etpetssim.engine.executor.StepTimingStatistics;
import de.mkalb.etpetssim.engine.model.GridCellView;
import de.mkalb.etpetssim.engine.model.GridModel;
import de.mkalb.etpetssim.engine.model.entity.GridEntity;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.SimulationShutdownHandle;
import de.mkalb.etpetssim.simulations.core.model.AbstractSimulationManager;
import de.mkalb.etpetssim.simulations.core.model.SimulationConfig;
import de.mkalb.etpetssim.simulations.core.model.SimulationStatistics;
import de.mkalb.etpetssim.simulations.core.shared.CellDisplayMode;
import de.mkalb.etpetssim.simulations.core.shared.SimulationUserActionContext;
import de.mkalb.etpetssim.simulations.core.viewmodel.ConfigDependentChoices;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationNotificationType;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationStepEvent;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.FXPaintFactory;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import de.mkalb.etpetssim.ui.GridCanvasGeometry;
import de.mkalb.etpetssim.ui.ImageExport;
import de.mkalb.etpetssim.ui.InputChoiceProperty;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Window;
import javafx.util.Subscription;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Abstract base of the main views of the regular 2D simulations.
 *
 * <p>Composes the config, control, and observation regions around the simulation canvas, binds
 * {@link MainViewModel}, and provides drawing and throttling support.
 *
 * @param <ENT> entity type stored in grid cells
 * @param <GC>  grid cell type used for cell selection
 * @param <GM>  grid model type managed by the simulation
 * @param <CON> immutable simulation config type
 * @param <STA> statistics type
 * @param <SM>  concrete simulation manager type
 * @param <CTX> simulation-specific user action context type
 * @param <OV>  observation view type
 */
public abstract class AbstractMainView<
        ENT extends GridEntity,
        GC extends GridCellView<ENT>,
        GM extends GridModel<ENT>,
        CON extends SimulationConfig,
        STA extends SimulationStatistics,
        SM extends AbstractSimulationManager<ENT, GM, CON, STA>,
        CTX extends SimulationUserActionContext,
        OV extends AbstractObservationView<ENT, GC, STA>>
        implements SimulationMainView {

    protected static final double NO_STROKE_LINE_WIDTH = 0.0d;
    /**
     * The line width of the marker of the selected cell in pixels. It does not depend on the cell size, so that the
     * marker stays visible on small cells.
     */
    protected static final double SELECTED_STROKE_LINE_WIDTH = 1.5d;

    private static final double INITIAL_CANVAS_WIDTH = 640.0d;
    private static final double INITIAL_CANVAS_HEIGHT = 480.0d;
    private static final double MAX_CANVAS_WIDTH = 6_400.0d;
    private static final double MAX_CANVAS_HEIGHT = 4_800.0d;
    /**
     * The maximum area of one canvas texture. The texture memory must hold four textures of this size, because JavaFX
     * creates the new texture of a resized canvas before it releases the old one.
     */
    private static final double MAX_CANVAS_TEXTURE_AREA = MAX_CANVAS_WIDTH * MAX_CANVAS_HEIGHT;
    private static final double MAX_CANVAS_TEXTURE_SIDE = 8_192.0d;
    private static final String MAIN_FONT_FAMILY = "Verdana";
    private static final String FALLBACK_FONT_FAMILY = "System";
    private static final double MIN_CELL_FONT_SIZE = 7.0d;
    private static final double MIN_EMOJI_FONT_SIZE = 5.0d;
    private static final double MIN_CIRCLE_INNER_RADIUS = 1.0d;
    /**
     * The minimum inner radius of a cell in pixels for a symbol; in smaller cells, the symbol would be hard to
     * recognize.
     */
    private static final double MIN_SYMBOL_INNER_RADIUS = 5.0d;
    private static final double MIN_CIRCLE_STROKE_LINE_WIDTH = 0.5d;
    private static final double INITIAL_OBSERVATION_WIDTH = 460.0d;
    private static final Color SKIP_OVERLAY_TEXT_COLOR = FXPaintFactory.adjustColorAlpha(FXPaintFactory.BORDER_COLOR,
            0.95);
    private static final Color SKIP_OVERLAY_BACKGROUND_COLOR = FXPaintFactory
            .adjustColorAlpha(FXPaintFactory.BACKGROUND_COLOR, 0.95);
    private static final String SKIP_OVERLAY_SYMBOL = "⏳"; // Hourglass Not Done
    private static final double SKIP_FONT_SIZE = 48.0d;
    private static final double SKIP_PADDING = 24.0d;
    private static final int DRAW_THROTTLER_HISTORY_SIZE = 3;
    private static final int DRAW_THROTTLER_MAX_SKIPS = 4;
    /**
     * Only used for debugging purposes to log draw calls and performance.
     */
    private static final boolean DEBUG_MODE = false;
    private static final String LOG_COMPONENT = "MainView";

    protected final MainViewModel<ENT, GC, GM, CON, STA, SM, CTX> viewModel;
    protected final OV observationView;
    protected final EntityRenderDescriptorRegistry renderDescriptorRegistry;
    private final AbstractConfigView<CON, ?> configView;
    private final ControlView controlView;
    private final Canvas baseCanvas;
    private final Canvas dynamicCanvas;
    private final Canvas overlayCanvas;
    /**
     * The highest display scaling of all screens. It is read once, because JavaFX also keeps the texture scale of an
     * existing canvas when the display scaling changes.
     */
    private final double highestOutputScale;
    private final Group canvasLayerGroup;
    private final ScrollPane canvasScrollPane;
    private final StackPane canvasStackPane;
    private final Label notificationLabel;
    private final EditToolBarView<CTX> editToolBar = new EditToolBarView<>();
    private final Map<Double, Font> fontCache;
    private final DrawCallThrottler drawThrottler = new DrawCallThrottler(DRAW_THROTTLER_HISTORY_SIZE,
            DRAW_THROTTLER_MAX_SKIPS);
    private final BooleanProperty canvasDrawn = new SimpleBooleanProperty();
    private final CanvasImageExporter imageExporter = new CanvasImageExporter();
    private final SimulationShortcuts shortcuts;
    private final CellTooltip cellTooltip;
    protected @Nullable Font cellFont;
    protected @Nullable Font cellEmojiFont;
    private @Nullable CanvasPainters canvasPainters;
    private @Nullable ChangeListener<SimulationNotificationType> notificationListener;
    private @Nullable ChangeListener<@Nullable GC> selectedGridCellListener;
    private Subscription cellTooltipSubscription = Subscription.EMPTY;
    private @Nullable Region mainRegion;
    /**
     * The cell whose marker the overlay shows. It lags behind the selected cell while draws are skipped.
     */
    private @Nullable GC markedGridCell;
    private int lastDrawnStepCount = Integer.MIN_VALUE;
    private boolean skipOverlayActive;

    protected AbstractMainView(MainViewModel<ENT, GC, GM, CON, STA, SM, CTX> viewModel,
                               AbstractConfigView<CON, ?> configView, ControlView controlView, OV observationView,
                               GridEntityDescriptorRegistry entityDescriptorRegistry) {
        this.viewModel = viewModel;
        this.configView = configView;
        this.controlView = controlView;
        this.observationView = observationView;
        renderDescriptorRegistry = EntityRenderDescriptorRegistry.from(entityDescriptorRegistry);
        shortcuts = new SimulationShortcuts(Map.of(
                KeyCode.F2, editToolBar::editModeButton,
                KeyCode.F5, controlView::actionButton,
                KeyCode.F6, controlView::cancelButton,
                KeyCode.F9, configView::toggleButton,
                KeyCode.F12, controlView::exportImageButton));

        baseCanvas = new Canvas(INITIAL_CANVAS_WIDTH, INITIAL_CANVAS_HEIGHT);
        dynamicCanvas = new Canvas(INITIAL_CANVAS_WIDTH, INITIAL_CANVAS_HEIGHT);
        overlayCanvas = new Canvas(INITIAL_CANVAS_WIDTH, INITIAL_CANVAS_HEIGHT);
        highestOutputScale = computeHighestOutputScale();
        cellTooltip = new CellTooltip(overlayCanvas,
                coordinate -> viewModel.findSelectableGridCell(coordinate).flatMap(this::formatCellTooltip));

        // The group is not resizable, so its bounds are exactly the canvases; the overlay stays on top of it
        canvasLayerGroup = new Group(baseCanvas, dynamicCanvas);
        canvasStackPane = new StackPane(canvasLayerGroup, overlayCanvas);

        canvasScrollPane = new ScrollPane();
        canvasScrollPane.getStyleClass().add(FXStyleClasses.SIMULATION_SCROLLPANE);

        fontCache = new HashMap<>();

        notificationLabel = new Label();
        notificationLabel.getStyleClass().add(FXStyleClasses.SIMULATION_NOTIFICATION_LABEL);
        clearNotification();
    }

    protected static double computeStrokeLineWidth(CellDimension cellDimension) {
        if (cellDimension.innerRadius() < 2.0d) {
            return NO_STROKE_LINE_WIDTH;
        }
        return Math.log(cellDimension.innerRadius());
    }

    /**
     * Computes the border width for an inner circle whose border is drawn with
     * {@link StrokeType#INSIDE}, so that the circles of adjacent cells touch without overlapping.
     *
     * <p>It is half of {@link #computeStrokeLineWidth(CellDimension)}, because the border of a cell shape is centered
     * on the cell edge; so both borders cover the same width inside the cell. A border thinner than half a pixel would
     * hardly be visible and is omitted, so circles need larger cells for a border than cell shapes.
     *
     * @param cellDimension the dimension of the cells
     * @return the border width in pixels, at least {@code 0.5}; {@code 0.0} if the cells are too small for a border
     */
    protected static double computeCircleStrokeLineWidth(CellDimension cellDimension) {
        double strokeLineWidth = computeStrokeLineWidth(cellDimension) / 2.0d;
        return (strokeLineWidth < MIN_CIRCLE_STROKE_LINE_WIDTH) ? NO_STROKE_LINE_WIDTH : strokeLineWidth;
    }

    /**
     * Checks whether the inner circle of a cell is large enough to show an entity visibly; otherwise, the entity should
     * fill the whole cell.
     *
     * @param cellDimension the dimension of the cells
     * @return {@code true} if the inner radius is at least 1 pixel
     */
    protected static boolean isInnerCircleVisible(CellDimension cellDimension) {
        return cellDimension.innerRadius() >= MIN_CIRCLE_INNER_RADIUS;
    }

    /**
     * Draws the marker of the selected cell as a circle around the cell.
     *
     * @param painter    the painter of the overlay
     * @param coordinate the coordinate of the selected cell
     * @param color      the color of the marker
     */
    protected static void drawSelectionMarker(FXGridCanvasPainter painter, GridCoordinate coordinate, Color color) {
        painter.drawCellOuterCircle(coordinate, null, color, SELECTED_STROKE_LINE_WIDTH, StrokeType.OUTSIDE);
    }

    /**
     * Computes the number of texture pixels per logical pixel that JavaFX uses for a canvas in each direction.
     *
     * @param highestOutputScale the highest display scaling of all screens ({@code 1.0} for 100 percent)
     * @return the display scaling rounded up to a whole number, at least {@code 1.0}
     */
    static double computeTextureScale(double highestOutputScale) {
        return Math.max(1.0d, Math.ceil(highestOutputScale));
    }

    /**
     * Computes the canvas size in logical pixels for a grid and the display scaling.
     *
     * <p>JavaFX keeps each canvas as a texture and fails to render the window when the textures exceed its texture
     * memory or the maximum texture size of the graphics card. It enlarges the width and the height of the textures by
     * the highest scaling of all screens, rounded up to a whole number (e.g., by 2 at 125 percent). The canvas has the
     * size of the grid if its texture stays within the limits for area and side length; otherwise, width and height are
     * limited separately to a fixed texture size.
     *
     * @param gridDimension      the dimension of the grid in logical pixels
     * @param highestOutputScale the highest display scaling of all screens ({@code 1.0} for 100 percent)
     * @return the canvas size in whole pixels; smaller than the grid if the grid does not fit
     */
    static Dimension2D computeCanvasSize(Dimension2D gridDimension, double highestOutputScale) {
        double textureScale = computeTextureScale(highestOutputScale);
        double width = Math.ceil(gridDimension.getWidth());
        double height = Math.ceil(gridDimension.getHeight());
        double textureWidth = width * textureScale;
        double textureHeight = height * textureScale;
        if ((Math.max(textureWidth, textureHeight) <= MAX_CANVAS_TEXTURE_SIDE)
                && ((textureWidth * textureHeight) <= MAX_CANVAS_TEXTURE_AREA)) {
            return new Dimension2D(width, height);
        }
        return new Dimension2D(
                Math.min(width, Math.floor(MAX_CANVAS_WIDTH / textureScale)),
                Math.min(height, Math.floor(MAX_CANVAS_HEIGHT / textureScale)));
    }

    /**
     * Computes the scroll value that centers a position of the content in the viewport, as far as the content allows.
     *
     * @param center         the position in the content
     * @param viewportLength the width or height of the viewport
     * @param contentLength  the width or height of the content
     * @return the scroll value between {@code 0.0} and {@code 1.0}; {@code 0.0} if the content fits into the viewport
     */
    static double computeCenteredScrollValue(double center, double viewportLength, double contentLength) {
        double maxOffset = contentLength - viewportLength;
        if (maxOffset <= 0.0d) {
            return 0.0d;
        }
        return Math.clamp((center - (viewportLength / 2.0d)) / maxOffset, 0.0d, 1.0d);
    }

    /**
     * Checks whether a range of the content lies completely in the visible part.
     *
     * @param min            the start of the range in the content
     * @param max            the end of the range in the content
     * @param scrollValue    the scroll value between {@code 0.0} and {@code 1.0}
     * @param viewportLength the width or height of the viewport
     * @param contentLength  the width or height of the content
     * @return {@code true} if the whole range is visible
     */
    static boolean isRangeVisible(double min, double max, double scrollValue, double viewportLength,
                                  double contentLength) {
        double offset = scrollValue * Math.max(0.0d, contentLength - viewportLength);
        return (min >= offset) && (max <= (offset + viewportLength));
    }

    private static double computeCellFontSize(CellDimension cellDimension, CellShape cellShape) {
        return Math.round(cellDimension.height() *
                switch (cellShape) {
                    case TRIANGLE -> 0.135d;
                    case SQUARE -> 0.18d;
                    case HEXAGON -> 0.175d;
                });
    }

    private static double computeCellEmojiFontSize(CellDimension cellDimension, CellShape cellShape) {
        return Math.round(cellDimension.height() *
                switch (cellShape) {
                    case TRIANGLE -> 0.6d;
                    case SQUARE -> 0.9d;
                    case HEXAGON -> 0.8d;
                });
    }

    private static double computeHighestOutputScale() {
        return Screen.getScreens().stream()
                .mapToDouble(screen -> Math.max(screen.getOutputScaleX(), screen.getOutputScaleY()))
                .max()
                .orElse(1.0d);
    }

    private static SplitPane createCenterSplitPane(Region simulationRegion, Region observationRegion) {
        SplitPane centerSplitPane = new SplitPane(simulationRegion, observationRegion);
        centerSplitPane.setOrientation(Orientation.HORIZONTAL);
        centerSplitPane.getStyleClass().add(FXStyleClasses.MAIN_SPLITPANE);
        SplitPane.setResizableWithParent(observationRegion, false);

        // A divider position is relative, so the fixed initial width can only be applied once the width is known
        centerSplitPane.widthProperty().addListener(new ChangeListener<>() {
            @Override
            public void changed(ObservableValue<? extends Number> observable, Number oldWidth, Number newWidth) {
                double width = newWidth.doubleValue();
                if (width > INITIAL_OBSERVATION_WIDTH) {
                    centerSplitPane.widthProperty().removeListener(this);
                    double dividerWidth = (centerSplitPane.lookup(".split-pane-divider") instanceof Region divider)
                            ? divider.prefWidth(-1)
                            : 0.0d;
                    // The position refers to the center of the divider
                    centerSplitPane.setDividerPositions(
                            Math.max(0.0d, (width - INITIAL_OBSERVATION_WIDTH - (dividerWidth / 2.0d)) / width));
                }
            }
        });
        return centerSplitPane;
    }

    @Override
    public final Region buildMainRegion() {
        Region cachedMainRegion = mainRegion;
        if (cachedMainRegion != null) {
            return cachedMainRegion;
        }

        Region configRegion = configView.buildConfigRegion();
        Region controlRegion = controlView.buildControlRegion();
        Region observationRegion = observationView.buildObservationRegion();
        Region simulationRegion = createSimulationRegion();

        SplitPane centerSplitPane = createCenterSplitPane(simulationRegion, observationRegion);

        MainRegionPane mainRegionPane = new MainRegionPane(configRegion, centerSplitPane, controlRegion);

        registerViewModelListeners();
        registerNotificationListener();
        registerOverlayPrimaryClickHandler();
        registerCellTooltip();
        controlView.registerExportImageHandler(this::handleExportImage,
                canvasDrawn.and(imageExporter.writingProperty().not()));
        shortcuts.register(mainRegionPane);

        mainRegion = mainRegionPane;
        return mainRegionPane;
    }

    @Override
    public SimulationShutdownHandle shutdownSimulation() {
        shortcuts.unregister();
        cellTooltipSubscription.unsubscribe();
        cellTooltipSubscription = Subscription.EMPTY;
        cellTooltip.hide();
        if (selectedGridCellListener != null) {
            viewModel.selectedGridCellProperty().removeListener(selectedGridCellListener);
            selectedGridCellListener = null;
        }
        if (notificationListener != null) {
            viewModel.notificationTypeProperty().removeListener(notificationListener);
            notificationListener = null;
        }
        observationView.shutdownObservation();
        SimulationShutdownHandle shutdownHandle = viewModel.shutdownSimulation();
        canvasPainters = null;
        markedGridCell = null;
        canvasDrawn.set(false);
        cellFont = null;
        cellEmojiFont = null;
        clearNotification();
        editToolBar.clear();
        return shutdownHandle;
    }

    /**
     * Returns user-action descriptors used to build edit controls above the canvas.
     *
     * <p>Called for each rebuild of the edit toolbar and for each clicked cell. Implementations should pass an existing
     * property as the availability condition of a descriptor instead of creating a binding on each call.
     *
     * @return descriptor list; empty when the simulation has no user-edit actions
     */
    protected List<SimulationUserActionDescriptor<CTX>> createUserActionDescriptors() {
        return List.of();
    }

    /**
     * Creates simulation-specific edit option controls shown in expanded edit mode.
     *
     * <p>The returned node is managed by the common edit-toolbar lifecycle and will be made visible/managed only while
     * edit mode is active. Implementations should keep descriptor metadata and JavaFX node creation separate.
     *
     * @param selectedToolId property of the selected stable tool id used for enablement bindings
     * @return option-panel node, or {@code null} when the simulation has no option controls
     */
    @SuppressWarnings("unused")
    protected @Nullable Node createEditToolBarOptionPanel(ObjectProperty<String> selectedToolId) {
        return null;
    }

    /**
     * Registers a cleanup action invoked when the edit toolbar is rebuilt or the simulation shuts down.
     *
     * @param cleanupAction cleanup action for listeners or bindings owned by simulation-specific option controls
     */
    protected final void registerEditToolBarCleanup(Runnable cleanupAction) {
        editToolBar.registerCleanup(cleanupAction);
    }

    /**
     * Creates the option panel of the edit toolbar, e.g., for {@link #createEditToolBarOptionPanel(ObjectProperty)}.
     *
     * <p>The layout of the panel and of its option boxes comes from the style sheet.
     *
     * @param optionBoxes the option boxes in display order, e.g., created with
     *                    {@link #createChoiceOptionBox(InputChoiceProperty, String, String, String, ObjectProperty)}
     * @return the option panel
     */
    protected final HBox createOptionPanel(Node... optionBoxes) {
        HBox optionPanel = new HBox(optionBoxes);
        optionPanel.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_PANEL_HBOX);
        return optionPanel;
    }

    /**
     * Creates an option box with a labeled combo box for a fixed catalog of choices.
     *
     * <p>The box is enabled only while the tool with the given id is selected.
     *
     * @param choiceProperty the choice property of the edit toolbar ViewModel
     * @param labelKey       the localization key of the label
     * @param tooltipKey     the localization key of the tooltip
     * @param toolId         the id of the tool that uses the choice
     * @param selectedToolId the id of the selected tool
     * @param <T>            the choice type
     * @return the option box
     */
    protected final <T> HBox createChoiceOptionBox(InputChoiceProperty<T> choiceProperty,
                                                   String labelKey,
                                                   String tooltipKey,
                                                   String toolId,
                                                   ObjectProperty<String> selectedToolId) {
        var control = FXComponentFactory.createLabeledChoiceComboBox(
                choiceProperty,
                AppLocalization.getText(labelKey),
                AppLocalization.getText(tooltipKey),
                FXStyleClasses.SIMULATION_EDIT_TOOLBAR_COMBOBOX,
                this::registerEditToolBarCleanup);
        control.label().getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_LABEL);
        return createOptionBox(control.label(), control.controlRegion(), toolId, selectedToolId);
    }

    /**
     * Creates an option box with a labeled combo box for choices that depend on the config.
     *
     * <p>The box is hidden while the choice list is empty and enabled only while the tool with the given id is
     * selected. The combo box and the selection of the choices are kept in sync in both directions.
     *
     * @param choices        the choices of the edit toolbar ViewModel
     * @param textProvider   returns the display text of a choice
     * @param labelKey       the localization key of the label
     * @param tooltipKey     the localization key of the tooltip
     * @param toolId         the id of the tool that uses the choice
     * @param selectedToolId the id of the selected tool
     * @param <T>            the choice type
     * @return the option box
     */
    protected final <T> HBox createConfigDependentChoiceOptionBox(ConfigDependentChoices<T> choices,
                                                                  Function<T, String> textProvider,
                                                                  String labelKey,
                                                                  String tooltipKey,
                                                                  String toolId,
                                                                  ObjectProperty<String> selectedToolId) {
        ComboBox<T> comboBox = new ComboBox<>(choices.availableChoices());
        comboBox.setMaxWidth(Double.MAX_VALUE);
        comboBox.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_COMBOBOX);
        comboBox.setCellFactory(_ -> FXComponentFactory.createTextListCell(textProvider));
        comboBox.setButtonCell(FXComponentFactory.createTextListCell(textProvider));
        T selectedChoice = choices.getSelectedChoice();
        if (selectedChoice != null) {
            comboBox.setValue(selectedChoice);
        }
        registerSelectionListeners(comboBox, choices);

        Label label = FXComponentFactory.createLabeledControl(
                comboBox,
                AppLocalization.getText(labelKey),
                AppLocalization.getText(tooltipKey),
                FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_LABEL).label();

        HBox optionBox = createOptionBox(label, comboBox, toolId, selectedToolId);
        optionBox.visibleProperty().bind(choices.choicesAvailableProperty());
        optionBox.managedProperty().bind(optionBox.visibleProperty());
        registerEditToolBarCleanup(() -> {
            optionBox.visibleProperty().unbind();
            optionBox.managedProperty().unbind();
        });
        return optionBox;
    }

    protected final Canvas overlayCanvas() {
        return overlayCanvas;
    }

    /**
     * Finds the cell at a position on the canvas.
     *
     * @param canvasPoint the position on the canvas, e.g., of the mouse pointer
     * @return the coordinate of the cell, or an empty result outside the grid and while there are no painters
     */
    protected final Optional<GridCoordinate> findGridCoordinate(Point2D canvasPoint) {
        CanvasPainters currentPainters = painters();
        if (currentPainters == null) {
            return Optional.empty();
        }
        FXGridCanvasPainter painter = currentPainters.overlay();
        GridCoordinate coordinate = GridCanvasGeometry.fromCanvasPosition(canvasPoint, painter.cellDimension(),
                painter.gridDimension2D(), painter.gridStructure());
        return (!coordinate.isIllegal() && painter.isInsideGrid(coordinate))
                ? Optional.of(coordinate) : Optional.empty();
    }

    /**
     * Returns the painters of the canvas layers.
     *
     * @return the current painters, or {@code null} before the simulation is initialized in the view and after the
     * shutdown
     */
    protected final @Nullable CanvasPainters painters() {
        return canvasPainters;
    }

    /**
     * Computes brightness variants of the descriptor color for value groups between {@code min} and {@code max}.
     *
     * @param descriptor     descriptor whose color is varied
     * @param min            lower bound of the values (inclusive)
     * @param max            upper bound of the values (inclusive)
     * @param groupCount     number of brightness groups
     * @param maxFactorDelta total brightness change (positive to brighten, negative to darken)
     * @return the color variants by value, or {@code null} if the descriptor has no color
     * @see FXPaintFactory#computeBrightnessVariantsMap(Color, int, int, int, double)
     */
    protected final @Nullable Map<Integer, Color> computeBrightnessVariantsMap(EntityRenderDescriptor descriptor,
                                                                               int min,
                                                                               int max,
                                                                               int groupCount,
                                                                               double maxFactorDelta) {
        if (!(descriptor.color() instanceof Color baseColor)) {
            return null;
        }
        return FXPaintFactory.computeBrightnessVariantsMap(baseColor, min, max, groupCount, maxFactorDelta);
    }

    /**
     * Resolves the cell display mode that keeps the entities visible at the current cell size.
     *
     * <p>{@link CellDisplayMode#EMOJI} falls back to {@link CellDisplayMode#CIRCLE} when {@link #cellEmojiFont} is
     * {@code null}, and {@link CellDisplayMode#SYMBOL} when a cell is too small for a recognizable symbol. The circle
     * modes fall back to the matching shape modes when the inner circle of a cell is too small to be visible. Must be
     * called after the painters are created, e.g., in {@code initializeSimulation(..)}.
     *
     * @param cellDisplayMode the cell display mode of the config
     * @param cellDimension   the dimension of the cells
     * @return the cell display mode to draw with; {@link CellDisplayMode#EMOJI} only if {@link #cellEmojiFont} is set
     */
    protected final CellDisplayMode resolveCellDisplayMode(CellDisplayMode cellDisplayMode,
                                                           CellDimension cellDimension) {
        CellDisplayMode mode = switch (cellDisplayMode) {
            case EMOJI -> (cellEmojiFont == null) ? CellDisplayMode.CIRCLE : cellDisplayMode;
            case SYMBOL -> (cellDimension.innerRadius() < MIN_SYMBOL_INNER_RADIUS)
                    ? CellDisplayMode.CIRCLE : cellDisplayMode;
            case SHAPE, SHAPE_BORDERED, CIRCLE, CIRCLE_BORDERED -> cellDisplayMode;
        };
        if (isInnerCircleVisible(cellDimension)) {
            return mode;
        }
        return switch (mode) {
            case CIRCLE -> CellDisplayMode.SHAPE;
            case CIRCLE_BORDERED -> CellDisplayMode.SHAPE_BORDERED;
            case SHAPE, SHAPE_BORDERED, EMOJI, SYMBOL -> mode;
        };
    }

    /**
     * Formats the text of the tooltip for the cell under the mouse pointer.
     *
     * <p>Called when the pointer reaches another cell while a cell can be selected and the edit mode is inactive. The
     * default implementation uses the text of the observation view; a simulation usually overrides
     * {@link AbstractObservationView#formatCellTooltip(GridCellView)} instead of this method.
     *
     * @param gridCell the cell under the mouse pointer
     * @return the text, or an empty result for no tooltip
     */
    protected Optional<String> formatCellTooltip(GC gridCell) {
        return observationView.formatCellTooltip(gridCell);
    }

    /**
     * Updates the marker of the selected cell on the overlay.
     *
     * <p>Called when the selected cell changes and, while a selected agent is followed, after each draw; then both
     * cells may be equal, although the entity of the cell has changed.
     *
     * @param painter     the painter of the overlay
     * @param oldGridCell the marked cell, whose marker must be cleared, or {@code null} if no cell is marked
     * @param newGridCell the cell to mark, or {@code null} if no cell is selected
     */
    protected abstract void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                          @Nullable GC oldGridCell,
                                                          @Nullable GC newGridCell);

    protected abstract void initializeSimulation(CanvasPainters painters, CON config, CellDimension cellDimension);

    /**
     * Draws the current simulation state.
     *
     * @param painters           the painters of the canvas layers
     * @param currentGridModel   the grid model to draw
     * @param stepCount          the step count of the grid model
     * @param lastDrawnStepCount the step count of the previous draw, {@link Integer#MIN_VALUE} before the first draw,
     *                           or {@code stepCount} when the same step is redrawn after a user action; a gap greater
     *                           than {@code 1} means that intermediate steps were not drawn
     */
    @SuppressWarnings("ParameterHidesMemberVariable")
    protected abstract void drawSimulation(CanvasPainters painters, GM currentGridModel, int stepCount,
                                           int lastDrawnStepCount);

    final boolean hasNotificationListener() {
        return notificationListener != null;
    }

    final CellTooltip cellTooltip() {
        return cellTooltip;
    }

    final void updateCanvasBorder(GridStructure structure) {
        List<String> styleClasses = canvasStackPane.getStyleClass();
        styleClasses.removeAll(List.of(FXStyleClasses.SIMULATION_BLOCKED_X_STACKPANE,
                FXStyleClasses.SIMULATION_BLOCKED_Y_STACKPANE));
        if (structure.edgeBehaviorX() != EdgeBehavior.WRAP) {
            styleClasses.add(FXStyleClasses.SIMULATION_BLOCKED_X_STACKPANE);
        }
        if (structure.edgeBehaviorY() != EdgeBehavior.WRAP) {
            styleClasses.add(FXStyleClasses.SIMULATION_BLOCKED_Y_STACKPANE);
        }
    }

    /**
     * Takes a snapshot of the base and dynamic canvas layers in the logical size of the canvases.
     *
     * <p>The snapshot contains neither the overlay layer (selection and skip notification) nor the grid border.
     *
     * @return the snapshot of the canvas layers
     */
    final WritableImage createCanvasSnapshot() {
        return ImageExport.createSnapshot(canvasLayerGroup);
    }

    /**
     * Returns the step count of the last draw, which the canvas shows.
     *
     * @return the step count of the last draw, {@link Integer#MIN_VALUE} before the first draw
     */
    final int lastDrawnStepCount() {
        return lastDrawnStepCount;
    }

    final void handleSimulationStep(SimulationStepEvent simulationStepEvent) {
        int stepCount = simulationStepEvent.stepCount();
        controlView.setStepCount(stepCount);
        controlView.setStepTimingStatistics(simulationStepEvent.stepTimingStatistics());

        if (simulationStepEvent.batchModeRunning()) {
            if (DEBUG_MODE) {
                AppLogger.infof("%s: Handling simulation step in view for batch mode: event=%s", LOG_COMPONENT,
                        simulationStepEvent);
            }
        } else {
            if (DEBUG_MODE) {
                AppLogger.infof("%s: Handling simulation step in view: event=%s", LOG_COMPONENT, simulationStepEvent);
            }

            observationView.updateObservationLabels();

            CanvasPainters currentPainters = painters();
            if (currentPainters == null) {
                AppLogger.warnf("%s: Skipping step draw: painters are not initialized, event=%s", LOG_COMPONENT,
                        simulationStepEvent);
                return;
            }

            // Never draw the same step twice
            if (lastDrawnStepCount != stepCount) {
                throttleAndDrawSimulationStep(currentPainters, stepCount, simulationStepEvent.finalStep(),
                        viewModel.getThrottleDrawMillis());
            } else if (DEBUG_MODE) {
                AppLogger.infof("%s: Skipping draw because step was already drawn: event=%s", LOG_COMPONENT,
                        simulationStepEvent);
            }
        }
    }

    private void registerViewModelListeners() {
        viewModel.setSimulationInitializedListener(this::handleSimulationInitialized);
        viewModel.setSimulationResetListener(this::handleSimulationReset);
        viewModel.setSimulationStepListener(this::handleSimulationStep);
        selectedGridCellListener = (_, _, _) -> {
            CanvasPainters currentPainters = painters();
            // The marker of a followed agent moves with the next draw, so that it always matches the drawn step
            if ((currentPainters != null) && !viewModel.getSimulationState().isRunning()) {
                updateSelectionMarker(currentPainters.overlay());
            }
        };
        viewModel.selectedGridCellProperty().addListener(selectedGridCellListener);
        observationView.setAgentSelectionHandler(this::handleAgentSelected);
    }

    private HBox createOptionBox(Label label, Region control, String toolId, ObjectProperty<String> selectedToolId) {
        HBox optionBox = new HBox(label, control);
        optionBox.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_HBOX);
        optionBox.disableProperty().bind(selectedToolId.isNotEqualTo(toolId));
        registerEditToolBarCleanup(() -> optionBox.disableProperty().unbind());
        return optionBox;
    }

    @SuppressWarnings("DataFlowIssue")
    private <T> void registerSelectionListeners(ComboBox<T> comboBox, ConfigDependentChoices<T> choices) {
        ChangeListener<@Nullable T> comboBoxSelectionListener =
                (_, _, newValue) -> choices.setSelectedChoice(newValue);
        ChangeListener<@Nullable T> choicesSelectionListener = (_, _, newValue) -> {
            if (!Objects.equals(comboBox.getValue(), newValue)) {
                comboBox.setValue(newValue);
            }
        };
        comboBox.valueProperty().addListener(comboBoxSelectionListener);
        choices.selectedChoiceProperty().addListener(choicesSelectionListener);
        registerEditToolBarCleanup(() -> {
            comboBox.valueProperty().removeListener(comboBoxSelectionListener);
            choices.selectedChoiceProperty().removeListener(choicesSelectionListener);
        });
    }

    private void handleMouseClickedCoordinate(GridCoordinate mouseCoordinate) {
        viewModel.updateClickedCoordinate(mouseCoordinate);
        applySelectedCellUserActionAndRedraw();
    }

    /**
     * Selects the cell of an agent without applying the active edit tool and brings it into view.
     *
     * @param coordinate the coordinate of the agent
     */
    private void handleAgentSelected(GridCoordinate coordinate) {
        viewModel.updateClickedCoordinate(coordinate);
        scrollToCell(coordinate);
    }

    private void rebuildEditToolBar() {
        editToolBar.rebuild(
                createUserActionDescriptors(),
                viewModel.editModeActiveProperty(),
                viewModel.selectedUserActionToolIdProperty(),
                viewModel.simulationStateProperty(),
                this::createEditToolBarOptionPanel,
                this::applyGlobalUserActionAndRedraw);
    }

    private void applyGlobalUserActionAndRedraw(SimulationUserActionDescriptor<CTX> descriptor) {
        boolean changed = viewModel.applyUserAction(descriptor);
        if (changed) {
            redrawAfterUserAction();
        }
    }

    private void applySelectedCellUserActionAndRedraw() {
        boolean changed = viewModel.applySelectedCellUserAction(createUserActionDescriptors());
        if (changed) {
            redrawAfterUserAction();
        }
    }

    private void redrawAfterUserAction() {
        cellTooltip.hide();
        observationView.updateObservationLabels();
        CanvasPainters currentPainters = painters();
        if (currentPainters == null) {
            AppLogger.warnf("%s: Skipping canvas redraw: painters are not initialized", LOG_COMPONENT);
            return;
        }
        drawSimulation(currentPainters, viewModel.getCurrentGridModel(), viewModel.getStepCount(),
                viewModel.getStepCount());
    }

    private void handleSimulationInitialized() {
        int stepCount = viewModel.getStepCount();

        AppLogger.infof("%s: Starting simulation view initialization: step=%d", LOG_COMPONENT, stepCount);

        CanvasPainters newPainters = recreatePaintersAndResizeCanvases(viewModel.getStructure(),
                viewModel.getCellEdgeLength());

        updateCanvasBorder(viewModel.getStructure());

        rebuildEditToolBar();

        controlView.setStepCount(stepCount);
        observationView.initializeObservationLabels();

        initializeSimulation(newPainters, viewModel.getCurrentConfig(), newPainters.base().cellDimension());

        AppLogger.infof("%s: Simulation initialized in the view: step=%d", LOG_COMPONENT, stepCount);

        drawAndMeasureSimulationStep(newPainters, stepCount);
        canvasDrawn.set(true);

        AppLogger.infof("%s: Initial simulation view draw completed: step=%d", LOG_COMPONENT, stepCount);
    }

    private void handleSimulationReset() {
        AppLogger.infof("%s: Resetting simulation view", LOG_COMPONENT);
        cellTooltip.hide();
        clearCanvasLayers();
        controlView.setStepCount(0);
        controlView.setStepTimingStatistics(StepTimingStatistics.empty());
        observationView.initializeObservationLabels();
    }

    private void clearCanvasLayers() {
        CanvasPainters currentPainters = painters();
        if (currentPainters != null) {
            currentPainters.clearCanvasBackgrounds();
        }
        markedGridCell = null;
        skipOverlayActive = false;
        canvasDrawn.set(false);
    }

    private void updateSelectionMarker(FXGridCanvasPainter overlayPainter) {
        GC selectedGridCell = viewModel.selectedGridCellProperty().get();
        handleSelectedGridCellChanged(overlayPainter, markedGridCell, selectedGridCell);
        markedGridCell = selectedGridCell;
    }

    private void drawAndMeasureSimulationStep(CanvasPainters currentPainters, int stepCount) {
        long startNanos = System.nanoTime();
        drawSimulation(currentPainters, viewModel.getCurrentGridModel(), stepCount, lastDrawnStepCount);
        long durationMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
        drawThrottler.recordDurationMillis(durationMillis);

        lastDrawnStepCount = stepCount;

        if (DEBUG_MODE) {
            AppLogger.infof("%s: Drawn step %d in %dms: averageDrawMillis=%d",
                    LOG_COMPONENT,
                    stepCount,
                    durationMillis,
                    drawThrottler.getAverageDurationMillis());
        }
    }

    private void throttleAndDrawSimulationStep(CanvasPainters currentPainters,
                                               int stepCount,
                                               boolean finalStep,
                                               long throttleDrawMillis) {
        if (finalStep || !drawThrottler.shouldSkip(throttleDrawMillis)) {
            clearSkipOverlay(currentPainters.overlay());
            drawAndMeasureSimulationStep(currentPainters, stepCount);
            if ((markedGridCell != null) || (viewModel.selectedGridCellProperty().get() != null)) {
                updateSelectionMarker(currentPainters.overlay());
            }
        } else {
            showSkipOverlay(currentPainters.overlay());
            if (DEBUG_MODE) {
                AppLogger
                        .infof("%s: Skipping draw for step %d due to high average draw time: averageMillis=%d, "
                                        + "thresholdMillis=%d",
                                LOG_COMPONENT,
                                stepCount,
                                drawThrottler.getAverageDurationMillis(),
                                throttleDrawMillis);
            }
        }
    }

    private void showSkipOverlay(FXGridCanvasPainter overlayPainter) {
        if (!skipOverlayActive) {
            Point2D center = computeVisibleCanvasCenter();

            overlayPainter.drawCenteredTextWithBackgroundAt(
                    center,
                    SKIP_OVERLAY_SYMBOL,
                    SKIP_OVERLAY_TEXT_COLOR,
                    resolvePreferredFont(SKIP_FONT_SIZE),
                    SKIP_OVERLAY_BACKGROUND_COLOR,
                    SKIP_PADDING
            );
            skipOverlayActive = true;
        }
    }

    private void clearSkipOverlay(FXGridCanvasPainter overlayPainter) {
        if (skipOverlayActive) {
            overlayPainter.clearCanvasBackground();
        }
        skipOverlayActive = false;
    }

    /**
     * Clears the canvases of the current painters and removes the painters; {@link #painters()} returns
     * {@code null} afterwards.
     */
    private void clearPainters() {
        CanvasPainters oldPainters = canvasPainters;
        if (oldPainters != null) {
            oldPainters.clearCanvasBackgrounds();
            canvasPainters = null;
        }
    }

    /**
     * Replaces the base, dynamic, and overlay painters for the given structure and resizes their canvases.
     *
     * <p>The base and dynamic painters repeat the cells at wrapping edges; the overlay painter does not, so that a
     * marker appears only on the original cell.
     *
     * <p>The canvas size is limited depending on the display scaling; if the grid does not fit, the
     * {@link SimulationNotificationType#CANVAS_SIZE_LIMIT} notification is set. Also recreates {@link #cellFont} and
     * {@link #cellEmojiFont}, which are {@code null} when the cells are too small for readable text.
     *
     * @param structure      grid structure to paint
     * @param cellEdgeLength edge length of one cell in pixels
     * @return the new painters
     */
    private CanvasPainters recreatePaintersAndResizeCanvases(GridStructure structure, double cellEdgeLength) {
        clearPainters();

        double textureScale = computeTextureScale(highestOutputScale);
        FXGridCanvasPainter basePainter = new FXGridCanvasPainter(baseCanvas, structure, cellEdgeLength,
                textureScale, true);
        Dimension2D canvasSize = computeCanvasSize(basePainter.gridDimension2D(), highestOutputScale);
        baseCanvas.setWidth(canvasSize.getWidth());
        baseCanvas.setHeight(canvasSize.getHeight());

        FXGridCanvasPainter dynamicPainter = new FXGridCanvasPainter(dynamicCanvas, structure, cellEdgeLength,
                textureScale, true);
        dynamicCanvas.setWidth(baseCanvas.getWidth());
        dynamicCanvas.setHeight(baseCanvas.getHeight());

        FXGridCanvasPainter overlayPainter = new FXGridCanvasPainter(overlayCanvas, structure, cellEdgeLength,
                textureScale);
        overlayCanvas.setWidth(baseCanvas.getWidth());
        overlayCanvas.setHeight(baseCanvas.getHeight());

        CanvasPainters newPainters = new CanvasPainters(basePainter, dynamicPainter, overlayPainter);
        canvasPainters = newPainters;
        CellDimension cellDimension = basePainter.cellDimension();

        AppLogger.infof("%s: Canvas painter created: painter=%s", LOG_COMPONENT, basePainter);
        if ((baseCanvas.getWidth() < basePainter.gridDimension2D().getWidth()) ||
                (baseCanvas.getHeight() < basePainter.gridDimension2D().getHeight())) {
            AppLogger.warnf("%s: Canvas size is smaller than the grid dimension", LOG_COMPONENT);
            viewModel.setNotificationType(SimulationNotificationType.CANVAS_SIZE_LIMIT);
        }

        double fontSize = computeCellFontSize(cellDimension, structure.cellShape());
        if (fontSize >= MIN_CELL_FONT_SIZE) {
            cellFont = resolvePreferredFont(fontSize);
            AppLogger.infof("%s: Cell font created: font=%s", LOG_COMPONENT, cellFont);
        } else {
            cellFont = null;
            AppLogger.infof("%s: Cell font not created because font size is too small: fontSize=%.1f", LOG_COMPONENT,
                    fontSize);
        }
        double fontSizeEmoji = computeCellEmojiFontSize(cellDimension, structure.cellShape());
        if (fontSizeEmoji >= MIN_EMOJI_FONT_SIZE) {
            cellEmojiFont = resolvePreferredFont(fontSizeEmoji);
            AppLogger.infof("%s: Cell emoji font created: font=%s", LOG_COMPONENT, cellEmojiFont);
        } else {
            cellEmojiFont = null;
            AppLogger.infof("%s: Cell emoji font not created because font size is too small: fontSize=%.1f",
                    LOG_COMPONENT, fontSizeEmoji);
        }

        return newPainters;
    }

    private Point2D computeVisibleCanvasCenter() {
        double viewportWidth = canvasScrollPane.getViewportBounds().getWidth();
        double viewportHeight = canvasScrollPane.getViewportBounds().getHeight();

        double hValue = canvasScrollPane.getHvalue();
        double vValue = canvasScrollPane.getVvalue();

        double maxX = overlayCanvas.getWidth() - viewportWidth;
        double maxY = overlayCanvas.getHeight() - viewportHeight;
        double x0 = (maxX > 0) ? (hValue * maxX) : 0;
        double y0 = (maxY > 0) ? (vValue * maxY) : 0;

        double x = x0 + (viewportWidth / 2.0d);
        double y = y0 + (viewportHeight / 2.0d);

        return new Point2D(x, y);
    }

    private void scrollToCell(GridCoordinate coordinate) {
        CanvasPainters currentPainters = painters();
        if (currentPainters == null) {
            return;
        }
        FXGridCanvasPainter painter = currentPainters.overlay();
        Rectangle2D cellBounds = GridCanvasGeometry.computeCellBounds(coordinate, painter.cellDimension(),
                painter.gridStructure().cellShape());
        // The border around the canvas belongs to the scrolled content
        double minX = overlayCanvas.getLayoutX() + cellBounds.getMinX();
        double minY = overlayCanvas.getLayoutY() + cellBounds.getMinY();
        double viewportWidth = canvasScrollPane.getViewportBounds().getWidth();
        double viewportHeight = canvasScrollPane.getViewportBounds().getHeight();
        double contentWidth = canvasStackPane.getWidth();
        double contentHeight = canvasStackPane.getHeight();

        if (!isRangeVisible(minX, minX + cellBounds.getWidth(), canvasScrollPane.getHvalue(), viewportWidth,
                contentWidth)
                || !isRangeVisible(minY, minY + cellBounds.getHeight(), canvasScrollPane.getVvalue(), viewportHeight,
                contentHeight)) {
            canvasScrollPane.setHvalue(computeCenteredScrollValue(minX + (cellBounds.getWidth() / 2.0d),
                    viewportWidth, contentWidth));
            canvasScrollPane.setVvalue(computeCenteredScrollValue(minY + (cellBounds.getHeight() / 2.0d),
                    viewportHeight, contentHeight));
        }
    }

    private Font resolvePreferredFont(double size) {
        return fontCache.computeIfAbsent(size, s -> {
            if (Font.getFamilies().contains(MAIN_FONT_FAMILY)) {
                return Font.font(MAIN_FONT_FAMILY, s);
            } else {
                return Font.font(FALLBACK_FONT_FAMILY, s);
            }
        });
    }

    private Region createSimulationRegion() {
        StackPane.setAlignment(canvasLayerGroup, Pos.TOP_LEFT);
        StackPane.setAlignment(overlayCanvas, Pos.TOP_LEFT);

        canvasScrollPane.setContent(canvasStackPane);
        canvasScrollPane.setFitToHeight(false);
        canvasScrollPane.setFitToWidth(false);
        canvasScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        canvasScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        canvasScrollPane.setPannable(true);
        // Unlike other controls, a scroll pane is not reachable with Tab by default; the arrow keys scroll it
        canvasScrollPane.setFocusTraversable(true);
        canvasScrollPane.setAccessibleText(AppLocalization.getText(SimulationLocalizationKeys.SIMULATION_GRID_NAME));

        VBox vBox = new VBox();
        vBox.getChildren().add(notificationLabel);
        vBox.getChildren().add(editToolBar.getNode());
        vBox.getChildren().add(canvasScrollPane);
        VBox.setVgrow(canvasScrollPane, Priority.ALWAYS);

        return vBox;
    }

    private void registerOverlayPrimaryClickHandler() {
        overlayCanvas.setOnMouseReleased(event -> {
            if ((event.getButton() == MouseButton.PRIMARY)
                    && event.isStillSincePress()
                    && (event.getClickCount() == 1)) {
                findGridCoordinate(new Point2D(event.getX(), event.getY()))
                        .ifPresent(this::handleMouseClickedCoordinate);
            }
        });
    }

    /**
     * Connects the cell tooltip to the mouse and to all changes that hide it.
     */
    private void registerCellTooltip() {
        ObservableValue<Boolean> windowFocused = overlayCanvas.sceneProperty()
                .flatMap(Scene::windowProperty)
                .flatMap(Window::focusedProperty)
                .orElse(false);
        // Handlers added in addition to the setOnMouse... handlers of a simulation
        EventHandler<MouseEvent> movedHandler = event -> handleMouseMoved(event, windowFocused.getValue());
        EventHandler<MouseEvent> hideHandler = _ -> cellTooltip.hide();
        overlayCanvas.addEventHandler(MouseEvent.MOUSE_MOVED, movedHandler);
        overlayCanvas.addEventHandler(MouseEvent.MOUSE_EXITED, hideHandler);
        overlayCanvas.addEventHandler(MouseEvent.MOUSE_PRESSED, hideHandler);

        cellTooltipSubscription = Subscription.combine(
                canvasScrollPane.hvalueProperty().subscribe((_, _) -> cellTooltip.hide()),
                canvasScrollPane.vvalueProperty().subscribe((_, _) -> cellTooltip.hide()),
                // Moves without scrolling, e.g., when the config panes are toggled, cause no mouse event
                overlayCanvas.localToSceneTransformProperty().subscribe((_, _) -> cellTooltip.hide()),
                viewModel.simulationStateProperty().subscribe((_, _) -> cellTooltip.hide()),
                viewModel.editModeActiveProperty().subscribe((_, _) -> cellTooltip.hide()),
                // Hiding removes the focus listener of the popup, which JavaFX would still call with null in the
                // current notification
                windowFocused.subscribe((_, _) -> Platform.runLater(cellTooltip::hide)),
                () -> overlayCanvas.removeEventHandler(MouseEvent.MOUSE_MOVED, movedHandler),
                () -> overlayCanvas.removeEventHandler(MouseEvent.MOUSE_EXITED, hideHandler),
                () -> overlayCanvas.removeEventHandler(MouseEvent.MOUSE_PRESSED, hideHandler));
    }

    private void handleMouseMoved(MouseEvent event, boolean windowFocused) {
        if (!windowFocused || viewModel.editModeActiveProperty().get()) {
            return;
        }
        findGridCoordinate(new Point2D(event.getX(), event.getY())).ifPresentOrElse(
                coordinate -> cellTooltip.handlePointerMoved(coordinate,
                        new Point2D(event.getScreenX(), event.getScreenY())),
                cellTooltip::hide);
    }

    private void registerNotificationListener() {
        notificationListener = (_, _, newVal) -> {
            if (newVal == SimulationNotificationType.NONE) {
                clearNotification();
            } else {
                updateNotification(AppLocalization.getText(newVal.resourceKey()));
            }
        };
        viewModel.notificationTypeProperty().addListener(notificationListener);
    }

    private void updateNotification(String notification) {
        notificationLabel.setText(notification);
        notificationLabel.setVisible(true);
        notificationLabel.setManaged(true);
    }

    private void clearNotification() {
        notificationLabel.setText(null);
        notificationLabel.setVisible(false);
        notificationLabel.setManaged(false);
    }

    /**
     * Exports the step visible on the click as a PNG image.
     *
     * <p>The proposed file name uses the last drawn step, because the canvas lags behind the model during a running
     * batch and while draws are throttled.
     */
    private void handleExportImage() {
        if (!canvasDrawn.get()) {
            AppLogger.warnf("%s: Ignoring image export request: no simulation is drawn", LOG_COMPONENT);
            return;
        }
        Scene scene = canvasStackPane.getScene();
        imageExporter.exportImage(this::createCanvasSnapshot, getClass().getPackageName(), lastDrawnStepCount,
                (scene == null) ? null : scene.getWindow());
    }

}
