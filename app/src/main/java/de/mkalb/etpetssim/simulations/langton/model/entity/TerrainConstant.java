package de.mkalb.etpetssim.simulations.langton.model.entity;

import de.mkalb.etpetssim.engine.model.entity.ConstantGridEntityDescriptorProvider;
import de.mkalb.etpetssim.engine.model.entity.GridEntityDescriptorSpec;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Terrain cell states for the Langton's Ant simulation.
 *
 * <p>Each constant represents one terrain cell state identified by a {@code ruleIndex}.
 * The special value {@link #UNVISITED} (rule index {@code -1}) marks cells that have
 * not yet been visited by any ant. Constants {@link #COLOR_0} through {@link #COLOR_15}
 * represent the 16 color states used by Langton's Ant rule sets.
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

    UNVISITED(-1, Color.WHITE),
    COLOR_0(0, Color.LIGHTGRAY),
    COLOR_1(1, Color.BLACK),
    COLOR_2(2, Color.ROYALBLUE),
    COLOR_3(3, Color.YELLOW),
    COLOR_4(4, Color.DARKGREEN),
    COLOR_5(5, Color.PINK),
    COLOR_6(6, Color.PURPLE),
    COLOR_7(7, Color.CYAN),
    COLOR_8(8, Color.SADDLEBROWN),
    COLOR_9(9, Color.PALEGREEN),
    COLOR_10(10, Color.NAVY),
    COLOR_11(11, Color.LIGHTSKYBLUE),
    COLOR_12(12, Color.INDIGO),
    COLOR_13(13, Color.VIOLET),
    COLOR_14(14, Color.DARKSLATEGRAY),
    COLOR_15(15, Color.GOLD);

    private static final Map<Integer, TerrainConstant> BY_RULE_INDEX = HashMap.newHashMap(values().length);

    static {
        for (TerrainConstant constant : values()) {
            BY_RULE_INDEX.put(constant.ruleIndex(), constant);
        }
    }

    private final int ruleIndex;
    private final GridEntityDescriptorSpec spec;

    TerrainConstant(int ruleIndex,
                    Color color) {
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
     * correspond to the color states used in Langton's Ant rule sets.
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
