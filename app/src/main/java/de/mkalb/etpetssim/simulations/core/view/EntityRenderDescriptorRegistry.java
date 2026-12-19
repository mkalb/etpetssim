package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorRegistry;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.ui.FXPaintFactory;
import javafx.scene.paint.Color;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Registry for looking up {@link EntityRenderDescriptor} instances by their descriptor ID.
 *
 * <p>It is the only place that converts entity colors to JavaFX colors: each descriptor is converted once when the
 * registry is created, so drawing a cell needs no conversion. The registry cannot be changed after its creation.
 */
public final class EntityRenderDescriptorRegistry {

    private final Map<String, EntityRenderDescriptor> descriptorsById;

    private EntityRenderDescriptorRegistry(Map<String, EntityRenderDescriptor> descriptorsById) {
        this.descriptorsById = descriptorsById;
    }

    /**
     * Creates a registry with the render descriptors of all descriptors in the given registry.
     *
     * @param entityDescriptorRegistry the registry whose descriptors are converted
     * @return a populated registry instance
     */
    public static EntityRenderDescriptorRegistry from(GridEntityDescriptorRegistry entityDescriptorRegistry) {
        return new EntityRenderDescriptorRegistry(entityDescriptorRegistry.descriptors().stream()
                .collect(Collectors.toUnmodifiableMap(
                        GridEntityDescriptor::descriptorId,
                        EntityRenderDescriptorRegistry::toRenderDescriptor)));
    }

    private static EntityRenderDescriptor toRenderDescriptor(GridEntityDescriptor descriptor) {
        return new EntityRenderDescriptor(
                descriptor,
                toNullableColor(descriptor.color()),
                toNullableColor(descriptor.borderColor()));
    }

    private static @Nullable Color toNullableColor(@Nullable RgbaColor color) {
        return (color != null) ? FXPaintFactory.toColor(color) : null;
    }

    /**
     * Finds the {@link EntityRenderDescriptor} for the given descriptor ID.
     *
     * @param descriptorId the unique descriptor identifier
     * @return an {@link Optional} containing the descriptor if present; otherwise {@link Optional#empty()}
     */
    public Optional<EntityRenderDescriptor> findByDescriptorId(String descriptorId) {
        return Optional.ofNullable(descriptorsById.get(descriptorId));
    }

    /**
     * Returns the {@link EntityRenderDescriptor} for the given descriptor ID.
     *
     * @param descriptorId the unique descriptor identifier
     * @return the {@link EntityRenderDescriptor} associated with the given ID
     * @throws NoSuchElementException if no descriptor is found for the specified ID
     */
    public EntityRenderDescriptor requireByDescriptorId(String descriptorId) {
        EntityRenderDescriptor descriptor = descriptorsById.get(descriptorId);
        if (descriptor == null) {
            throw new NoSuchElementException("No descriptor found for descriptorId: " + descriptorId);
        }
        return descriptor;
    }

}
