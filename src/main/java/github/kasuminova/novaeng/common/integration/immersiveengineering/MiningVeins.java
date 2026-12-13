package github.kasuminova.novaeng.common.integration.immersiveengineering;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import blusunrize.immersiveengineering.api.DimensionChunkCoords;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler.MineralMix;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler.MineralWorldInfo;
import blusunrize.immersiveengineering.common.IESaveData;
import github.kasuminova.novaeng.common.handler.OreHandler;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

/**
 * Only seeds belong to this save data. IE owns all veins, including empty ones and overrides.
 */
public final class MiningVeins extends WorldSavedData {
    private static final String KEY = "novaeng_mining_seeds";
    private static MiningVeins current;
    private final Reference2ObjectOpenHashMap<MineralMix, Distribution> distributions = new Reference2ObjectOpenHashMap<>();
    private final Int2LongOpenHashMap seeds = new Int2LongOpenHashMap();

    public MiningVeins(String name) {
        super(name);
    }

    @SubscribeEvent
    public static void loaded(WorldEvent.Load event) {
        if (!(event.getWorld() instanceof WorldServer world)) return;
        int dimension = world.provider.getDimension();
        if (dimension == 0 || current == null) {
            current = (MiningVeins) world.loadData(MiningVeins.class, KEY);
            if (current == null) {
                current = new MiningVeins(KEY);
                world.setData(KEY, current);
            }
        }
        long seed = world.getSeed();
        if (!current.seeds.containsKey(dimension) || current.seeds.get(dimension) != seed) {
            current.seeds.put(dimension, seed);
            current.markDirty();
        }
    }

    @SubscribeEvent
    public static void unloaded(WorldEvent.Unload event) {
        if (event.getWorld() instanceof WorldServer world && world.provider.getDimension() == 0) current = null;
    }

    /**
     * Called only by PE owner-thread events. Never generate an unknown dimension with another seed.
     */
    public static @Nullable MineralWorldInfo resolve(DimensionChunkCoords pos) {
        var info = ExcavatorHandler.mineralCache.get(pos);
        if (info != null) return info;
        if (!current.seeds.containsKey(pos.dimension)) return null;

        // Chunk.getRandomWithSeed uses int overflow before promotion, including z * z.
        long seed = current.seeds.get(pos.dimension);
        var random = new Random((seed + (long) pos.x * pos.x * 4987142 + pos.x * 5947611L
            + pos.z * pos.z * 4392871L + pos.z * 389711L) ^ 940610L);
        info = new MineralWorldInfo();
        if (random.nextDouble() <= ExcavatorHandler.mineralChance) {
            // IE 0.12-98 checks the dimension on pos and neighbors in mineralCache only.
            var selection = new ExcavatorHandler.MineralSelection(null, pos, 2);
            if (selection.getTotalWeight() > 0) {
                int weight = selection.getRandomWeight(random);
                for (var entry : selection.getMinerals()) {
                    weight -= entry.getValue();
                    if (weight < 0) {
                        info.mineral = entry.getKey();
                        break;
                    }
                }
            }
        }
        ExcavatorHandler.mineralCache.put(pos, info);
        IESaveData.setDirty(pos.dimension);
        return info;
    }

    /**
     * IE replaces the chance array when recalculating a mix. Only the owner reads that mix.
     */
    public static OreTable outputs(MineralMix mix) {
        var cached = current.distributions.get(mix);
        if (cached != null && cached.source == mix.recalculatedChances) return cached.table;
        var table = new OreTable(mix);
        current.distributions.put(mix, new Distribution(mix.recalculatedChances, table));
        return table;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        for (String dimension : tag.getKeySet()) seeds.put(Integer.parseInt(dimension), tag.getLong(dimension));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        for (var entry : seeds.int2LongEntrySet())
            tag.setLong(Integer.toString(entry.getIntKey()), entry.getLongValue());
        return tag;
    }

    private record Distribution(float[] source, OreTable table) {
    }

    public static final class OreTable {
        private final float[] chances;
        private final GenericStack[] ores;
        private final AEItemKey[] raw;

        private OreTable(MineralMix mix) {
            chances = mix.recalculatedChances.clone();
            ores = new GenericStack[chances.length];
            raw = new AEItemKey[chances.length];
            for (int i = 0; i < chances.length; i++) {
                var original = mix.oreOutput.get(i);
                if (original.isEmpty()) continue;
                var drop = OreHandler.drop(original.getItem(), original.getMetadata());
                var stack = drop == null ? original : drop.ore();
                ores[i] = new GenericStack(AEItemKey.of(stack), stack.getCount());
                if (drop != null) raw[i] = AEItemKey.of(drop.raw());
            }
        }

        public @Nullable GenericStack roll(Random random, boolean rawOre, long multiplier) {
            // Match MineralMix.getRandomOre, including float rounding and draws with no output.
            float value = random.nextFloat();
            for (int i = 0; i < chances.length; i++) {
                value -= chances[i];
                if (!(value < 0)) continue;
                if (rawOre && raw[i] != null)
                    return new GenericStack(raw[i], Math.max(random.nextInt(6), 1) * multiplier);
                var ore = ores[i];
                return ore == null ? null : new GenericStack(ore.what(), ore.amount() * multiplier);
            }
            return null;
        }
    }
}
