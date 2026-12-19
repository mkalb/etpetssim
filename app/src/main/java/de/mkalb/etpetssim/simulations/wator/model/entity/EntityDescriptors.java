package de.mkalb.etpetssim.simulations.wator.model.entity;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import org.jspecify.annotations.Nullable;

/**
 * Entity descriptors for the Wa-Tor predator-prey simulation.
 *
 * <p>Provides visual and metadata specifications for water, fish, and shark entities.
 */
public enum EntityDescriptors implements SpecBackedGridEntityDescriptorProvider {
    WATER(
            WatorEntity.DESCRIPTOR_ID_WATER,
            "wator.entity.water.name",
            "wator.entity.water.description",
            null,
            RgbaColor.of(20, 25, 100),
            null
    ),
    FISH(
            WatorEntity.DESCRIPTOR_ID_FISH,
            "wator.entity.fish.name",
            "wator.entity.fish.description",
            "wator.entity.fish.emoji",
            RgbaColor.of(0, 160, 100),
            RgbaColor.of(20, 25, 100)
    ),
    SHARK(
            WatorEntity.DESCRIPTOR_ID_SHARK,
            "wator.entity.shark.name",
            "wator.entity.shark.description",
            "wator.entity.shark.emoji",
            RgbaColor.of(200, 205, 205),
            RgbaColor.of(20, 25, 100)
    );

    private final GridEntityDescriptorSpec spec;

    EntityDescriptors(String descriptorId,
                      String nameKey,
                      String descriptionKey,
                      @Nullable String emojiKey,
                      @Nullable RgbaColor color,
                      @Nullable RgbaColor borderColor) {
        spec = new GridEntityDescriptorSpec(
                descriptorId,
                nameKey,
                descriptionKey,
                emojiKey,
                color,
                borderColor);
    }

    @Override
    public GridEntityDescriptorSpec descriptorSpec() {
        return spec;
    }

}
