package de.mkalb.etpetssim.simulations.etpets.view;

import de.mkalb.etpetssim.core.AppLogger;
import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.simulations.core.view.AbstractMainView;
import de.mkalb.etpetssim.simulations.core.view.CanvasPainters;
import de.mkalb.etpetssim.simulations.core.view.CellDrawer;
import de.mkalb.etpetssim.simulations.core.view.ControlView;
import de.mkalb.etpetssim.simulations.core.view.EntityRenderDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.MainViewModel;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionDescriptor;
import de.mkalb.etpetssim.simulations.core.viewmodel.SimulationUserActionScope;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsBalance;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsCell;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsConfig;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsGridModel;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsSimulationManager;
import de.mkalb.etpetssim.simulations.etpets.model.EtpetsStatistics;
import de.mkalb.etpetssim.simulations.etpets.model.entity.AgentEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.EtpetsEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Insect;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoAgent;
import de.mkalb.etpetssim.simulations.etpets.model.entity.NoResource;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Pet;
import de.mkalb.etpetssim.simulations.etpets.model.entity.PetEgg;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Plant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.ResourceEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainConstant;
import de.mkalb.etpetssim.simulations.etpets.model.entity.TerrainEntity;
import de.mkalb.etpetssim.simulations.etpets.model.entity.Trail;
import de.mkalb.etpetssim.simulations.etpets.shared.EtpetsUserActionContext;
import de.mkalb.etpetssim.simulations.etpets.viewmodel.EtpetsEditToolBarViewModel;
import de.mkalb.etpetssim.ui.CellDimension;
import de.mkalb.etpetssim.ui.FXGridCanvasPainter;
import de.mkalb.etpetssim.ui.FXPaintFactory;
import de.mkalb.etpetssim.ui.PolygonShape;
import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Main view of Extraterrestrial pets.
 */
public final class EtpetsMainView extends AbstractMainView<
        EtpetsEntity,
        EtpetsCell,
        EtpetsGridModel,
        EtpetsConfig,
        EtpetsStatistics,
        EtpetsSimulationManager,
        EtpetsUserActionContext,
        EtpetsObservationView> {

    private static final int TRAIL_GROUP_COUNT = 5;
    private static final double TRAIL_MAX_FACTOR_DELTA = 0.20d;
    private static final int PLANT_GROUP_COUNT = 6;
    private static final double PLANT_MAX_FACTOR_DELTA = 0.55d;
    private static final int INSECT_GROUP_COUNT = 7;
    private static final double INSECT_MAX_FACTOR_DELTA = 0.40d;
    private static final int PET_HUE_GROUP_COUNT = 9;
    private static final double PET_MAX_HUE_SHIFT_DEGREES = 50.0d;
    private static final int PET_EGG_GROUP_COUNT = 5;
    private static final double PET_EGG_MAX_FACTOR_DELTA = 0.30d;

    private static final double DEAD_PET_BRIGHTNESS_FACTOR = 0.20d;
    private static final double INSECT_BODY_BRIGHTNESS_FACTOR = 0.35d;
    private static final double ROCK_UPPER_EDGE_BRIGHTNESS_FACTOR = 1.10d;
    private static final double ROCK_LOWER_EDGE_BRIGHTNESS_FACTOR = 0.90d;
    private static final double WATER_WAVE_BRIGHTNESS_FACTOR = 1.20d;
    private static final String ETPETS_TOOL_ID_REMOVE_AGENT = "etpets.removeAgent";
    private static final String ETPETS_TOOL_ID_SET_RESOURCE = "etpets.setResource";
    private static final String ETPETS_TOOL_ID_SET_TERRAIN = "etpets.setTerrain";
    private static final String ETPETS_TOOLBAR_REMOVE_AGENT = "etpets.toolbar.removeagent";
    private static final String ETPETS_TOOLBAR_REMOVE_AGENT_TOOLTIP = "etpets.toolbar.removeagent.tooltip";
    private static final String ETPETS_TOOLBAR_SET_RESOURCE = "etpets.toolbar.setresource";
    private static final String ETPETS_TOOLBAR_SET_RESOURCE_OPTION = "etpets.toolbar.setresource.option";
    private static final String ETPETS_TOOLBAR_SET_RESOURCE_OPTION_TOOLTIP =
            "etpets.toolbar.setresource.option.tooltip";
    private static final String ETPETS_TOOLBAR_SET_RESOURCE_TOOLTIP = "etpets.toolbar.setresource.tooltip";
    private static final String ETPETS_TOOLBAR_SET_TERRAIN = "etpets.toolbar.setterrain";
    private static final String ETPETS_TOOLBAR_SET_TERRAIN_OPTION = "etpets.toolbar.setterrain.option";
    private static final String ETPETS_TOOLBAR_SET_TERRAIN_OPTION_TOOLTIP = "etpets.toolbar.setterrain.option.tooltip";
    private static final String ETPETS_TOOLBAR_SET_TERRAIN_TOOLTIP = "etpets.toolbar.setterrain.tooltip";

    private static final Color SELECTED_STROKE_COLOR = Color.WHITE;
    private static final Color FOOD_BACKGROUND_COLOR = Color.web("#1b3a38");
    private static final Color PET_EYE_COLOR = Color.WHITE;
    private static final Color PET_PUPIL_COLOR = Color.web("#1a2233");

    private final EtpetsEditToolBarViewModel editToolBarViewModel;
    private @Nullable PolygonShape rockShape;
    private @Nullable PolygonShape waterShape;
    private @Nullable CellDrawer<TerrainEntity> cellTerrainDrawer;
    private @Nullable CellDrawer<ResourceEntity> cellResourceDrawer;
    private @Nullable CellDrawer<AgentEntity> cellAgentDrawer;

    public EtpetsMainView(MainViewModel<EtpetsEntity, EtpetsCell, EtpetsGridModel, EtpetsConfig,
                                  EtpetsStatistics, EtpetsSimulationManager, EtpetsUserActionContext> viewModel,
                          EtpetsEditToolBarViewModel editToolBarViewModel,
                          GridEntityDescriptorRegistry entityDescriptorRegistry,
                          EtpetsConfigView configView,
                          ControlView controlView,
                          EtpetsObservationView observationView) {
        super(viewModel,
                configView,
                controlView,
                observationView,
                entityDescriptorRegistry);
        this.editToolBarViewModel = editToolBarViewModel;
    }

    /**
     * Computes the brightness variants of the trail color by trail intensity.
     *
     * @param baseColor the color of the weakest trail
     * @return an unmodifiable map from trail intensity to color
     */
    static Map<Integer, Color> computeTrailColors(Color baseColor) {
        return FXPaintFactory.computeBrightnessVariantsMap(
                baseColor,
                EtpetsBalance.TRAIL_INTENSITY_MIN,
                EtpetsBalance.TRAIL_INTENSITY_MAX,
                TRAIL_GROUP_COUNT,
                TRAIL_MAX_FACTOR_DELTA);
    }

    /**
     * Computes the hue variants of the pet color, evenly spread around the hue of {@code baseColor}.
     *
     * <p>The list is ordered by genome quality: the first variant, for the lowest quality, has the largest negative hue
     * shift, and the last variant has the largest positive one.
     *
     * @param baseColor the pet color of the middle genome quality
     * @return an unmodifiable list of the hue variants, one per hue group
     */
    static List<Color> computePetColors(Color baseColor) {
        double hueStep = (2.0d * PET_MAX_HUE_SHIFT_DEGREES) / (PET_HUE_GROUP_COUNT - 1);
        List<Color> colors = new ArrayList<>(PET_HUE_GROUP_COUNT);
        for (int groupIndex = 0; groupIndex < PET_HUE_GROUP_COUNT; groupIndex++) {
            double hueShift = -PET_MAX_HUE_SHIFT_DEGREES + (groupIndex * hueStep);
            colors.add(baseColor.deriveColor(hueShift, 1.0d, 1.0d, 1.0d));
        }
        return List.copyOf(colors);
    }

    /**
     * Creates one shape per color of a map of color variants. Values with the same color share the same shape.
     *
     * @param variantColors the map from value to color
     * @param shapeFactory  the function that creates the shape of a color
     * @return an unmodifiable map from value to shape with the same keys as {@code variantColors}
     */
    static Map<Integer, PolygonShape> createVariantShapes(Map<Integer, Color> variantColors,
                                                          Function<Color, PolygonShape> shapeFactory) {
        Map<Color, PolygonShape> shapesByColor = new HashMap<>();
        Map<Integer, PolygonShape> variantShapes = HashMap.newHashMap(variantColors.size());
        for (Map.Entry<Integer, Color> entry : variantColors.entrySet()) {
            variantShapes.put(entry.getKey(), shapesByColor.computeIfAbsent(entry.getValue(), shapeFactory));
        }
        return Collections.unmodifiableMap(variantShapes);
    }

    /**
     * Resolves the shape of a resource by its type and its current amount.
     *
     * @param entity       the resource whose shape is resolved
     * @param plantShapes  the shapes of the plants for each amount in the value range of the plants
     * @param insectShapes the shapes of the insects for each amount in the value range of the insects
     * @return the shape, or empty if there is no resource
     */
    static Optional<PolygonShape> resolveResourceShape(ResourceEntity entity,
                                                       Map<Integer, PolygonShape> plantShapes,
                                                       Map<Integer, PolygonShape> insectShapes) {
        return switch (entity) {
            case Plant plant -> Optional.ofNullable(plantShapes.get(
                    clampToMapRange(plant.currentAmount(),
                            EtpetsBalance.PLANT_CURRENT_AMOUNT_MIN,
                            EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX)));
            case Insect insect -> Optional.ofNullable(insectShapes.get(
                    clampToMapRange(insect.currentAmount(),
                            EtpetsBalance.INSECT_CURRENT_AMOUNT_MIN,
                            EtpetsBalance.INSECT_CURRENT_AMOUNT_MAX)));
            case NoResource _ -> Optional.empty();
        };
    }

    /**
     * Resolves the shape of an agent: of a pet by its genome quality score and whether it is dead, and of an egg by its
     * remaining incubation time.
     *
     * <p>The score range from {@code 0.0} to {@code 1.0} is split into equal parts, one per shape in the list; a score
     * of {@code 1.0} belongs to the last shape.
     *
     * @param entity          the agent whose shape is resolved
     * @param livingPetShapes the shapes of the living pets ordered by genome quality; not empty
     * @param deadPetShapes   the shapes of the dead pets ordered by genome quality; not empty
     * @param petEggShapes    the shapes of the eggs for each remaining incubation time in its value range
     * @return the shape, or empty if there is no agent
     */
    static Optional<PolygonShape> resolveAgentShape(AgentEntity entity,
                                                    List<PolygonShape> livingPetShapes,
                                                    List<PolygonShape> deadPetShapes,
                                                    Map<Integer, PolygonShape> petEggShapes) {
        return switch (entity) {
            case Pet pet -> {
                List<PolygonShape> petShapes = pet.isDead() ? deadPetShapes : livingPetShapes;
                yield Optional.of(petShapes.get(computePetGroupIndex(pet, petShapes.size())));
            }
            case PetEgg egg -> Optional.ofNullable(petEggShapes.get(
                    clampToMapRange(egg.incubationRemaining(),
                            EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN,
                            EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MAX)));
            case NoAgent _ -> Optional.empty();
        };
    }

    @SuppressWarnings("NumericCastThatLosesPrecision")
    private static int computePetGroupIndex(Pet pet, int groupCount) {
        double groupValue = Math.floor(pet.traits().genomeQualityScore() * groupCount);
        return Math.clamp((long) groupValue, 0, groupCount - 1);
    }

    private static int clampToMapRange(double value,
                                       int min,
                                       int max) {
        if (Double.isNaN(value)) {
            return min;
        }
        return Math.clamp(Math.round(value), min, max);
    }

    private static Color resolveTerrainFillColor(EntityRenderDescriptor descriptor,
                                                 TerrainEntity entity,
                                                 Map<Integer, Color> trailColors) {
        Color baseColor = descriptor.colorOrFallback();
        return switch (entity) {
            case Trail trail -> trailColors.getOrDefault(
                    clampToMapRange(trail.intensity(),
                            EtpetsBalance.TRAIL_INTENSITY_MIN,
                            EtpetsBalance.TRAIL_INTENSITY_MAX),
                    baseColor);
            case TerrainConstant _ -> baseColor;
        };
    }

    private static PolygonShape createRockShape(Color rockColor) {
        return new PolygonShape(List.of(
                // Upper left edge
                PolygonShape.Part.of(FXPaintFactory.adjustBrightness(rockColor, ROCK_UPPER_EDGE_BRIGHTNESS_FACTOR),
                        -1.12d, 0.0d, -0.56d, -0.97d, 0.56d, -0.97d, 0.34d, -0.6d, -0.36d, -0.6d,
                        -0.7d, 0.0d),
                // Lower right edge
                PolygonShape.Part.of(FXPaintFactory.adjustBrightness(rockColor, ROCK_LOWER_EDGE_BRIGHTNESS_FACTOR),
                        1.12d, 0.0d, 0.56d, 0.97d, -0.56d, 0.97d, -0.34d, 0.6d, 0.36d, 0.6d,
                        0.7d, 0.0d)));
    }

    /**
     * Creates the waves of a water cell, which continue in the waves of the neighboring water cells.
     *
     * @param waterColor the color of the water cell
     * @return the shape of the waves
     */
    private static PolygonShape createWaterShape(Color waterColor) {
        Color waveColor = FXPaintFactory.adjustBrightness(waterColor, WATER_WAVE_BRIGHTNESS_FACTOR);
        return new PolygonShape(List.of(
                // Upper wave
                PolygonShape.Part.of(waveColor,
                        -0.833d, -0.557d, -0.65d, -0.49d, -0.217d, -0.65d, 0.217d, -0.49d, 0.65d, -0.65d,
                        0.815d, -0.587d, 0.915d, -0.413d, 0.65d, -0.51d, 0.217d, -0.35d, -0.217d, -0.51d,
                        -0.65d, -0.35d, -0.898d, -0.443d),
                // Lower wave
                PolygonShape.Part.of(waveColor,
                        -0.91d, 0.417d, -0.65d, 0.51d, -0.217d, 0.35d, 0.217d, 0.51d, 0.65d, 0.35d,
                        0.898d, 0.443d, 0.833d, 0.555d, 0.65d, 0.49d, 0.217d, 0.65d, -0.217d, 0.49d,
                        -0.65d, 0.65d, -0.815d, 0.587d)));
    }

    private static PolygonShape createPlantShape(Color leafColor) {
        return new PolygonShape(List.of(
                // Right leaf
                PolygonShape.Part.of(leafColor,
                        0.04d, 0.92d, 0.19d, 0.36d, 0.42d, -0.06d, 0.7d, -0.32d, 0.97d, -0.3d,
                        1.02d, 0.02d, 0.88d, 0.4d, 0.6d, 0.74d, 0.26d, 0.94d),
                // Left leaf
                PolygonShape.Part.of(leafColor,
                        -0.04d, 0.92d, -0.19d, 0.36d, -0.42d, -0.06d, -0.7d, -0.32d, -0.97d, -0.3d,
                        -1.02d, 0.02d, -0.88d, 0.4d, -0.6d, 0.74d, -0.26d, 0.94d),
                // Center leaf
                PolygonShape.Part.of(leafColor,
                        0.0d, -0.98d, 0.24d, -0.72d, 0.35d, -0.38d, 0.28d, -0.04d, 0.12d, 0.34d,
                        0.0d, 0.62d, -0.12d, 0.34d, -0.28d, -0.04d, -0.35d, -0.38d, -0.24d, -0.72d)));
    }

    private static PolygonShape createInsectShape(Color wingColor) {
        return new PolygonShape(List.of(
                // Wings and feelers
                PolygonShape.Part.of(wingColor,
                        0.0d, -0.62d, 0.08d, -0.64d, 0.25d, -0.96d, 0.36d, -0.92d, 0.18d, -0.56d,
                        0.17d, -0.42d, 0.44d, -0.7d, 0.74d, -0.66d, 0.98d, -0.28d, 0.88d, 0.0d,
                        0.52d, 0.12d, 0.74d, 0.34d, 0.66d, 0.64d, 0.42d, 0.78d, 0.18d, 0.58d,
                        0.08d, 0.42d, 0.0d, 0.46d, -0.08d, 0.42d, -0.18d, 0.58d, -0.42d, 0.78d,
                        -0.66d, 0.64d, -0.74d, 0.34d, -0.52d, 0.12d, -0.88d, 0.0d, -0.98d, -0.28d,
                        -0.74d, -0.66d, -0.44d, -0.7d, -0.17d, -0.42d, -0.18d, -0.56d, -0.36d, -0.92d,
                        -0.25d, -0.96d, -0.08d, -0.64d),
                // Body
                PolygonShape.Part.of(FXPaintFactory.adjustBrightness(wingColor, INSECT_BODY_BRIGHTNESS_FACTOR),
                        0.0d, -0.6d, 0.1d, -0.54d, 0.13d, -0.3d, 0.11d, 0.22d, 0.0d, 0.66d,
                        -0.11d, 0.22d, -0.13d, -0.3d, -0.1d, -0.54d)));
    }

    private static PolygonShape createLivingPetShape(Color bodyColor) {
        return new PolygonShape(List.of(
                createPetBodyPart(bodyColor),
                // Eye
                PolygonShape.Part.of(PET_EYE_COLOR,
                        0.338d, 0.091d, 0.247d, 0.247d, 0.091d, 0.338d, -0.091d, 0.338d, -0.247d, 0.247d,
                        -0.338d, 0.091d, -0.338d, -0.091d, -0.247d, -0.247d, -0.091d, -0.338d, 0.091d, -0.338d,
                        0.247d, -0.247d, 0.338d, -0.091d),
                // Pupil
                PolygonShape.Part.of(PET_PUPIL_COLOR,
                        0.166d, 0.089d, 0.069d, 0.186d, -0.069d, 0.186d, -0.166d, 0.089d, -0.166d, -0.049d,
                        -0.069d, -0.146d, 0.069d, -0.146d, 0.166d, -0.049d)));
    }

    private static PolygonShape createDeadPetShape(Color bodyColor, Color crossColor) {
        return new PolygonShape(List.of(
                createPetBodyPart(bodyColor),
                // Cross
                PolygonShape.Part.of(crossColor,
                        -0.47d, -0.23d, -0.27d, -0.43d, 0.0d, -0.16d, 0.27d, -0.43d, 0.47d, -0.23d,
                        0.2d, 0.04d, 0.47d, 0.31d, 0.27d, 0.51d, 0.0d, 0.24d, -0.27d, 0.51d,
                        -0.47d, 0.31d, -0.2d, 0.04d)));
    }

    private static PolygonShape.Part createPetBodyPart(Color bodyColor) {
        return PolygonShape.Part.of(bodyColor,
                0.0d, -0.64d, 0.2d, -0.61d, 0.35d, -0.78d, 0.33d, -0.87d, 0.38d, -0.96d,
                0.48d, -0.98d, 0.57d, -0.91d, 0.58d, -0.79d, 0.52d, -0.71d, 0.45d, -0.7d,
                0.34d, -0.55d, 0.54d, -0.4d, 0.68d, -0.18d, 0.76d, 0.08d, 0.78d, 0.32d,
                0.75d, 0.66d, 0.66d, 0.84d, 0.5d, 0.95d, 0.36d, 0.88d, 0.26d, 0.68d,
                0.16d, 0.88d, 0.0d, 0.96d, -0.16d, 0.88d, -0.26d, 0.68d, -0.36d, 0.88d,
                -0.5d, 0.95d, -0.66d, 0.84d, -0.75d, 0.66d, -0.78d, 0.32d, -0.76d, 0.08d,
                -0.68d, -0.18d, -0.54d, -0.4d, -0.34d, -0.55d, -0.45d, -0.7d, -0.52d, -0.71d,
                -0.58d, -0.79d, -0.57d, -0.91d, -0.48d, -0.98d, -0.38d, -0.96d, -0.33d, -0.87d,
                -0.35d, -0.78d, -0.2d, -0.61d);
    }

    private static PolygonShape createPetEggShape(Color shellColor, Color borderColor) {
        return new PolygonShape(List.of(
                // Border
                PolygonShape.Part.of(borderColor,
                        0.0d, -0.93d, 0.2d, -0.87d, 0.38d, -0.69d, 0.53d, -0.42d, 0.63d, -0.1d,
                        0.67d, 0.2d, 0.63d, 0.48d, 0.49d, 0.72d, 0.27d, 0.88d, 0.0d, 0.94d,
                        -0.27d, 0.88d, -0.49d, 0.72d, -0.63d, 0.48d, -0.67d, 0.2d, -0.63d, -0.1d,
                        -0.53d, -0.42d, -0.38d, -0.69d, -0.2d, -0.87d),
                // Shell
                PolygonShape.Part.of(shellColor,
                        0.0d, -0.77d, 0.15d, -0.71d, 0.28d, -0.55d, 0.4d, -0.33d, 0.48d, -0.06d,
                        0.52d, 0.2d, 0.48d, 0.42d, 0.37d, 0.61d, 0.2d, 0.74d, 0.0d, 0.78d,
                        -0.2d, 0.74d, -0.37d, 0.61d, -0.48d, 0.42d, -0.52d, 0.2d, -0.48d, -0.06d,
                        -0.4d, -0.33d, -0.28d, -0.55d, -0.15d, -0.71d),
                // Large spot
                PolygonShape.Part.of(borderColor,
                        0.043d, 0.384d, -0.076d, 0.503d, -0.244d, 0.503d, -0.363d, 0.384d, -0.363d, 0.216d,
                        -0.244d, 0.097d, -0.076d, 0.097d, 0.043d, 0.216d),
                // Medium spot
                PolygonShape.Part.of(borderColor,
                        0.348d, 0.021d, 0.261d, 0.108d, 0.139d, 0.108d, 0.052d, 0.021d, 0.052d, -0.101d,
                        0.139d, -0.188d, 0.261d, -0.188d, 0.348d, -0.101d),
                // Small spot
                PolygonShape.Part.of(borderColor,
                        -0.028d, -0.318d, -0.088d, -0.258d, -0.172d, -0.258d, -0.232d, -0.318d, -0.232d, -0.402d,
                        -0.172d, -0.462d, -0.088d, -0.462d, -0.028d, -0.402d)));
    }

    @Override
    protected void initializeSimulation(CanvasPainters painters, EtpetsConfig config, CellDimension cellDimension) {
        Color backgroundColor = renderDescriptorRegistry
                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_GROUND)
                .colorOrFallback();
        painters.base().fillCanvasBackground(backgroundColor);

        Map<Integer, Color> trailColors = computeTrailColors(renderDescriptorRegistry
                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_TRAIL)
                .colorOrFallback());
        rockShape = createRockShape(renderDescriptorRegistry
                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_ROCK)
                .colorOrFallback());
        waterShape = createWaterShape(renderDescriptorRegistry
                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_WATER)
                .colorOrFallback());

        cellTerrainDrawer = (descriptor, painter, cell, _) ->
                painter.drawCell(
                        cell.coordinate(),
                        resolveTerrainFillColor(descriptor, cell.entity(), trailColors),
                        null,
                        NO_STROKE_LINE_WIDTH);
        cellResourceDrawer = createResourceDrawer();
        cellAgentDrawer = createAgentDrawer();
    }

    @Override
    protected void handleSelectedGridCellChanged(FXGridCanvasPainter painter,
                                                 @Nullable EtpetsCell oldGridCell,
                                                 @Nullable EtpetsCell newGridCell) {
        if (oldGridCell != null) {
            painter.clearCanvasBackground();
        }
        if (newGridCell != null) {
            drawSelectionMarker(painter, newGridCell.coordinate(), SELECTED_STROKE_COLOR);
        }
    }

    @Override
    protected void drawSimulation(CanvasPainters painters,
                                  EtpetsGridModel currentGridModel,
                                  int stepCount,
                                  int lastDrawnStepCount) {
        if ((cellTerrainDrawer == null) || (cellResourceDrawer == null) || (cellAgentDrawer == null)) {
            AppLogger.warn("EtpetsMainView: Skipping canvas draw: cell drawers are not initialized");
            return;
        }
        PolygonShape rockPattern = Objects.requireNonNull(rockShape);
        PolygonShape waterPattern = Objects.requireNonNull(waterShape);

        painters.dynamic().clearCanvasBackground();

        var terrainModel = currentGridModel.terrainModel();
        var resourceModel = currentGridModel.resourceModel();
        var agentModel = currentGridModel.agentModel();

        var rockDescriptor = renderDescriptorRegistry.requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_ROCK);
        List<GridCoordinate> rockCoordinates =
                terrainModel.filteredCoordinates(entity -> entity == TerrainConstant.ROCK);
        rockCoordinates.forEach(coordinate ->
                painters.dynamic().drawCell(coordinate, rockDescriptor.color(), rockDescriptor.borderColor(),
                        NO_STROKE_LINE_WIDTH));

        var waterDescriptor = renderDescriptorRegistry.requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_WATER);
        List<GridCoordinate> waterCoordinates =
                terrainModel.filteredCoordinates(entity -> entity == TerrainConstant.WATER);
        waterCoordinates.forEach(coordinate ->
                painters.dynamic().drawCell(coordinate, waterDescriptor.color(), waterDescriptor.borderColor(),
                        NO_STROKE_LINE_WIDTH));

        terrainModel.filteredCells(entity -> entity instanceof Trail)
                .forEach(cell -> cellTerrainDrawer.draw(
                        renderDescriptorRegistry.requireByDescriptorId(cell.descriptorId()),
                        painters.dynamic(),
                        cell,
                        stepCount));

        var resourceCells = resourceModel.nonDefaultCells();
        resourceCells.forEach(cell ->
                painters.dynamic().drawCell(cell.coordinate(), FOOD_BACKGROUND_COLOR, null, NO_STROKE_LINE_WIDTH));

        // Draw the shapes only after all cells are filled, because filled cells slightly overlap their neighbors
        rockCoordinates.forEach(coordinate -> painters.dynamic().drawPolygonShapeInCell(coordinate, rockPattern));
        waterCoordinates.forEach(coordinate -> painters.dynamic().drawPolygonShapeInCell(coordinate, waterPattern));

        resourceCells.forEach(cell -> cellResourceDrawer.draw(
                renderDescriptorRegistry.requireByDescriptorId(cell.descriptorId()),
                painters.dynamic(),
                cell,
                stepCount));

        agentModel.nonDefaultCells()
                .forEach(cell -> cellAgentDrawer.draw(
                        renderDescriptorRegistry.requireByDescriptorId(cell.descriptorId()),
                        painters.dynamic(),
                        cell,
                        stepCount));
    }

    @Override
    protected List<SimulationUserActionDescriptor<EtpetsUserActionContext>> createUserActionDescriptors() {
        return List.of(
                new SimulationUserActionDescriptor<>(
                        ETPETS_TOOL_ID_SET_TERRAIN,
                        SimulationUserActionScope.SELECTED_CELL,
                        ETPETS_TOOLBAR_SET_TERRAIN,
                        ETPETS_TOOLBAR_SET_TERRAIN_TOOLTIP,
                        () -> Optional.of(editToolBarViewModel.getSelectedTerrainChoice())
                                .map(EtpetsUserActionContext.SetTerrain::new)
                                .map(Function.identity())),
                new SimulationUserActionDescriptor<>(
                        ETPETS_TOOL_ID_SET_RESOURCE,
                        SimulationUserActionScope.SELECTED_CELL,
                        ETPETS_TOOLBAR_SET_RESOURCE,
                        ETPETS_TOOLBAR_SET_RESOURCE_TOOLTIP,
                        () -> Optional.of(editToolBarViewModel.getSelectedResourceChoice())
                                .map(EtpetsUserActionContext.SetResource::new)
                                .map(Function.identity())),
                new SimulationUserActionDescriptor<>(
                        ETPETS_TOOL_ID_REMOVE_AGENT,
                        EtpetsUserActionContext.FixedAction.REMOVE_AGENT,
                        SimulationUserActionScope.SELECTED_CELL,
                        ETPETS_TOOLBAR_REMOVE_AGENT,
                        ETPETS_TOOLBAR_REMOVE_AGENT_TOOLTIP)
        );
    }

    @Override
    protected Node createEditToolBarOptionPanel(ObjectProperty<String> selectedToolId) {
        return createOptionPanel(
                createChoiceOptionBox(editToolBarViewModel.selectedTerrainChoiceProperty(),
                        ETPETS_TOOLBAR_SET_TERRAIN_OPTION,
                        ETPETS_TOOLBAR_SET_TERRAIN_OPTION_TOOLTIP,
                        ETPETS_TOOL_ID_SET_TERRAIN,
                        selectedToolId),
                createChoiceOptionBox(editToolBarViewModel.selectedResourceChoiceProperty(),
                        ETPETS_TOOLBAR_SET_RESOURCE_OPTION,
                        ETPETS_TOOLBAR_SET_RESOURCE_OPTION_TOOLTIP,
                        ETPETS_TOOL_ID_SET_RESOURCE,
                        selectedToolId));
    }

    private CellDrawer<ResourceEntity> createResourceDrawer() {
        Map<Integer, PolygonShape> plantShapes = createVariantShapes(
                FXPaintFactory.computeBrightnessVariantsMap(
                        renderDescriptorRegistry
                                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_PLANT)
                                .colorOrFallback(),
                        EtpetsBalance.PLANT_CURRENT_AMOUNT_MIN,
                        EtpetsBalance.PLANT_CURRENT_AMOUNT_MAX,
                        PLANT_GROUP_COUNT,
                        PLANT_MAX_FACTOR_DELTA),
                EtpetsMainView::createPlantShape);
        Map<Integer, PolygonShape> insectShapes = createVariantShapes(
                FXPaintFactory.computeBrightnessVariantsMap(
                        renderDescriptorRegistry
                                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_INSECT)
                                .colorOrFallback(),
                        EtpetsBalance.INSECT_CURRENT_AMOUNT_MIN,
                        EtpetsBalance.INSECT_CURRENT_AMOUNT_MAX,
                        INSECT_GROUP_COUNT,
                        INSECT_MAX_FACTOR_DELTA),
                EtpetsMainView::createInsectShape);

        return (_, painter, cell, _) ->
                resolveResourceShape(cell.entity(), plantShapes, insectShapes)
                        .ifPresent(shape -> painter.drawPolygonShapeInCell(cell.coordinate(), shape));
    }

    private CellDrawer<AgentEntity> createAgentDrawer() {
        Color petBaseColor = renderDescriptorRegistry
                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_PET)
                .colorOrFallback();
        Color deadPetCrossColor = FXPaintFactory.adjustBrightness(petBaseColor, DEAD_PET_BRIGHTNESS_FACTOR);
        List<Color> petColors = computePetColors(petBaseColor);
        List<PolygonShape> livingPetShapes = petColors.stream()
                .map(EtpetsMainView::createLivingPetShape)
                .toList();
        List<PolygonShape> deadPetShapes = petColors.stream()
                .map(color -> createDeadPetShape(color, deadPetCrossColor))
                .toList();

        EntityRenderDescriptor petEggDescriptor = renderDescriptorRegistry
                .requireByDescriptorId(EtpetsEntity.DESCRIPTOR_ID_PET_EGG);
        Color petEggBorderColor = petEggDescriptor.borderColorOrFallback();
        Map<Integer, PolygonShape> petEggShapes = createVariantShapes(
                FXPaintFactory.computeBrightnessVariantsMap(
                        petEggDescriptor.colorOrFallback(),
                        EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MIN,
                        EtpetsBalance.PET_EGG_INCUBATION_REMAINING_MAX,
                        PET_EGG_GROUP_COUNT,
                        PET_EGG_MAX_FACTOR_DELTA),
                color -> createPetEggShape(color, petEggBorderColor));

        return (_, painter, cell, _) ->
                resolveAgentShape(cell.entity(), livingPetShapes, deadPetShapes, petEggShapes)
                        .ifPresent(shape -> painter.drawPolygonShapeInCell(cell.coordinate(), shape));
    }

}
