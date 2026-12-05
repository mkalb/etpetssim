package de.mkalb.etpetssim.simulations.rebounding.model.entity;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import javafx.scene.paint.Color;
import org.jspecify.annotations.Nullable;

/**
 * Entity descriptors for the Rebounding Entities simulation.
 *
 * <p>Provides visual and metadata specifications for ground, walls, and rebounders.
 */
public enum EntityDescriptors implements SpecBackedGridEntityDescriptorProvider {
    GROUND(
            ReboundingEntity.DESCRIPTOR_ID_GROUND,
            "rebounding.entity.ground.name",
            "rebounding.entity.ground.description",
            null,
            Color.web("#0b1220"),
            null
    ),
    WALL(
            ReboundingEntity.DESCRIPTOR_ID_WALL,
            "rebounding.entity.wall.name",
            "rebounding.entity.wall.description",
            null,
            Color.web("#6b7280"),
            Color.web("#9ca3af")
    ),
    REBOUNDER(
            ReboundingEntity.DESCRIPTOR_ID_REBOUNDER,
            "rebounding.entity.rebounder.name",
            "rebounding.entity.rebounder.description",
            null,
            Color.web("#ffcc00"),
            Color.web("#cc9900")
    );

    private final GridEntityDescriptorSpec spec;

    @SuppressWarnings("SameParameterValue")
    EntityDescriptors(String descriptorId,
                      String nameKey,
                      String descriptionKey,
                      @Nullable String emojiKey,
                      @Nullable Color color,
                      @Nullable Color borderColor) {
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
