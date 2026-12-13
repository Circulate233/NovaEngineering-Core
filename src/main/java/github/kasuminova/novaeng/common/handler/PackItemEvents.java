package github.kasuminova.novaeng.common.handler;

import baubles.api.BaublesApi;
import github.kasuminova.novaeng.common.item.content.PackBaubleItem;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PackItemEvents {
    private static final ResourceLocation REWARD_BAG = new ResourceLocation("extrabotany", "rewardbag");

    private PackItemEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void undyingTotem(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer player) || player.world.isRemote) return;
        int slot = BaublesApi.isBaubleEquipped(player, RegistryPackItems.INFINITY_UNDYING_TOTEM.item());
        if (slot >= 0 && PackBaubleItem.preventDeath(player, BaublesApi.getBaublesHandler(player).getStackInSlot(slot))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void coreMaterialDrops(LivingDropsEvent event) {
        var entity = event.getEntityLiving();
        if (entity.world.isRemote) return;
        var id = EntityList.getKey(entity);
        if (id == null) return;
        var random = entity.getRNG();
        int count = switch (id.toString()) {
            case "draconicevolution:chaosguardian" -> 32 + random.nextInt(32);
            case "extrabotany:voidherrscher" -> 2 + random.nextInt(6);
            case "minecraft:wither" -> random.nextInt(9) > 6 ? 1 : 0;
            default -> 0;
        };
        if (count == 0) return;
        var stack = new ItemStack(RegistryPackItems.HXS.item(), count);
        event.getDrops().add(new EntityItem(entity.world, entity.posX, entity.posY, entity.posZ, stack));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rewardBagBonus(PlayerInteractEvent.RightClickItem event) {
        var stack = event.getItemStack();
        var player = event.getEntityPlayer();
        if (player.world.isRemote || !REWARD_BAG.equals(stack.getItem().getRegistryName())) return;
        int type = stack.getMetadata();
        if (type > 1) return;
        int roll = player.getRNG().nextInt(99);
        var reward = switch (type) {
            case 0 -> roll < 3 ? RegistryPackItems.IRIDESCENCE.item() : null;
            case 1 -> roll < 2 ? RegistryPackItems.GUILT.item() : roll > 94 ? RegistryPackItems.UNIVERSE.item() : null;
            default -> null;
        };
        if (reward != null) {
            var bonus = new ItemStack(reward, type == 0 ? 6 : 1);
            player.inventory.placeItemBackInInventory(player.world, bonus);
        }
    }
}
