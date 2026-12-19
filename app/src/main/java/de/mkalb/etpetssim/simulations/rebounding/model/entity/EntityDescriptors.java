package de.mkalb.etpetssim.simulations.rebounding.model.entity;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import org.jspecify.annotations.Nullable;

/**
 * Entity descriptors for the Rebound arena simulation.
 *
 * <p>Provides visual and metadata specifications for ground, walls, and rebounders.
 */
public enum EntityDescriptors implements SpecBackedGridEntityDescriptorProvider {
    GROUND(
            ReboundingEntity.DESCRIPTOR_ID_GROUND,
            "rebounding.entity.ground.name",
            "rebounding.entity.ground.description",
            null,
            RgbaColor.parseHex("#0b1220"),
            null
    ),
    WALL(
            ReboundingEntity.DESCRIPTOR_ID_WALL,
            "rebounding.entity.wall.name",
            "rebounding.entity.wall.description",
            null,
            RgbaColor.parseHex("#6b7280"),
            null
    ),
    REBOUNDER(
            ReboundingEntity.DESCRIPTOR_ID_REBOUNDER,
            "rebounding.entity.rebounder.name",
            "rebounding.entity.rebounder.description",
            null,
            RgbaColor.parseHex("#ffcc00"),
            null
    );

    private final GridEntityDescriptorSpec spec;

    @SuppressWarnings("SameParameterValue")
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
