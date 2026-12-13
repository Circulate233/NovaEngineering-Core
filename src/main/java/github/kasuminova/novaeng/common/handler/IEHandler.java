package github.kasuminova.novaeng.common.handler;

import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import flaxbeard.immersivepetroleum.api.crafting.PumpjackHandler;
import glodblock.com.github.items.Scanner;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class IEHandler {
    public static final IEHandler INSTANCE = new IEHandler();

    private static final String[] MESSAGE_KEYS = {
        "new.orevisualdetector.advanced.tooltips1",
        "new.orevisualdetector.advanced.tooltips2",
        "new.orevisualdetector.advanced.tooltips3",
        "new.orevisualdetector.advanced.tooltips0"
    };

    public static void giveCoresample(World world, EntityPlayer player, ItemStack item, boolean report) {
        int x = player.chunkCoordX;
        int z = player.chunkCoordZ;
        var info = ExcavatorHandler.getMineralWorldInfo(world, x, z);
        if (report) sendMineralInfo(player, info);
        var sample = new TileEntitySampleDrill().createCoreSample(world, x, z, info);
        if (Loader.isModLoaded("immersivepetroleum")) addOilInfo(world, x, z, sample);
        player.inventory.placeItemBackInInventory(world, sample);
        player.getCooldownTracker().setCooldown(item.getItem(), 20);
    }

    @Optional.Method(modid = "immersivepetroleum")
    private static void addOilInfo(World world, int x, int z, ItemStack sample) {
        var oil = PumpjackHandler.getOilWorldInfo(world, x, z);
        if (oil == null || oil.getType() == null) return;
        var tag = sample.getTagCompound();
        tag.setString("resType", oil.getType().name);
        tag.setInteger("oil", oil.current);
    }

    private static void sendMineralInfo(EntityPlayer player, ExcavatorHandler.MineralWorldInfo info) {
        player.sendMessage(new TextComponentTranslation(
            "chat.immersiveengineering.command.mineral.get",
            TextFormatting.GOLD + (info.mineral != null ? info.mineral.name : "null") + TextFormatting.RESET,
            TextFormatting.GOLD + (info.mineralOverride != null ? info.mineralOverride.name : "null") + TextFormatting.RESET,
            TextFormatting.GOLD + "" + info.depletion + TextFormatting.RESET
        ));
    }

    @SubscribeEvent
    @Optional.Method(modid = "orevisualdetector")
    public void onPlayerRightClickItem(PlayerInteractEvent.RightClickItem event) {
        var player = event.getEntityPlayer();
        if (event.getHand() != EnumHand.MAIN_HAND || event.getWorld().isRemote || player instanceof FakePlayer) return;
        var item = event.getItemStack();
        if (!(item.getItem() instanceof Scanner scanner)) return;
        int mode = scanner.getMode(item);
        if (player.isSneaking()) {
            item.getTagCompound().setByte("mode", (byte) ((mode + 1) % MESSAGE_KEYS.length));
            player.sendMessage(new TextComponentTranslation("new.orevisualdetector.scan",
                new TextComponentTranslation(MESSAGE_KEYS[mode])));
            event.setCanceled(true);
        } else if (mode == 3) {
            giveCoresample(event.getWorld(), player, item, false);
            event.setCanceled(true);
        }
    }
}
