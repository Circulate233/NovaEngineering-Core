package github.kasuminova.novaeng.common.integration.prototype.processing.controller;


public enum MiningProfile {
    SMALL_ORE_DRILL("small_ore_drill", false, false, false, 1),
    MINERAL_EXTRACTOR("mineral_extractor", true, false, false, 1),
    MANA_ORE_DRILL("mana_ore_drill", false, true, true, 1),
    ORICHALCOS_DRILL("orichalcos_drill", true, true, false, 1),
    VOID_MINER("void_miner", false, true, false, 1.5),
    DIFFERENT_WORLD("different_world", true, true, false, 1.5);

    public final String name;
    public final boolean range;
    public final boolean dimensional;
    public final boolean manaInput;
    public final double durationMultiplier;

    MiningProfile(String name, boolean range, boolean dimensional, boolean manaInput, double durationMultiplier) {
        this.name = name;
        this.range = range;
        this.dimensional = dimensional;
        this.manaInput = manaInput;
        this.durationMultiplier = durationMultiplier;
    }

    public long energy() {
        return range ? 32_768 : 24_576;
    }

    public int duration(boolean advanced) {
        return (int) ((range ? 240 : 120) * durationMultiplier * (range && advanced ? 1.5 : 1));
    }
}
