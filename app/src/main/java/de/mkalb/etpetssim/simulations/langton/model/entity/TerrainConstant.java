package de.mkalb.etpetssim.simulations.langton.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntityDescriptorProvider;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import de.mkalb.etpetssim.engine.model.entity.RgbaColor;

import java.util.HashMap;
import java.util.Map;

/**
 * Terrain cell states for the Langton's ant simulation.
 *
 * <p>Each constant represents one terrain cell state identified by a {@code ruleIndex}.
 * The special value {@link #UNVISITED} (rule index {@code -1}) marks cells that have
 * not yet been visited by any ant. Constants {@link #COLOR_0} through {@link #COLOR_15}
 * represent the 16 color states used by Langton's ant rule sets.
 *
 * <p>The colors are chosen by brightness: {@link #COLOR_0} is light, {@link #COLOR_1} is black, {@link #COLOR_2}
 * has a medium brightness, and from {@link #COLOR_3} on, light and dark colors alternate. Neighboring states up to
 * {@link #COLOR_11} and the pair {@link #COLOR_2}/{@link #COLOR_0} have a contrast ratio of at least 3:1, so that
 * they differ also with color vision deficiencies. In rules with an even number of colors, the last state and
 * {@link #COLOR_0} are both light and differ mainly by hue.
 *
 * <p>Every constant carries a {@link GridEntityDescriptorSpec}
 * for descriptor-registry registration and rendering.
 */
public enum TerrainConstant implements LangtonEntity, ConstantGridEntityDescriptorProvider {

    UNVISITED(-1, RgbaColor.parseHex("#ffffff")), // White
    COLOR_0(0, RgbaColor.parseHex("#d3d3d3")), // Light gray
    COLOR_1(1, RgbaColor.parseHex("#000000")), // Black
    COLOR_2(2, RgbaColor.parseHex("#4169e1")), // Royal blue
    COLOR_3(3, RgbaColor.parseHex("#ffff00")), // Yellow
    COLOR_4(4, RgbaColor.parseHex("#006400")), // Dark green
    COLOR_5(5, RgbaColor.parseHex("#ffc0cb")), // Pink
    COLOR_6(6, RgbaColor.parseHex("#800080")), // Purple
    COLOR_7(7, RgbaColor.parseHex("#00ffff")), // Cyan
    COLOR_8(8, RgbaColor.parseHex("#8b4513")), // Saddle brown
    COLOR_9(9, RgbaColor.parseHex("#98fb98")), // Pale green
    COLOR_10(10, RgbaColor.parseHex("#000080")), // Navy
    COLOR_11(11, RgbaColor.parseHex("#87cefa")), // Light sky blue
    COLOR_12(12, RgbaColor.parseHex("#4b0082")), // Indigo
    COLOR_13(13, RgbaColor.parseHex("#ee82ee")), // Violet
    COLOR_14(14, RgbaColor.parseHex("#2f4f4f")), // Dark slate gray
    COLOR_15(15, RgbaColor.parseHex("#ffd700")); // Gold

    private static final Map<Integer, TerrainConstant> BY_RULE_INDEX = HashMap.newHashMap(values().length);

    static {
        for (TerrainConstant constant : values()) {
            BY_RULE_INDEX.put(constant.ruleIndex(), constant);
        }
    }

    private final int ruleIndex;
    private final GridEntityDescriptorSpec spec;

    TerrainConstant(int ruleIndex,
                    RgbaColor color) {
        this.ruleIndex = ruleIndex;
        String id = (ruleIndex < 0) ? "unvisited" : String.valueOf(ruleIndex);
        spec = new GridEntityDescriptorSpec(
                "terrain" + id,
                "langton.entity.terrain." + id + ".name",
                "langton.entity.terrain." + id + ".description",
                null,
                color,
                null);
    }

    /**
     * Returns the {@link TerrainConstant} associated with the given rule index.
     *
     * @param ruleIndex the rule index to look up
     * @return the matching {@link TerrainConstant}
     * @throws IllegalArgumentException if no constant exists for the given rule index
     */
    public static TerrainConstant requireByRuleIndex(int ruleIndex) {
        TerrainConstant result = BY_RULE_INDEX.get(ruleIndex);
        if (result == null) {
            throw new IllegalArgumentException("No TerrainConstant found for ruleIndex: " + ruleIndex);
        }
        return result;
    }

    public boolean isUnvisited() {
        return this == UNVISITED;
    }

    /**
     * Returns the rule index of this terrain constant.
     *
     * <p>The value {@code -1} is used for {@link #UNVISITED}; values {@code 0} to {@code 15}
     * correspond to the color states used in Langton's ant rule sets.
     *
     * @return the rule index
     */
    public int ruleIndex() {
        return ruleIndex;
    }

    @Override
    public GridEntityDescriptorSpec descriptorSpec() {
        return spec;
    }

    @Override
    public boolean isAgent() {
        return false;
    }

}
