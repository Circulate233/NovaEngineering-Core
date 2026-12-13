package github.kasuminova.novaeng.common.integration.recipes;

import WayofTime.bloodmagic.api.impl.BloodMagicAPI;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.brandon3055.draconicevolution.api.fusioncrafting.FusionRecipeAPI;
import com.brandon3055.draconicevolution.api.fusioncrafting.SimpleFusionRecipe;
import com.sosnitzka.taiga.Items;
import com.windanesz.ancientspellcraft.registry.ASItems;
import github.kasuminova.novaeng.common.util.LocalizedItemText;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import morph.avaritia.init.ModItems;
import nc.recipe.NCRecipes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Optional;
import thelm.packagedastral.item.ItemConstellationFocus;
import vazkii.botania.api.BotaniaAPI;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.tag;

public final class StarSoulProgression {
    private static final String INFUSION_HINT = "text.novaeng_core.soul.infusion";

    private StarSoulProgression() {
    }

    public static void register() {
        var perpetual = soul(2);
        if (Loader.isModLoaded("packagedastral")) registerImperishable(perpetual);

        var gem = perk(2, "text.novaeng_core.soul.gem.name", "text.novaeng_core.soul.gem.0", "text.novaeng_core.soul.gem.1");
        var shard = display(stack(ASItems.astral_diamond_shard), "text.novaeng_core.soul.shard.name",
            "text.novaeng_core.soul.shard.0");
        var crystal = display(stack(AdvancedRocketryBlocks.blockCrystal), "text.novaeng_core.soul.crystal.name",
            "text.novaeng_core.soul.crystal.0");
        var bubble = display(stack(BlocksAS.gemCrystals, 4), "text.novaeng_core.soul.bubble.name",
            "text.novaeng_core.soul.bubble.0", "text.novaeng_core.soul.bubble.1");
        var vigor = display(stack(BlocksAS.gemCrystals, 2), "text.novaeng_core.soul.vigor.name",
            "text.novaeng_core.soul.vigor.0", "text.novaeng_core.soul.vigor.1");
        var star = stack(ItemsAS.shiftingStar);
        tag(star).setTag("astralsorcery", new NBTTagCompound());
        BotaniaAPI.registerManaInfusionRecipe(shard, star, 1_000_000);
        var inputs = new Object[16];
        inputs[0] = shard;
        int slot = 1;
        for (int rune = 0; rune < 16; rune++) {
            if (rune != 8) inputs[slot++] = stack(vazkii.botania.common.item.ModItems.rune, rune);
        }
        BotaniaAPI.registerRuneAltarRecipe(crystal, 1_000_000, inputs);
        var adamant = stack(Items.adamantIngot);
        NCRecipes.alloy_furnace.addRecipe(crystal, adamant, bubble, 10.0, 10.0);
        BloodMagicAPI.INSTANCE.getRecipeRegistrar().addBloodAltar(ingredient(bubble), vigor, 3, 100_000, 2000, 0);
        var core = stack(DEFeatures.awakenedCore);
        FusionRecipeAPI.addRecipe(new SimpleFusionRecipe(gem, vigor, 100_000_000L, 2, core, core));
        AstralPackRecipes.trait("perpetual_star_soul", perpetual, 6000, 200, null,
            null, null, null,
            null, gem, null,
            null, null, null);
    }

    @Optional.Method(modid = "packagedastral")
    private static void registerImperishable(ItemStack perpetual) {
        var focus = stack(ItemConstellationFocus.INSTANCE);
        var infinity = stack(ModItems.resource, 5);
        AstralPackRecipes.trait("imperishable_star_soul", soul(1), 6000, 200, "astralsorcery.constellation.horologium",
            infinity, focus, infinity,
            focus, perpetual, focus,
            infinity, focus, infinity);
    }

    public static ItemStack soul(int type) {
        var soul = type == 1
            ? perk(1, "text.novaeng_core.soul.imperishable.name", INFUSION_HINT, "text.novaeng_core.soul.reusable")
            : perk(2, "text.novaeng_core.soul.perpetual.name", INFUSION_HINT, "text.novaeng_core.soul.consumed");
        tag(soul).setInteger("NovaStarSoul", type == 1 ? 1 : 2);
        return soul;
    }

    public static ItemStack endlessWill() {
        var gem = display(stack(RegistrarBloodMagicItems.SOUL_GEM, 4), "text.novaeng_core.will.name",
            "text.novaeng_core.will.0", "text.novaeng_core.will.1",
            "text.novaeng_core.will.2", "text.novaeng_core.will.3");
        tag(gem).setDouble("souls", Double.MAX_VALUE);
        return gem;
    }

    static int soulType(ItemStack stack) {
        if (stack.getItem() != ItemsAS.perkGem) return 0;
        var tag = stack.getTagCompound();
        if (tag == null) return 0;
        int type = tag.getInteger("NovaStarSoul");
        return type >= 1 && type <= 2 && type == stack.getMetadata() ? type : 0;
    }

    static ItemStack display(ItemStack stack, String name, String... lines) {
        var display = stack.getOrCreateSubCompound("display");
        LocalizedItemText.name(display, name);
        LocalizedItemText.lore(display, lines);
        return stack;
    }

    private static ItemStack perk(int type, String name, String... lore) {
        var stack = display(stack(ItemsAS.perkGem, type), name, lore);
        var modifier = new NBTTagCompound();
        modifier.setInteger("mode", 1);
        modifier.setFloat("baseValue", 0);
        modifier.setLong("mId", type == 1 ? 5742L : 99629L);
        modifier.setLong("idMost", type == 1 ? -8753875956501492003L : 3289292649233599360L);
        modifier.setLong("idLeast", type == 1 ? -6945354675646213299L : -8940154039009252938L);
        modifier.setString("type", type == 1 ? "astralsorcery.liferecovery" : "astralsorcery.meleeattackdamage");
        var modifiers = new NBTTagList();
        modifiers.appendTag(modifier);
        stack.getOrCreateSubCompound("astralsorcery").setTag("modifiers", modifiers);
        tag(stack).setInteger("HideFlags", 63);
        return stack;
    }
}
