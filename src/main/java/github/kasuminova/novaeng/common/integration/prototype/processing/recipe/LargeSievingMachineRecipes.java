package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import cofh.thermalfoundation.init.TFItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.requirement.CatalystRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveContext;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.LargeSievingMachineMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import nc.init.NCItems;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LargeSievingMachineRecipes {
    private static final ResourceLocation RESOURCES = id("large_sieving_machine/resources");
    private static final ResourceLocation ENERGY = id("large_sieving_machine/energy");
    private static final ResourceLocation DUST = id("large_sieving_machine/petrotheum");
    private static final ResourceLocation DUST_MODIFIER = id("large_sieving_machine/petrotheum_modifier");
    private static final ResourceLocation HATCH_BONUS = id("large_sieving_machine/energy_hatch_bonus");

    private LargeSievingMachineRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var dust = candidates("dustPetrotheum", 1);
        register(event, new DefaultRecipePool(LargeSievingMachineMachine.POOL_ID, LargeSievingMachineMachine.TITLE,
            ObjectList.of(
                recipe("gravel_1", 160, 1_000, 0.15,
                    item(Blocks.GRAVEL, 0, 8), RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1), dust,
                    ObjectList.of(
                        new Drop(item(TFItems.itemMaterial, 0, 1), 15),
                        new Drop(item(TFItems.itemMaterial, 64, 1), 15),
                        new Drop(item(TFItems.itemMaterial, 65, 1), 15),
                        new Drop(item(NCItems.dust, 4, 1), 15),
                        new Drop(item(NCItems.dust, 5, 1), 15),
                        new Drop(item(NCItems.dust, 6, 1), 15),
                        new Drop(item(NCItems.dust, 7, 1), 15),
                        new Drop(item(ItemCraftingManager.titanium_dust, 0, 1), 15),
                        new Drop(item(Items.DYE, 4, 2), 15))),
                recipe("gravel_2", 160, 2_000, 0.1,
                    item(Blocks.GRAVEL, 0, 8), RegistryPackItems.PROGRAMMING_CIRCUIT_B.genericStack(1), dust,
                    ObjectList.of(
                        new Drop(item(TFItems.itemMaterial, 768, 2), 15),
                        new Drop(item(Items.REDSTONE, 0, 2), 15),
                        new Drop(item(TFItems.itemMaterial, 1, 1), 12),
                        new Drop(item(Items.DIAMOND, 0, 1), 9),
                        new Drop(item(TFItems.itemMaterial, 69, 1), 9),
                        new Drop(item(Items.EMERALD, 0, 1), 6),
                        new Drop(item(TFItems.itemMaterial, 70, 1), 5),
                        new Drop(item(TFItems.itemMaterial, 71, 1), 5),
                        new Drop(item(ItemCraftingManager.niobium_dust, 0, 1), 5))),
                recipe("cobblestone_1", 320, 3_000, 0.2,
                    item(Blocks.COBBLESTONE, 0, 8), RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1), dust,
                    ObjectList.of(
                        new Drop(item(TFItems.itemMaterial, 0, 1), 9),
                        new Drop(item(TFItems.itemMaterial, 64, 1), 9),
                        new Drop(item(TFItems.itemMaterial, 65, 1), 9),
                        new Drop(item(NCItems.dust, 4, 1), 9),
                        new Drop(item(NCItems.dust, 5, 1), 9),
                        new Drop(item(NCItems.dust, 6, 1), 9),
                        new Drop(item(NCItems.dust, 7, 1), 9),
                        new Drop(item(ItemCraftingManager.titanium_dust, 0, 1), 9),
                        new Drop(item(Items.DYE, 4, 2), 9))),
                recipe("cobblestone_2", 320, 6_000, 0.15,
                    item(Blocks.COBBLESTONE, 0, 8), RegistryPackItems.PROGRAMMING_CIRCUIT_B.genericStack(1), dust,
                    ObjectList.of(
                        new Drop(item(TFItems.itemMaterial, 768, 2), 9),
                        new Drop(item(Items.REDSTONE, 0, 2), 9),
                        new Drop(item(TFItems.itemMaterial, 1, 1), 15),
                        new Drop(item(Items.DIAMOND, 0, 1), 12),
                        new Drop(item(TFItems.itemMaterial, 69, 1), 12),
                        new Drop(item(Items.EMERALD, 0, 1), 9),
                        new Drop(item(TFItems.itemMaterial, 70, 1), 7),
                        new Drop(item(TFItems.itemMaterial, 71, 1), 7),
                        new Drop(item(ItemCraftingManager.niobium_dust, 0, 1), 7))))));
    }

    private static MachineRecipe recipe(String name, int duration, long energyPerTick, double probabilityFactor,
                                        GenericStack material, GenericStack circuit, ObjectList<GenericStack> dust,
                                        ObjectList<Drop> drops) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, energyPerTick, 0, 0, false));
        var builder = new RecipeBuilder(id("large_sieving_machine/" + name), duration)
            .maxConcurrentThreads(1)
            .addRequirement(energy)
            .addInput(RESOURCES, material)
            .addRequirement(presence("large_sieving_machine/circuit", circuit))
            .addRequirement(recipeModifier("large_sieving_machine/hatch_modifier",
                new SelectiveModifierDescriptor(HATCH_BONUS, CallbackThread.ASYNC, context -> applyHatchBonus(context, energy))));
        var outputRequirements = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>(drops.size());
        for (int index = 0; index < drops.size(); index++) {
            var drop = drops.get(index);
            var output = chancedOutput(id("large_sieving_machine/drop_" + index), drop.stack(), drop.probability());
            outputRequirements.add(output);
            builder.addRequirement(output);
        }
        builder.addRequirement(RecipeRequirements.CATALYST.requirement(DUST,
            new CatalystRequirement(dust, 10, ObjectLists.singleton(new SelectiveModifierDescriptor(DUST_MODIFIER, CallbackThread.ASYNC, context -> {
                context.mulProcessSpeed("petrotheum_speed", 2);
                for (var output : outputRequirements) {
                    context.putRequirementOverlay(output, "petrotheum_chance", RecipeOverlayTypes.RESOURCE_IO,
                        new ResourceRequirementPatch(null, null, null, null, -1,
                            output.payload().chance().percent() * probabilityFactor));
                }
            })), ObjectLists.emptyList())));
        return builder.build();
    }

    private static void applyHatchBonus(SelectiveContext context, RecipeRequirement<EnergyRequirement> energy) {
        switch (StructureTier.get(context.machine())) {
            case 5 -> applyHatchBonus(context, energy, 0.7, 2);
            case 6 -> applyHatchBonus(context, energy, 0.5, 3.5);
            case 7 -> applyHatchBonus(context, energy, 0.2, 8.5);
            default -> {
            }
        }
    }

    private static void applyHatchBonus(SelectiveContext context, RecipeRequirement<EnergyRequirement> energy,
                                        double timeFactor, double energyFactor) {
        context.mulProcessSpeed("energy_hatch_speed", 1 / timeFactor);
        scaleRecipeEnergy(context, energy, true, energyFactor);
    }

    private static ObjectList<GenericStack> candidates(String oreName, long amount) {
        var candidates = new ObjectArrayList<GenericStack>();
        var keys = new ObjectOpenHashSet<AEItemKey>();
        for (var stack : OreDictionary.getOres(oreName, false)) {
            var key = AEItemKey.of(stack);
            if (key != null && keys.add(key)) candidates.add(new GenericStack(key, amount));
        }
        return candidates;
    }

    private record Drop(GenericStack stack, double probability) {
    }
}
