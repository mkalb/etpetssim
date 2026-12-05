package de.mkalb.etpetssim.simulations.sugar.view;

import de.mkalb.etpetssim.core.AppLocalization;
import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.CellDrawer;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.sugar.model.SugarCell;
import de.mkalb.etpetssim.simulations.sugar.model.SugarConfig;
import de.mkalb.etpetssim.simulations.sugar.model.SugarGridModel;
import de.mkalb.etpetssim.simulations.sugar.model.SugarSimulationManager;
import de.mkalb.etpetssim.simulations.sugar.model.SugarStatistics;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Agent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.sugar.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.sugar.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import de.mkalb.etpetssim.simulations.sugar.model.entity.SugarEntity;
import de.mkalb.etpetssim.simulations.sugar.shared.SugarUserActionContext;
import de.mkalb.etpetssim.simulations.sugar.viewmodel.SugarEditToolBarViewModel;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXComponentFactory;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.FXStyleClasses;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Main view of Sugarscape.
 */
public final class SugarMainView
        extends AbstractMainView<
        SugarEntity,
        SugarCell,
        SugarGridModel,
        SugarConfig,
        SugarStatistics,
        SugarSimulationManager,
        SugarUserActionContext,
        SugarObservationView> {

    private static final double SUGAR_MAX_FACTOR_DELTA = 0.3d;
    private static final double AGENT_MAX_FACTOR_DELTA = 0.6d;
    private static final int AGENT_GROUP_COUNT = 7;
    private static final int MAX_COLOR_AGENT_ENERGY_FACTOR = 2;
    private static final Color SELECTED_STROKE_COLOR = Color.rgb(255, 120, 120);
    private static final double SELECTED_STROKE_LINE_WIDTH = 1.5d;
    private static final double EDIT_OPTION_BOX_SPACING = 6.0d;
    private static final String SUGAR_TOOLBAR_ADD_SUGAR = "sugar.toolbar.addsugar";
    private static final String SUGAR_TOOLBAR_ADD_SUGAR_LEVEL = "sugar.toolbar.addsugar.level";
    private static final String SUGAR_TOOLBAR_ADD_SUGAR_LEVEL_TOOLTIP = "sugar.toolbar.addsugar.level.tooltip";
    private static final String SUGAR_TOOLBAR_ADD_SUGAR_TOOLTIP = "sugar.toolbar.addsugar.tooltip";
    private static final String SUGAR_TOOLBAR_REMOVE_SUGAR = "sugar.toolbar.removesugar";
    private static final String SUGAR_TOOLBAR_REMOVE_SUGAR_TOOLTIP = "sugar.toolbar.removesugar.tooltip";
    private static final String SUGAR_TOOL_ID_ADD_SUGAR = "sugar.addSugar";
    private static final String SUGAR_TOOL_ID_REMOVE_SUGAR = "sugar.removeSugar";

    private final SugarEditToolBarViewModel editToolBarViewModel;
    private @Nullable Map<Integer, Color> sugarColors;
    private @Nullable Map<Integer, Color> agentColors;
    private @Nullable CellDrawer<ResourceEntity> cellResourceDrawer;
    private @Nullable CellDrawer<AgentEntity> cellAgentDrawer;
    private int maxColorAgentEnergy = 1;

    public SugarMainView(MainViewModel<SugarEntity, SugarCell, SugarGridModel, SugarConfig, SugarStatistics,
                                 SugarSimulationManager, SugarUserActionContext> viewModel,
                         SugarEditToolBarViewModel editToolBarViewModel,
                         GridEntityDescriptorRegistry entityDescriptorRegistry,
                         SugarConfigView configView,
                         ControlView controlView,
                         SugarObservationView observationView) {
        super(viewModel,
                configView,
                controlView,
                observationView,
                entityDescriptorRegistry);
        this.editToolBarViewModel = editToolBarViewModel;
    }

    private static Color resolveVariantColor(@Nullable Map<Integer, Color> variantColors,
                                             int value,
                                             Color baseColor) {
        return (variantColors == null) ? baseColor : variantColors.getOrDefault(value, baseColor);
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, SugarConfig config, CellDimension cellDimension) {
        Color backgroundColor = entityDescriptorRegistry
                .requireByDescriptorId(SugarEntity.DESCRIPTOR_ID_TERRAIN)
                .colorOrFallback();
        painters.base().fillCanvasBackground(backgroundColor);

        maxColorAgentEnergy = computeMaxColorAgentEnergy(config);
        sugarColors = computeBrightnessVariantsMap(
                entityDescriptorRegistry.requireByDescriptorId(SugarEntity.DESCRIPTOR_ID_SUGAR),
                1, config.maxSugarAmount(), config.maxSugarAmount(), SUGAR_MAX_FACTOR_DELTA);
        agentColors = computeBrightnessVariantsMap(
                entityDescriptorRegistry.requireByDescriptorId(SugarEntity.DESCRIPTOR_ID_AGENT),
                1, maxColorAgentEnergy, AGENT_GROUP_COUNT, AGENT_MAX_FACTOR_DELTA);

        double strokeLineWidth = computeStrokeLineWidth(cellDimension);

        cellResourceDrawer = (descriptor, painter, cell, _) ->
                painter.drawCell(
                        cell.coordinate(),
                        resolveResourceFillColor(descriptor, cell.entity()),
                        null,
                        NO_STROKE_LINE_WIDTH);

        if (isInnerCircleVisible(cellDimension)) {
            cellAgentDrawer = (descriptor, painter, cell, stepCount) -> {
                if ((stepCount > 0)
                        && (cell.entity() instanceof Agent agent)
                        && (agent.stepIndexOfSpawn() == (stepCount - 1))) {
                    // draw newly spawned agents with a white border
                    // (not for stepCount == 0, as all agents are new then)
                    painter.drawCellInnerCircle(
                            cell.coordinate(),
                            resolveAgentFillColor(descriptor, cell.entity()),
                            Color.WHITE,
                            strokeLineWidth,
                            StrokeType.CENTERED);
                } else {
                    painter.drawCellInnerCircle(
                            cell.coordinate(),
                            resolveAgentFillColor(descriptor, cell.entity()),
                            null,
                            NO_STROKE_LINE_WIDTH,
                            StrokeType.CENTERED);
                }
            };
        } else {
            cellAgentDrawer = (descriptor, painter, cell, _) ->
                    painter.drawCell(
                            cell.coordinate(),
                            resolveAgentFillColor(descriptor, cell.entity()),
                            null,
                            NO_STROKE_LINE_WIDTH);
        }
    }

    @Override
    protected void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                 @Nullable SugarCell oldGridCell,
                                                 @Nullable SugarCell newGridCell) {
        if (oldGridCell != null) {
            painter.clearCanvasBackground();
        }
        if (newGridCell != null) {
            painter.drawCellOuterCircle(newGridCell.coordinate(), null,
                    SELECTED_STROKE_COLOR, SELECTED_STROKE_LINE_WIDTH,
                    StrokeType.OUTSIDE);
        }
    }

    @Override
    protected void drawSimulation(CanvasPainters painters,
                                  SugarGridModel currentGridModel,
                                  int stepCount,
                                  int lastDrawnStepCount) {
        if ((cellResourceDrawer == null) || (cellAgentDrawer == null)) {
            AppLogger.warn("SugarMainView: Skipping canvas draw: cell drawers are not initialized");
            return;
        }

        painters.dynamic().clearCanvasBackground();

        var resourceModel = currentGridModel.resourceModel();
        var agentModel = currentGridModel.agentModel();

        resourceModel.nonDefaultCells()
                .forEach(resourceCell -> cellResourceDrawer.draw(
                        entityDescriptorRegistry.requireByDescriptorId(resourceCell.descriptorId()),
                        painters.dynamic(), resourceCell, stepCount));

        agentModel.nonDefaultCells()
                .forEach(agentCell -> cellAgentDrawer.draw(
                        entityDescriptorRegistry.requireByDescriptorId(agentCell.descriptorId()),
                        painters.dynamic(), agentCell, stepCount));
    }

    @Override
    protected List<SimulationUserActionDescriptor<SugarUserActionContext>> createUserActionDescriptors() {
        return List.of(
                new SimulationUserActionDescriptor<>(
                        SUGAR_TOOL_ID_REMOVE_SUGAR,
                        SugarUserActionContext.FixedAction.REMOVE_SUGAR,
                        SimulationUserActionScope.SELECTED_CELL,
                        SUGAR_TOOLBAR_REMOVE_SUGAR,
                        SUGAR_TOOLBAR_REMOVE_SUGAR_TOOLTIP),
                new SimulationUserActionDescriptor<>(
                        SUGAR_TOOL_ID_ADD_SUGAR,
                        SimulationUserActionScope.SELECTED_CELL,
                        SUGAR_TOOLBAR_ADD_SUGAR,
                        SUGAR_TOOLBAR_ADD_SUGAR_TOOLTIP,
                        () -> Optional.of(editToolBarViewModel.getSelectedAddSugarLevel())
                                .map(SugarUserActionContext.AddSugar::new)
                                .map(Function.identity()))
        );
    }

    @Override
    protected Node createEditToolBarOptionPanel(ObjectProperty<String> selectedToolId) {
        var levelControl = FXComponentFactory.createLabeledChoiceComboBox(
                editToolBarViewModel.selectedAddSugarLevelProperty(),
                AppLocalization.getText(SUGAR_TOOLBAR_ADD_SUGAR_LEVEL),
                AppLocalization.getText(SUGAR_TOOLBAR_ADD_SUGAR_LEVEL_TOOLTIP),
                FXStyleClasses.SIMULATION_EDIT_TOOLBAR_COMBOBOX,
                this::registerEditToolBarCleanup);
        Label levelLabel = levelControl.label();
        levelLabel.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_LABEL);
        var levelComboBox = levelControl.controlRegion();

        var disableWhenNoAddSugarToolSelected = Bindings.not(selectedToolId.isEqualTo(SUGAR_TOOL_ID_ADD_SUGAR));
        levelLabel.disableProperty().bind(disableWhenNoAddSugarToolSelected);
        levelComboBox.disableProperty().bind(disableWhenNoAddSugarToolSelected);
        registerEditToolBarCleanup(() -> {
            levelLabel.disableProperty().unbind();
            levelComboBox.disableProperty().unbind();
        });

        HBox optionPanel = new HBox(levelLabel, levelComboBox);
        optionPanel.getStyleClass().add(FXStyleClasses.SIMULATION_EDIT_TOOLBAR_OPTION_PANEL);
        optionPanel.setSpacing(EDIT_OPTION_BOX_SPACING);
        return optionPanel;
    }

    private int computeMaxColorAgentEnergy(SugarConfig config) {
        return config.agentInitialEnergyUpper() * MAX_COLOR_AGENT_ENERGY_FACTOR;
    }

    private Color resolveResourceFillColor(GridEntityDescriptor entityDescriptor,
                                           ResourceEntity entity) {
        Color baseColor = entityDescriptor.colorOrFallback();
        return switch (entity) {
            case Sugar sugar -> resolveVariantColor(sugarColors, sugar.currentAmount(), baseColor);
            case NoResource _ -> baseColor;
        };
    }

    private Color resolveAgentFillColor(GridEntityDescriptor entityDescriptor,
                                        AgentEntity entity) {
        Color baseColor = entityDescriptor.colorOrFallback();
        return switch (entity) {
            case Agent agent -> resolveVariantColor(agentColors,
                    Math.min(maxColorAgentEnergy, agent.currentEnergy()), baseColor);
            case NoAgent _ -> baseColor;
        };
    }

}
