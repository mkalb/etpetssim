package de.mkalb.etpetssim.simulations.lab.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntityDescriptorProvider;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import org.jspecify.annotations.Nullable;

/**
 * Cell states of the Simulation lab.
 *
 * <p>Each enum constant represents one grid cell state and carries descriptor metadata
 * used for descriptor registry registration and rendering.
 */
public enum LabEntity implements ConstantGridEntityDescriptorProvider {
    NORMAL(
            "normal",
            "lab.entity.normal.name",
            "lab.entity.normal.description",
            null,
            null,
            null
    ),
    HIGHLIGHTED(
            "highlighted",
            "lab.entity.highlighted.name",
            "lab.entity.highlighted.description",
            null,
            null,
            null
    );

    private final GridEntityDescriptorSpec spec;

    @SuppressWarnings("SameParameterValue")
    LabEntity(String descriptorId,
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
