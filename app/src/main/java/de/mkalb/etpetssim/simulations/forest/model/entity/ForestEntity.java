package de.mkalb.etpetssim.simulations.forest.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntityDescriptorProvider;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import org.jspecify.annotations.Nullable;

/**
 * Cell states for the Forest-fire model.
 *
 * <p>Each enum constant represents one grid cell state and carries descriptor metadata
 * used for descriptor registry registration and rendering.
 */
public enum ForestEntity implements ConstantGridEntityDescriptorProvider {
    EMPTY(
            "empty",
            "forest.entity.empty.name",
            "forest.entity.empty.description",
            null,
            RgbaColor.of(30, 20, 10),
            null
    ),
    TREE(
            "tree",
            "forest.entity.tree.name",
            "forest.entity.tree.description",
            "forest.entity.tree.emoji",
            RgbaColor.parseHex("#2e8b57"), // Sea green
            null
    ),
    BURNING(
            "burning",
            "forest.entity.burning.name",
            "forest.entity.burning.description",
            "forest.entity.burning.emoji",
            RgbaColor.parseHex("#ffd700"), // Gold
            RgbaColor.parseHex("#ff4500") // Orange red
    );

    private final GridEntityDescriptorSpec spec;

    ForestEntity(String descriptorId,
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

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public boolean isTree() {
        return this == TREE;
    }

    public boolean isBurning() {
        return this == BURNING;
    }

}
