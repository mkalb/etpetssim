package de.mkalb.etpetssim.engine.model.entity;

import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Represents a fully resolved descriptor for a grid entity, containing display-ready values.
 *
 * <p>Instances are created by {@link GridEntityDescriptorRegistry}, which resolves the localization keys supplied by
 * a {@link GridEntityDescriptorProvider} (for example {@code nameKey} and {@code descriptionKey}) into concrete
 * display strings via {@code AppLocalization}.
 *
 * @param descriptorId unique identifier for the entity descriptor
 * @param name         resolved display name
 * @param description  resolved description text
 * @param emoji        optional resolved emoji representation, or {@code null} if not set
 * @param color        optional fill color for rendering, or {@code null} if not set
 * @param borderColor  optional border color for rendering, or {@code null} if not set
 */
public record GridEntityDescriptor(
        String descriptorId,
        String name,
        String description,
        @Nullable String emoji,
        @Nullable RgbaColor color,
        @Nullable RgbaColor borderColor
) {

    /**
     * Returns the emoji for this entity as an {@link Optional} view.
     *
     * @return an {@link Optional} containing the emoji, or empty if not set
     */
    public Optional<String> emojiAsOptional() {
        return Optional.ofNullable(emoji);
    }

    /**
     * Returns the fill color for this entity as an {@link Optional} view.
     *
     * @return an {@link Optional} containing the fill color, or empty if not set
     */
    public Optional<RgbaColor> colorAsOptional() {
        return Optional.ofNullable(color);
    }

    /**
     * Returns the border color for this entity as an {@link Optional} view.
     *
     * @return an {@link Optional} containing the border color, or empty if not set
     */
    public Optional<RgbaColor> borderColorAsOptional() {
        return Optional.ofNullable(borderColor);
    }

    /**
     * Returns a short, human-readable string representation of this grid entity descriptor.
     *
     * <p>Format: {@code [<name>]}, for example {@code [Wall]}.
     *
     * @return a concise display string for this grid entity descriptor
     */
    public String toDisplayString() {
        return "[" + name + "]";
    }

}
