package github.kasuminova.novaeng.common.item.content;

import WayofTime.bloodmagic.util.helper.NetworkHelper;
import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Baubles formerly implemented as ContentTweaker callbacks.
 */
public final class PackBaubleItem extends PackMaterialItem implements IBauble {
    private static final String PLAYER_PERSISTED = "PlayerPersisted";
    private static final String LAST_ORB_FILL = "NovaInfinityOrbFill";
    private static final String LAST_TOTEM_CHARGE = "NovaUndyingTotemCharge";
    private static final String ORB_TOOLTIP = "new.item.level_infinity_orb.";
    private static final String TOTEM_TOOLTIP = "new.pack_materials.infinity_undying_totem.";

    private final String name;
    private final BaubleType type;

    public PackBaubleItem(String name, BaubleType type, boolean glowing) {
        super(1, EnumRarity.EPIC, glowing);
        this.name = name;
        this.type = type;
    }

    private static void tickInfinityOrb(NBTTagCompound bauble, EntityPlayer player) {
        if (!player.getName().equals(bauble.getString("player"))) return;
        var data = player.getEntityData();
        var persisted = data.getCompoundTag(PLAYER_PERSISTED);
        long time = clock(player);
        if (persisted.hasKey(LAST_ORB_FILL) && time - persisted.getLong(LAST_ORB_FILL) < 2000L) return;
        NetworkHelper.getSoulNetwork(player).setCurrentEssence(2_000_000_000);
        persisted.setLong(LAST_ORB_FILL, time);
        data.setTag(PLAYER_PERSISTED, persisted);
    }

    private static void tickUndyingTotem(NBTTagCompound bauble, EntityPlayer player) {
        if (!player.getName().equals(bauble.getString("player"))) return;
        int charges = bauble.hasKey("immortal") ? bauble.getInteger("immortal") : 10;
        if (!bauble.hasKey("immortal")) bauble.setInteger("immortal", charges);
        if (charges >= 10) return;
        var data = player.getEntityData();
        var persisted = data.getCompoundTag(PLAYER_PERSISTED);
        long time = clock(player);
        if (persisted.hasKey(LAST_TOTEM_CHARGE)) {
            if (time - persisted.getLong(LAST_TOTEM_CHARGE) < 1200L) return;
            bauble.setInteger("immortal", charges + 1);
        }
        persisted.setLong(LAST_TOTEM_CHARGE, time);
        data.setTag(PLAYER_PERSISTED, persisted);
    }

    private static long clock(EntityPlayer player) {
        var overworld = DimensionManager.getWorld(0);
        return (overworld == null ? player.world : overworld).getTotalWorldTime();
    }

    public static boolean preventDeath(EntityPlayer player, ItemStack stack) {
        var tag = stack.getTagCompound();
        if (tag == null || tag.getInteger("immortal") <= 0 || !player.getName().equals(tag.getString("player"))) {
            return false;
        }
        tag.setInteger("immortal", tag.getInteger("immortal") - 1);
        var data = player.getEntityData();
        var persisted = data.getCompoundTag(PLAYER_PERSISTED);
        persisted.setLong(LAST_TOTEM_CHARGE, clock(player));
        data.setTag(PLAYER_PERSISTED, persisted);
        player.setHealth(player.getMaxHealth());
        player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 1800, 10, false, false));
        player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 1800, 10, false, false));
        player.sendStatusMessage(new TextComponentTranslation(TOTEM_TOOLTIP + "tooltip6"), true);
        boolean affectsPlayers = tag.getByte("mode") == 0;
        var damage = DamageSource.causePlayerDamage(player);
        for (var entity : player.world.getEntitiesWithinAABB(EntityLivingBase.class, player.getEntityBoundingBox().grow(5))) {
            if (entity != player && entity.isEntityAlive() && (affectsPlayers || !(entity instanceof EntityPlayer))) {
                entity.attackEntityFrom(damage, 10_000);
            }
        }
        return true;
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return type;
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase wearer) {
        if (!(wearer instanceof EntityPlayer player) || player.world.isRemote) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        if ("level_infinity_orb".equals(name)) {
            if (!tag.hasKey("player")) tag.setString("player", player.getName());
            return;
        }
        if (!"infinity_undying_totem".equals(name)) return;

        if (!tag.hasKey("player")) {
            tag.setString("player", player.getName());
        } else if (!player.getName().equals(tag.getString("player"))) {
            player.setHealth(0.0F);
            player.sendMessage(new TextComponentTranslation("text.novaeng_core.totem.thief"));
        }
        if (!tag.hasKey("mode")) tag.setByte("mode", (byte) 0);
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase wearer) {
        if (!(wearer instanceof EntityPlayer player) || player.world.isRemote) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return;
        if ("level_infinity_orb".equals(name)) {
            tickInfinityOrb(tag, player);
        } else if ("infinity_undying_totem".equals(name)) {
            tickUndyingTotem(tag, player);
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        var stack = player.getHeldItem(hand);
        if (!"infinity_undying_totem".equals(name) || hand != EnumHand.MAIN_HAND
            || !player.isSneaking() || player instanceof FakePlayer) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        if (!world.isRemote) {
            var tag = stack.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }
            byte mode = (byte) (tag.getByte("mode") == 0 ? 1 : 0);
            tag.setByte("mode", mode);
            player.sendStatusMessage(new TextComponentTranslation(TOTEM_TOOLTIP + (mode == 0 ? "tooltip8" : "tooltip7")), true);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> lines, ITooltipFlag flag) {
        var tag = stack.getTagCompound();
        var owner = tag == null ? "" : tag.getString("player");
        if ("level_infinity_orb".equals(name)) {
            for (int i = 0; i < 3; i++) lines.add(I18n.format(ORB_TOOLTIP + i));
            lines.add(I18n.format(ORB_TOOLTIP + "4") + (owner.isEmpty() ? I18n.format(ORB_TOOLTIP + "3") : owner));
        } else if ("infinity_undying_totem".equals(name)) {
            lines.add(owner.isEmpty() ? I18n.format(TOTEM_TOOLTIP + "advanced_tooltip3")
                : I18n.format(TOTEM_TOOLTIP + "advanced_tooltip4", owner));
            if (tag != null && tag.hasKey("immortal")) {
                lines.add(I18n.format(TOTEM_TOOLTIP + "advanced_tooltip1", tag.getInteger("immortal")));
            } else {
                lines.add(I18n.format(TOTEM_TOOLTIP + "advanced_tooltip2"));
            }
            for (int i = 1; i <= 5; i++) lines.add(I18n.format(TOTEM_TOOLTIP + "tooltip" + i));
        }
    }
}
