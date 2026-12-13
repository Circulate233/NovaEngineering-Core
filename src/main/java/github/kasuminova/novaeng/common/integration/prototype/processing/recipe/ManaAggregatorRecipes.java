package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.EnergyRequirementPatch;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ManaAggregatorMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ManaAggregatorRecipes {
    private static final ResourceLocation RESOURCES = id("bot_crafter/resources");
    private static final ResourceLocation ENERGY = id("bot_crafter/energy");
    private static final ResourceLocation HATCH_MODIFIER = id("bot_crafter/energy_hatch_modifier");

    private ManaAggregatorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(8);

        var shadow = recipe("shadow_ingot", 20, 2_560, 5_000);
        shadow.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.nightmareFuel, 0, 3));
        shadow.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.gildedmashedpotato, 0, 1));
        shadow.addInput(RESOURCES, item(ModItems.manaResource, 7, 1));
        shadow.addInput(RESOURCES, item(ModBlocks.livingrock, 0, 1));
        shadow.addOutput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 5, 1));
        recipes.add(shadow.build());

        var orichalcos = recipe("orichalcos", 200, 12_800, 150_000);
        orichalcos.addInput(RESOURCES, item(ModItems.manaResource, 14, 2));
        orichalcos.addInput(RESOURCES, item(ModItems.manaResource, 5, 4));
        orichalcos.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 3, 1));
        orichalcos.addOutput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 1, 1));
        recipes.add(orichalcos.build());

        var potato = recipe("gilded_mashed_potato", 5, 2_560, 5_000);
        potato.addInput(RESOURCES, item(Items.POTATO, 0, 1));
        potato.addInput(RESOURCES, item(ModBlocks.livingrock, 0, 1));
        potato.addOutput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.gildedmashedpotato, 0, 1));
        recipes.add(potato.build());

        var photon = recipe("photon_ingot", 20, 2_560, 5_000);
        photon.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 0, 3));
        photon.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.gildedmashedpotato, 0, 1));
        photon.addInput(RESOURCES, item(ModItems.manaResource, 7, 1));
        photon.addInput(RESOURCES, item(ModBlocks.livingrock, 0, 1));
        photon.addOutput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 8, 1));
        recipes.add(photon.build());

        var spirit = recipe("spirit_fragment", 5, 2_560, 5_000);
        spirit.addInput(RESOURCES, item(Items.COAL, 0, 1));
        spirit.addOutput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 0, 1));
        recipes.add(spirit.build());

        var terrasteel = recipe("terrasteel", 200, 2_560, 500_000);
        terrasteel.addInput(RESOURCES, item(ModItems.manaResource, 0, 1));
        terrasteel.addInput(RESOURCES, item(ModItems.manaResource, 1, 1));
        terrasteel.addInput(RESOURCES, item(ModItems.manaResource, 2, 1));
        terrasteel.addOutput(RESOURCES, item(ModItems.manaResource, 4, 1));
        recipes.add(terrasteel.build());

        var crystal = recipe("green_crystal", 300, 0, 1_000_000);
        ore(crystal, RESOURCES, "gemCrystalPurple", 1);
        crystal.addOutput(RESOURCES, RegistryPackItems.CRYSTALGREEN.genericStack(1));
        crystal.parallelismSelection(RecipeParallelismSelection.fixed(1));
        recipes.add(crystal.build());

        var magicBreaking = recipe("magic_breaking", 1_200, 5_000_000, 10_000_000);
        magicBreaking.addInput(RESOURCES, RegistryPackItems.CXYUNSHI.genericStack(1));
        magicBreaking.addInput(RESOURCES, RegistryExtended.MEDAL_RADIANT.genericStack(1));
        magicBreaking.addOutput(RESOURCES, RegistryExtended.MAGIC_BREAKING_STONE.genericStack(1));
        recipes.add(magicBreaking.build());

        register(event, new DefaultRecipePool(ManaAggregatorMachine.POOL_ID, ManaAggregatorMachine.TITLE, recipes));
    }

    private static RecipeBuilder recipe(String name, int duration, long energyPerTick, long manaCost) {
        var builder = new RecipeBuilder(id("bot_crafter/" + name), duration);
        builder.addInput(RESOURCES, mana(manaCost));
        RecipeRequirement<EnergyRequirement> energy = null;
        if (energyPerTick > 0) {
            energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, energyPerTick, 0, 0, false));
            builder.addRequirement(energy);
        }
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(HATCH_MODIFIER,
            new SelectiveRequirement(ObjectLists.singleton(presence("bot_crafter/energy_hatch_trigger")),
                ObjectLists.singleton(hatchModifier(energy, energyPerTick)))));
        return builder;
    }

    private static SelectiveModifierDescriptor hatchModifier(RecipeRequirement<EnergyRequirement> energy, long energyPerTick) {
        return new SelectiveModifierDescriptor(HATCH_MODIFIER, CallbackThread.ASYNC, context -> {
            int tier = ManaAggregatorMachine.energyHatchTier(context.machine());
            int energyMultiplier = switch (tier) {
                case 3 -> 2;
                case 4 -> 5;
                case 5 -> 10;
                default -> 0;
            };
            if (energyMultiplier == 0) return;
            double speed = switch (tier) {
                case 3 -> 1.25;
                case 4 -> 2;
                default -> 4;
            };
            context.mulProcessSpeed("bot_crafter_energy_hatch", speed);
            if (energy != null) {
                context.putRequirementOverlay(energy, "bot_crafter_energy_hatch", RecipeOverlayTypes.ENERGY_RATES,
                    new EnergyRequirementPatch(energyPerTick * energyMultiplier, -1, -1));
            }
        });
    }
}
