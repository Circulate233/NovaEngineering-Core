package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.ItemDefinition;
import cofh.thermalfoundation.init.TFBlocks;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.StellaformerMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StellaformerRecipes {
    private static final ObjectList<ItemDefinition<?>> STAR_MAPS = ObjectList.of(
        RegistryPackItems.CORVUS_STAR_MAP, RegistryPackItems.BOOTES_STAR_MAP, RegistryPackItems.MONOCEROS_STAR_MAP,
        RegistryPackItems.LYRA_STAR_MAP, RegistryPackItems.FORNAX_STAR_MAP, RegistryPackItems.THUNDERBOLT_STAR_MAP,
        RegistryPackItems.HOROLOGIUM_STAR_MAP);
    private static final ResourceLocation RESOURCES = id("stellaformer/resources");
    private static final ResourceLocation ENERGY = id("stellaformer/energy");
    private static final ResourceLocation HATCH_BONUS = id("stellaformer/energy_hatch_bonus");

    private StellaformerRecipes() {
    }

    private static ObjectList<Conversion> conversions() {
        return ObjectList.of(
            new Conversion("quartz", "gemQuartz", item(Items.PRISMARINE_SHARD, 0, 32), 20, 128_000),
            new Conversion("glowstone", "dustGlowstone", item(Items.PRISMARINE_CRYSTALS, 0, 32), 20, 128_000),
            new Conversion("coal", "blockCoal", item(Blocks.DIAMOND_BLOCK, 0, 32), 20, 48_000_000),
            new Conversion("endstone", "endstone", item(Items.ENDER_PEARL, 0, 32), 40, 200_000),
            new Conversion("gold", "blockGold", item(TFBlocks.blockStorage, 6, 32), 20, 64_000_000),
            new Conversion("sandstone", "sandstone", item(Blocks.END_STONE, 0, 32), 20, 10_000),
            new Conversion("iron", "blockIron", item(TFBlocks.blockStorage, 7, 32), 20, 13_000_000),
            new Conversion("copper", "blockCopper", item(TFBlocks.blockStorage, 5, 32), 20, 9_600_000),
            new Conversion("tin", "blockTin", item(TFBlocks.blockStorage, 2, 32), 20, 6_400_000),
            new Conversion("stone", "stone", item(ModBlocks.livingrock, 0, 32), 20, 10_000),
            new Conversion("wood", "logWood", item(ModBlocks.livingwood, 0, 32), 20, 10_000));
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var conversions = conversions();
        var recipes = new ObjectArrayList<MachineRecipe>(2 * conversions.size() + 1);
        for (var conversion : conversions) {
            recipes.add(conversion(conversion, false));
            recipes.add(conversion(conversion, true));
        }
        var redCrystal = recipe("red_crystal", 600, 10_000_000);
        for (var map : STAR_MAPS) {
            redCrystal.addRequirement(map(map));
        }
        ore(redCrystal, RESOURCES, "Antimatter", 12);
        redCrystal.addRequirement(chancedOutput(id("stellaformer/crystal_primary"),
            RegistryPackItems.CRYSTALRED.genericStack(1), 75));
        redCrystal.addRequirement(chancedOutput(id("stellaformer/crystal_secondary"),
            RegistryPackItems.CRYSTALRED.genericStack(1), 25));
        recipes.add(redCrystal.build());

        register(event, new DefaultRecipePool(StellaformerMachine.POOL_ID, StellaformerMachine.TITLE, recipes));
    }

    private static MachineRecipe conversion(Conversion conversion, boolean nightOnly) {
        var builder = recipe(conversion.name() + (nightOnly ? "_night" : "_horologium"),
            conversion.duration(), conversion.energy())
            .addRequirement(map(RegistryPackItems.LYRA_STAR_MAP))
            .addOutput(RESOURCES, conversion.output());
        if (nightOnly) {
            builder.addRequirement(EnvironmentConditions.time(id("stellaformer/night"), 13_000, 23_999));
        } else {
            builder.addRequirement(map(RegistryPackItems.HOROLOGIUM_STAR_MAP));
        }
        ore(builder, RESOURCES, conversion.ore(), 32);
        return builder.build();
    }

    private static RecipeRequirement<?> map(ItemDefinition<?> definition) {
        var name = definition.id().getPath().replace("_star_map", "");
        return presence("stellaformer/map_" + name, definition.genericStack(1));
    }

    private static RecipeBuilder recipe(String name, int duration, long input) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, input, 0, 0, false));
        return new RecipeBuilder(id("stellaformer/" + name), duration)
            .addRequirement(energy)
            .addRequirement(recipeModifier("stellaformer/hatch_modifier", new SelectiveModifierDescriptor(HATCH_BONUS, CallbackThread.ASYNC, context -> {
                if (StructureTier.get(context.machine()) == 7) {
                    scaleRecipeEnergy(context, energy, true, 0.7);
                }
            })));
    }

    private record Conversion(String name, String ore, GenericStack output, int duration, long energy) {
    }
}
