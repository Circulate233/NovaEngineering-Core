package github.kasuminova.novaeng.common.handler;

import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.common.IESaveData;
import github.kasuminova.novaeng.common.item.ItemRawOre;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import xy177.farmersfuturedelight.common.registry.FFDBlocks;
import xy177.farmersfuturedelight.common.registry.FFDDeepslateOreCompat;

import javax.annotation.Nullable;
import java.util.List;

public class OreHandler {

    public static final OreHandler INSTANCE = new OreHandler();
    private static final Object2ReferenceOpenHashMap<String, Item> VEINS = new Object2ReferenceOpenHashMap<>();
    private static final Reference2ObjectOpenHashMap<Item, Int2ObjectOpenHashMap<OreDrop>> DROPS = new Reference2ObjectOpenHashMap<>();

    private OreHandler() {
    }

    public static @Nullable OreDrop drop(Item item, int metadata) {
        var variants = DROPS.get(item);
        return variants == null ? null : variants.get(metadata);
    }

    public static void registerOreVein(String name, Item item) {
        VEINS.put(name, item);
    }

    /**
     * Applies an ore-vein item directly through Immersive Engineering's mineral API.
     */
    public static boolean setOreVein(World world, BlockPos pos, String name) {
        if (world.isRemote) return false;

        ExcavatorHandler.MineralMix selected = null;
        for (ExcavatorHandler.MineralMix mineral : ExcavatorHandler.mineralList.keySet()) {
            if (mineral.name.equalsIgnoreCase(name)) {
                selected = mineral;
                break;
            }
        }
        if (selected == null) return false;

        ExcavatorHandler.MineralWorldInfo info = ExcavatorHandler.getMineralWorldInfo(
            world,
            pos.getX() >> 4,
            pos.getZ() >> 4
        );
        info.mineralOverride = selected;
        info.depletion = 0;
        IESaveData.setDirty(world.provider.getDimension());
        return true;
    }

    public static ItemStack oreVeinStack(String name) {
        var item = VEINS.get(name);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static void registerDrops() {
        var materials = new Object2ReferenceOpenHashMap<String, OreDrop>();
        for (var raw : ItemRawOre.getRawOres()) {
            var name = raw.getOreOD();
            var ores = OreDictionary.getOres(name, false);
            if (ores.isEmpty()) continue;
            var drop = new OreDrop(raw, OreDictHelper.getPriorityItemFromOreDict(name, ores));
            materials.put(raw.getName(), drop);
            for (var ore : ores) {
                DROPS.computeIfAbsent(ore.getItem(), _ -> new Int2ObjectOpenHashMap<>()).put(ore.getMetadata(), drop);
            }
        }
        // OOI can already have replaced the dictionary stacks. Harvest events still carry the original block.
        registerVariant(materials, FFDBlocks.DEEPSLATE_COAL_ORE, "coal");
        registerVariant(materials, FFDBlocks.DEEPSLATE_IRON_ORE, "iron");
        registerVariant(materials, FFDBlocks.DEEPSLATE_GOLD_ORE, "gold");
        registerVariant(materials, FFDBlocks.DEEPSLATE_DIAMOND_ORE, "diamond");
        registerVariant(materials, FFDBlocks.DEEPSLATE_EMERALD_ORE, "emerald");
        registerVariant(materials, FFDBlocks.DEEPSLATE_LAPIS_ORE, "lapis");
        registerVariant(materials, FFDBlocks.DEEPSLATE_REDSTONE_ORE, "redstone");
        registerVariant(materials, FFDBlocks.DEEPSLATE_COPPER_ORE, "copper");
        registerVariant(materials, FFDBlocks.COPPER_ORE, "copper");
        registerVariant(materials, FFDBlocks.NETHER_GOLD_ORE, "gold");
        for (var block : FFDDeepslateOreCompat.blocks()) {
            registerVariant(materials, block, "quartzblack".equals(block.material()) ? "quartz_black" : block.material());
        }
    }

    private static void registerVariant(Object2ReferenceOpenHashMap<String, OreDrop> materials, Block block, String material) {
        var drop = materials.get(material);
        if (drop == null) return;
        var item = Item.getItemFromBlock(block);
        if (item == Items.AIR) return;
        var variants = DROPS.computeIfAbsent(item, _ -> new Int2ObjectOpenHashMap<>());
        variants.put(0, drop);
        if (block == FFDBlocks.DEEPSLATE_REDSTONE_ORE) variants.put(1, drop);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHarvestDropsEvent(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote) return;
        var state = event.getState();
        var block = state.getBlock();
        var drop = block == Blocks.LIT_REDSTONE_ORE
            ? drop(Item.getItemFromBlock(Blocks.REDSTONE_ORE), 0)
            : drop(Item.getItemFromBlock(block), block.getMetaFromState(state));
        if (drop == null) return;

        var drops = event.getDrops();
        drops.clear();
        if (event.isSilkTouching()) {
            var ore = drop.ore().copy();
            ore.setCount(1);
            drops.add(ore);
        } else {
            int count = Math.max(event.getWorld().rand.nextInt(event.getFortuneLevel() + 2), 1);
            drops.add(new ItemStack(drop.raw(), count));
        }
    }

    public record OreDrop(ItemRawOre raw, ItemStack ore) {
    }

    public static final class OreDictHelper {
        private OreDictHelper() {
        }

        public static ItemStack getPriorityItemFromOreDict(String oreName) {
            return getPriorityItemFromOreDict(oreName, OreDictionary.getOres(oreName, false));
        }

        public static ItemStack getPriorityItemFromOreDict(String oreName, List<ItemStack> entries) {
            if (entries.isEmpty()) return ItemStack.EMPTY;
            var selected = entries.getFirst();
            if (entries.size() == 1) return selected.copy();
            if ("dimensional_shard_ore".equals(oreName)) {
                var ore = selected.copy();
                ore.setItemDamage(0);
                return ore;
            }

            int best = Integer.MAX_VALUE;
            for (var stack : entries) {
                var id = stack.getItem().getRegistryName();
                int priority = switch (id.getNamespace()) {
                    case "minecraft" -> 0;
                    case "thermalfoundation" -> 1;
                    case "ic2" -> 2;
                    case "mekanism" -> 3;
                    case "immersiveengineering" -> 4;
                    case "farmers_future_delight" -> id.getPath().startsWith("deepslate_") ? 6 : 5;
                    default -> 5;
                };
                if (priority >= best) continue;
                selected = stack;
                best = priority;
                if (best == 0) break;
            }
            var result = selected.copy();
            if (result.getItemDamage() == OreDictionary.WILDCARD_VALUE) result.setItemDamage(0);
            return result;
        }
    }
}
