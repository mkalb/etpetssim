package de.mkalb.etpetssim.simulations.snake.model.entity;

import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;
import de.mkalb.etpetssim.engine.model.entity.SpecBackedGridEntityDescriptorProvider;
import org.jspecify.annotations.Nullable;

/**
 * Entity descriptors for the Snake simulation.
 *
 * <p>Provides visual and metadata specifications for ground, walls, food, snake heads, and snake segments.
 */
public enum EntityDescriptors implements SpecBackedGridEntityDescriptorProvider {
    GROUND(
            SnakeEntity.DESCRIPTOR_ID_GROUND,
            "snake.entity.ground.name",
            "snake.entity.ground.description",
            null,
            RgbaColor.parseHex("#0b1220"),
            null
    ),
    WALL(
            SnakeEntity.DESCRIPTOR_ID_WALL,
            "snake.entity.wall.name",
            "snake.entity.wall.description",
            null,
            RgbaColor.parseHex("#4a4a4a"),
            RgbaColor.parseHex("#7a7a7a")
    ),
    GROWTH_FOOD(
            SnakeEntity.DESCRIPTOR_ID_GROWTH_FOOD,
            "snake.entity.growthfood.name",
            "snake.entity.growthfood.description",
            null,
            RgbaColor.parseHex("#ffcc00"),
            RgbaColor.parseHex("#cc9900")
    ),
    SNAKE_SEGMENT(
            SnakeEntity.DESCRIPTOR_ID_SNAKE_SEGMENT,
            "snake.entity.snakesegment.name",
            "snake.entity.snakesegment.description",
            null,
            RgbaColor.parseHex("#4caf50"),
            RgbaColor.parseHex("#2e7d32")
    ),
    SNAKE_HEAD(
            SnakeEntity.DESCRIPTOR_ID_SNAKE_HEAD,
            "snake.entity.snakehead.name",
            "snake.entity.snakehead.description",
            null,
            RgbaColor.parseHex("#00838f"),
            RgbaColor.parseHex("#006064")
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
