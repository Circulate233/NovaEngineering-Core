package github.kasuminova.novaeng.common.integration.recipes;

import ae2.api.util.AEColor;
import ae2.core.definitions.AEParts;
import ae2.core.definitions.ColoredItemDefinition;
import com.xinyihl.ymadditions.common.integration.crt.NetHubPowerUsage;
import de.ellpeck.actuallyadditions.mod.blocks.InitBlocks;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.item.crystal.CrystalProperties;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import hellfirepvp.astralsorcery.common.tile.network.TileCollectorCrystal;
import ic2.api.recipe.IPatternStorage;
import ic2.core.ref.BlockName;
import me.ramidzkh.mekae2.item.AMItems;
import morph.avaritia.init.ModBlocks;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import team.chisel.api.carving.CarvingUtils;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.tag;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PackWorldInteractions {
    private static final ResourceLocation RELAY = new ResourceLocation("packagedastral", "marked_relay");
    private static final ResourceLocation VOID_HERRSCHER = new ResourceLocation("extrabotany", "voidherrscher");

    private PackWorldInteractions() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.register(CollectorCrafting.class);
        registerCableGroups();
        NetHubPowerUsage.calcNetHubPowerUsage((from, to, fromDimension, toDimension) ->
            hubPower((BlockPos) from.getInternal(), (BlockPos) to.getInternal(), fromDimension != toDimension));
    }

    private static double hubPower(BlockPos from, BlockPos to, boolean crossDimension) {
        double distance = Math.min(200, Math.hypot((double) from.getX() - to.getX(), (double) from.getZ() - to.getZ()));
        if (!crossDimension && distance < 32) return Long.MAX_VALUE / 100.0;
        double usage = 200 + 200 * distance * Math.log1p(distance * distance * distance);
        return crossDimension ? 3 * usage : usage;
    }

    @SubscribeEvent
    public static void rightClick(PlayerInteractEvent.RightClickBlock event) {
        var world = event.getWorld();
        if (world.isRemote) return;
        var held = event.getItemStack();
        if (held.getItem() == Items.RECORD_11
            && world.getBlockState(event.getPos()).getBlock() == InitBlocks.blockAtomicReconstructor) {
            event.getEntityPlayer().sendStatusMessage(new TextComponentString("?"), false);
        } else if (event.getEntityPlayer().isSneaking()
            || held.getItem() != Item.getItemFromBlock(BlockName.te.getInstance()) || held.getMetadata() != 62
            || !copyPatterns(event)) {
            return;
        }
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static boolean copyPatterns(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getWorld().getTileEntity(event.getPos()) instanceof IPatternStorage storage)) return false;
        var patterns = new NBTTagList();
        for (var pattern : storage.getPatterns()) patterns.appendTag(pattern.writeToNBT(new NBTTagCompound()));
        tag(event.getItemStack()).setTag("patterns", patterns);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void removeDefeatedBoss(LivingDeathEvent event) {
        var entity = event.getEntityLiving();
        if (!entity.world.isRemote && VOID_HERRSCHER.equals(EntityList.getKey(entity))) entity.setDead();
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        if (!(event.getEntityPlayer() instanceof FakePlayer) && RELAY.equals(event.getState().getBlock().getRegistryName())) {
            event.setNewSpeed(1000);
        }
    }

    private static void registerCableGroups() {
        cableGroup("aeblxl", AEParts.GLASS_CABLE);
        cableGroup("aeznxl", AEParts.COVERED_CABLE);
        cableGroup("aezmxl", AEParts.SMART_CABLE);
        cableGroup("aebczmxl", AEParts.SMART_DENSE_CABLE);
        cableGroup("aebcxl", AEParts.COVERED_DENSE_CABLE);
        var chisel = CarvingUtils.getChiselRegistry();
        chisel.addGroup(CarvingUtils.getDefaultGroupFor("aep2p"));
        variation("aep2p", stack(AEParts.FE_P2P_TUNNEL.asItem()));
        variation("aep2p", stack(AEParts.IC2_P2P_TUNNEL.asItem()));
        variation("aep2p", stack(AEParts.ME_P2P_TUNNEL.asItem()));
        variation("aep2p", stack(AEParts.REDSTONE_P2P_TUNNEL.asItem()));
        variation("aep2p", stack(AEParts.ITEM_P2P_TUNNEL.asItem()));
        variation("aep2p", stack(AEParts.FLUID_P2P_TUNNEL.asItem()));
        variation("aep2p", stack(AEParts.LIGHT_P2P_TUNNEL.asItem()));
        variation("aep2p", AMItems.GAS_P2P_TUNNEL.stack());
    }

    private static void cableGroup(String name, ColoredItemDefinition<?> cables) {
        var chisel = CarvingUtils.getChiselRegistry();
        chisel.addGroup(CarvingUtils.getDefaultGroupFor(name));
        for (var color : AEColor.values()) variation(name, stack(cables.item(color)));
    }

    private static void variation(String group, ItemStack item) {
        CarvingUtils.getChiselRegistry().addVariation(group, CarvingUtils.variationFor(item, 0));
    }

    public static final class CollectorCrafting {
        private CollectorCrafting() {
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void convert(BlockEvent.PlaceEvent event) {
            var world = event.getWorld();
            if (world.isRemote) return;
            var placed = event.getPlacedBlock().getBlock();
            boolean altar = placed == ModBlocks.compressedCraftingTable;
            if (!altar && placed != BlocksAS.blockMarble) return;
            var pos = event.getPos();
            var below = pos.down();
            if (!(world.getTileEntity(below) instanceof TileCollectorCrystal crystal)) return;
            var properties = crystal.getCrystalProperties();
            int amount = altar ? 100 : 50;
            if (properties == null || properties.getPurity() != 100 || properties.getSize() < amount) return;
            if (altar) {
                if (!world.setBlockState(pos, BlocksAS.blockAltar.getDefaultState())) return;
            } else {
                if (!world.setBlockToAir(pos)) return;
                world.spawnEntity(new EntityItem(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    stack(ItemsAS.wand)));
            }
            if (properties.getSize() == amount) {
                world.setBlockToAir(below);
            } else {
                var reduced = new CrystalProperties(properties.getSize() - amount, properties.getPurity(),
                    properties.getCollectiveCapability(), properties.getFracturation(), properties.getSizeOverride());
                crystal.onPlace(crystal.getConstellation(), crystal.getTrait(), reduced, crystal.getPlayerReference(), crystal.getType());
            }
        }

    }
}
