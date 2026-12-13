package github.kasuminova.novaeng.common.performance;

import com.valkyrieofnight.et.m_resources.features.ETRItems;
import net.minecraft.item.Item;

public final class DrillOutputLookup {

    private static final double[] RESEARCH_DAMAGE = new double[5];
    private static final double[] COMPONENT_MULTIPLIER = new double[5];
    private static final Item[] CRYSTALS = {
        ETRItems.LITHERITE_CRYSTAL, ETRItems.ERODIUM_CRYSTAL, ETRItems.KYRONITE_CRYSTAL,
        ETRItems.PLADIUM_CRYSTAL, ETRItems.IONITE_CRYSTAL, ETRItems.AETHIUM_CRYSTAL
    };

    static {
        for (int i = 0; i < RESEARCH_DAMAGE.length; i++) {
            RESEARCH_DAMAGE[i] = 1000 * Math.pow(i, 1.6);
            COMPONENT_MULTIPLIER[i] = 1 + Math.pow(i, 2.5);
        }
    }

    private DrillOutputLookup() {
    }

    public static double researchDamage(final byte research) {
        return RESEARCH_DAMAGE[research];
    }

    public static double componentMultiplier(final int components) {
        return COMPONENT_MULTIPLIER[components];
    }

    public static int crystalCount(final int research) {
        return research <= 1 ? 2 : research == 2 ? 4 : research == 3 ? 5 : 6;
    }

    public static Item crystal(final int index) {
        return CRYSTALS[index];
    }
}
