package de.mkalb.etpetssim.simulations.conway.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntityDescriptorProvider;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import org.jspecify.annotations.Nullable;

/**
 * Cell states for Conway's Game of Life.
 *
 * <p>Each enum constant represents one grid cell state and carries descriptor metadata
 * used for descriptor registry registration and rendering.
 */
public enum ConwayEntity implements ConstantGridEntityDescriptorProvider {
    DEAD(
            "dead",
            "conway.entity.dead.name",
            "conway.entity.dead.description",
            null,
            RgbaColor.parseHex("#ffffe0"), // Light yellow
            null
    ),
    ALIVE(
            "alive",
            "conway.entity.alive.name",
            "conway.entity.alive.description",
            null,
            RgbaColor.parseHex("#8b0000"), // Dark red
            RgbaColor.parseHex("#cd5c5c") // Indian red
    );

    private final GridEntityDescriptorSpec spec;

    @SuppressWarnings("SameParameterValue")
    ConwayEntity(String descriptorId,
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

    public boolean isDead() {
        return this == DEAD;
    }

    public boolean isAlive() {
        return this == ALIVE;
    }

}
