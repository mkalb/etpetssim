package de.mkalb.etpetssim.simulations.core.view;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptor;
import javafx.scene.paint.Color;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Entity descriptor with its colors as JavaFX {@link Color} values for rendering.
 *
 * <p>Instances are created by {@link EntityRenderDescriptorRegistry}.
 *
 * @param entityDescriptor the descriptor of the entity
 * @param color            fill color, or {@code null} if the entity descriptor has none
 * @param borderColor      border color, or {@code null} if the entity descriptor has none
 */
public record EntityRenderDescriptor(
        GridEntityDescriptor entityDescriptor,
        @Nullable Color color,
        @Nullable Color borderColor
) {

    /**
     * Returns the fill color, or {@link Color#BLACK} if none is set.
     *
     * @return the fill color or the fallback
     */
    public Color colorOrFallback() {
        return (color != null) ? color : Color.BLACK;
    }

    /**
     * Returns the border color as an {@link Optional} view.
     *
     * @return an {@link Optional} containing the border color, or empty if not set
     */
    public Optional<Color> borderColorAsOptional() {
        return Optional.ofNullable(borderColor);
    }

    /**
     * Returns the border color, or {@link Color#BLACK} if none is set.
     *
     * @return the border color or the fallback
     */
    public Color borderColorOrFallback() {
        return (borderColor != null) ? borderColor : Color.BLACK;
    }

}
