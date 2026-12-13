package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEItems;
import cofh.thermalfoundation.init.TFItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.EnergyRequirementPatch;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import de.ellpeck.actuallyadditions.mod.blocks.InitBlocks;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.IonGeneratorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class IonGeneratorRecipes {
    private static final ResourceLocation RESOURCES = id("ion_generator/resources");
    private static final ResourceLocation ENERGY = id("ion_generator/energy");

    private IonGeneratorRecipes() {
    }

    private static ObjectArrayList<Spec> specs() {
        boolean solar = Loader.isModLoaded("super_solar_panels");
        return ObjectArrayList.of(
            new Spec("charcoal", null, ProcessingSupport.item(Items.COAL, 0, 1), 50_000),
            new Spec("enderpearl", null, ProcessingSupport.item(Items.ENDER_EYE, 0, 1), 100_000),
            new Spec("ingotTin", null, ProcessingSupport.item(TFItems.itemMaterial, 130, 1), 500_000),
            new Spec("woolYellow", null, ProcessingSupport.item(Blocks.GLOWSTONE, 0, 1), 500_000),
            new Spec("gemQuartz", null, ProcessingSupport.item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 1), 500_000),
            new Spec("ingotSteel", null, ProcessingSupport.item(ItemCraftingManager.titanium_ingot, 0, 1), 500_000),
            new Spec("woolRed", null, ProcessingSupport.item(Blocks.REDSTONE_BLOCK, 0, 1), 600_000),
            new Spec("woolBlue", null, ProcessingSupport.item(Blocks.LAPIS_BLOCK, 0, 1), 700_000),
            new Spec("ingotCopper", null, ProcessingSupport.item(TFItems.itemMaterial, 133, 1), 750_000),
            new Spec(null, ProcessingSupport.item(ItemName.crafting.getInstance(), 19, 1), ProcessingSupport.item(Items.DIAMOND, 0, 1), 1_000_000),
            new Spec("dustBlaze", null, ProcessingSupport.item(TFItems.itemMaterial, 1024, 1), 1_500_000),
            new Spec("dustObsidian", null, ProcessingSupport.item(TFItems.itemMaterial, 1027, 1), 1_750_000),
            solar ? new Spec("dustGlowstone", null, ProcessingSupport.item("super_solar_panels:crafting", 2, 1), 2_000_000) : null,
            new Spec("ingotGold", null, ProcessingSupport.item(TFItems.itemMaterial, 134, 1), 2_000_000),
            new Spec(null, ProcessingSupport.item(Items.SNOWBALL, 0, 1), ProcessingSupport.item(TFItems.itemMaterial, 1025, 1), 2_000_000),
            new Spec("coal", null, ProcessingSupport.item(ItemName.crafting.getInstance(), 19, 1), 9_000_000),
            solar ? new Spec(null, ProcessingSupport.item(Blocks.GLOWSTONE, 0, 1), ProcessingSupport.item("super_solar_panels:crafting", 1, 1), 18_000_000) : null,
            new Spec("ingotIron", null, ProcessingSupport.item(ItemName.misc_resource.getInstance(), 1, 1), 25_000_000),
            solar ? new Spec(null, ProcessingSupport.item("super_solar_panels:crafting", 0, 1), ProcessingSupport.item("super_solar_panels:crafting", 52, 1), 75_000_000) : null,
            new Spec(null, ProcessingSupport.item(Items.SKULL, 1, 1), ProcessingSupport.item(Items.NETHER_STAR, 0, 1), 350_000_000),
            new Spec(null, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(1), ProcessingSupport.item(morph.avaritia.init.ModItems.endest_pearl, 0, 1), 400_000_000),
            new Spec(null, ProcessingSupport.item(Items.SKULL, 0, 1), ProcessingSupport.item(Items.SKULL, 1, 1), 1_250_000_000L),
            new Spec("dirt", null, ProcessingSupport.item(Blocks.CLAY, 0, 1), 10_000),
            new Spec(null, ProcessingSupport.item(Blocks.NETHERRACK, 0, 1), ProcessingSupport.item(Items.GUNPOWDER, 0, 2), 10_000),
            new Spec("blockRedstone", null, ProcessingSupport.item(InitBlocks.blockCrystal, 0, 1), 40_000),
            new Spec("blockLapis", null, ProcessingSupport.item(InitBlocks.blockCrystal, 1, 1), 40_000),
            new Spec("blockDiamond", null, ProcessingSupport.item(InitBlocks.blockCrystal, 2, 1), 60_000),
            new Spec("blockCoal", null, ProcessingSupport.item(InitBlocks.blockCrystal, 3, 1), 60_000),
            new Spec("blockEmerald", null, ProcessingSupport.item(InitBlocks.blockCrystal, 4, 1), 100_000),
            new Spec("blockIron", null, ProcessingSupport.item(InitBlocks.blockCrystal, 5, 1), 80_000),
            new Spec(null, ProcessingSupport.item(InitBlocks.blockCrystal, 0, 1), ProcessingSupport.item(InitBlocks.blockCrystalEmpowered, 0, 1), 400_000_000),
            new Spec(null, ProcessingSupport.item(InitBlocks.blockCrystal, 1, 1), ProcessingSupport.item(InitBlocks.blockCrystalEmpowered, 1, 1), 400_000_000),
            new Spec(null, ProcessingSupport.item(InitBlocks.blockCrystal, 2, 1), ProcessingSupport.item(InitBlocks.blockCrystalEmpowered, 2, 1), 600_000_000),
            new Spec(null, ProcessingSupport.item(InitBlocks.blockCrystal, 3, 1), ProcessingSupport.item(InitBlocks.blockCrystalEmpowered, 3, 1), 600_000_000),
            new Spec(null, ProcessingSupport.item(InitBlocks.blockCrystal, 4, 1), ProcessingSupport.item(InitBlocks.blockCrystalEmpowered, 4, 1), 1_000_000_000),
            new Spec(null, ProcessingSupport.item(InitBlocks.blockCrystal, 5, 1), ProcessingSupport.item(InitBlocks.blockCrystalEmpowered, 5, 1), 800_000_000),
            new Spec(null, ProcessingSupport.item(ModItems.manaResource, 4, 1), ProcessingSupport.item(ItemCraftingManager.nano_living_metal, 0, 1), 2_000_000));
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var specs = specs();
        var recipes = new ObjectArrayList<MachineRecipe>(specs.size());
        for (int index = 0; index < specs.size(); index++) {
            Spec spec = specs.get(index);
            if (spec == null) continue;
            String name = "ion_generator_recipe_" + (index + 1);
            var builder = new RecipeBuilder(id("ion_generator/" + name), 5)
                .energy(ENERGY, 0, spec.energyTotal() / 5, 0, 0);
            if (spec.oreInput() != null) {
                ProcessingSupport.ore(builder, RESOURCES, spec.oreInput(), 1);
            } else {
                builder.addInput(RESOURCES, spec.input());
            }
            builder.addOutput(RESOURCES, spec.output());
            @SuppressWarnings("unchecked")
            var energy = (RecipeRequirement<EnergyRequirement>) builder.requirement(ENERGY);
            var modifiers = new ObjectArrayList<SelectiveModifierDescriptor>(2);
            modifiers.add(energyHatchModifier(name, energy, IonGeneratorMachine.LARGE_ENERGY_HATCH, 1.0 / 0.6, 3));
            modifiers.add(energyHatchModifier(name, energy, IonGeneratorMachine.SUPER_ENERGY_HATCH, 5, 5));
            builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(
                id("ion_generator/" + name + "/energy_hatch_modifiers"),
                new SelectiveRequirement(ObjectLists.singleton(presence("ion_generator/" + name + "/modifier_trigger")),
                    modifiers)));
            var recipe = builder.build();
            float computation = Math.max((float) spec.energyTotal() / 10_000_000.0F, 0.5F);
            compute(event, recipe, computation);
            recipes.add(recipe);
        }
        register(event, new DefaultRecipePool(IonGeneratorMachine.POOL_ID,
            "tile.novaeng_core.ion_generator.name", recipes));
    }

    private static SelectiveModifierDescriptor energyHatchModifier(String recipe,
                                                                   RecipeRequirement<EnergyRequirement> energy,
                                                                   int tier, double speed, double energyFactor) {
        return new SelectiveModifierDescriptor(id("ion_generator/" + recipe + "/energy_tier_" + tier), CallbackThread.ASYNC, context -> {
            if (IonGeneratorMachine.modifierTier(context.machine()) != tier) return;
            context.mulProcessSpeed("ion_generator_energy_tier_" + tier, speed);
            var current = RecipeOverlays.getOrCreate(context.process()).resolve(energy).payload();
            context.putRequirementOverlay(energy, "ion_generator/" + recipe + "/energy_tier_" + tier,
                RecipeOverlayTypes.ENERGY_RATES,
                new EnergyRequirementPatch(Math.round(current.inputPerTick() * energyFactor), -1, -1));
        });
    }

    private record Spec(String oreInput, GenericStack input, GenericStack output, long energyTotal) {
    }
}
