package de.mkalb.etpetssim.engine.model.entity;

import org.jspecify.annotations.Nullable;

/**
 * Convenience interface for {@link GridEntityDescriptorProvider} implementations
 * backed by a {@link GridEntityDescriptorSpec}.
 *
 * <p>Implementations provide one {@link GridEntityDescriptorSpec} and reuse the default
 * descriptor accessors from this interface.
 */
public interface SpecBackedGridEntityDescriptorProvider extends GridEntityDescriptorProvider {

    /**
     * Returns the immutable descriptor specification for this entity.
     *
     * @return the {@link GridEntityDescriptorSpec} containing raw descriptor keys and rendering hints
     */
    GridEntityDescriptorSpec descriptorSpec();

    @Override
    default String descriptorId() {
        return descriptorSpec().descriptorId();
    }

    @Override
    default String nameKey() {
        return descriptorSpec().nameKey();
    }

    @Override
    default String descriptionKey() {
        return descriptorSpec().descriptionKey();
    }

    @Override
    default @Nullable String emojiKey() {
        return descriptorSpec().emojiKey();
    }

    @Override
    default @Nullable RgbaColor color() {
        return descriptorSpec().color();
    }

    @Override
    default @Nullable RgbaColor borderColor() {
        return descriptorSpec().borderColor();
    }

}
