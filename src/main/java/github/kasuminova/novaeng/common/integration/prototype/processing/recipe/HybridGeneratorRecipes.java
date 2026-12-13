package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import cofh.thermalfoundation.init.TFItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.HybridGeneratorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.gas;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HybridGeneratorRecipes {
    private static final ResourceLocation RESOURCES = id("hybrid_generator/resources");
    private static final ResourceLocation BOOSTER = id("hybrid_generator/energized_fuel");

    private HybridGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var coal = generator("coal_block", 150, 600_000);
        ore(coal, RESOURCES, "blockCoal", 32);
        var glowstone = generator("glowstone", 300, 144_000);
        ore(glowstone, RESOURCES, "dustGlowstone", 48);
        var diamond = generator("diamond", 300, 640_000);
        ore(diamond, RESOURCES, "gemDiamond", 12);
        register(event, new DefaultRecipePool(HybridGeneratorMachine.POOL_ID, HybridGeneratorMachine.TITLE, ObjectList.of(
            generator("scrap_box", 120, 160_000).addInput(RESOURCES, item(ItemName.crafting.getInstance(), 24, 24)).build(),
            generator("blaze", 80, 750_000).addInput(RESOURCES, item(ModBlocks.blazeBlock, 0, 1))
                                           .addInput(RESOURCES, fluid("pyrotheum", 500)).build(),
            coal.build(),
            generator("water", 60, 40_000).addInput(RESOURCES, fluid("water", 30_000))
                                          .addInput(RESOURCES, item(TFItems.itemMaterial, 1024, 6))
                                          .addOutput(RESOURCES, fluid("high_pressure_steam", 120_000)).build(),
            generator("hot_coolant", 1, 400_000).addInput(RESOURCES, fluid("ic2hot_coolant", 10_000))
                                                .addOutput(RESOURCES, fluid("ic2coolant", 10_000)).build(),
            generator("ethene", 60, 600_000).addInput(RESOURCES, gas("ethene", 2_000)).build(),
            glowstone.build(),
            generator("steam", 1, 160_000).addInput(RESOURCES, fluid("steam", 10_000))
                                          .addOutput(RESOURCES, fluid("water", 10_000)).build(),
            diamond.build(),
            add(generator("energized_fuel", 350, 15_000_000)
                    .addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V1.genericStack(1))
                    .addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V1.genericStack(1)),
                line("jei.Hybrid_generator.recipe.0"), line("jei.Hybrid_generator.recipe.1")).build())));
    }

    private static RecipeBuilder generator(String name, int duration, long energyPerTick) {
        var output = RecipeRequirements.ENERGY.requirement(id("hybrid_generator/energy"),
            new EnergyRequirement(0, 0, energyPerTick, 0, false));
        return new RecipeBuilder(id("hybrid_generator/" + name), duration).maxConcurrentThreads(1).addRequirement(output)
                                                                          .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                                                                              if (event.phase() != RecipeEvent.Phase.PRE)
                                                                                  return ProcessResult.SUCCESS;
                                                                              int active = 0;
                                                                              boolean boost = false;
                                                                              for (var host : event.machine().recipeHosts()) {
                                                                                  for (var slot : host.slots()) {
                                                                                      var process = slot.process();
                                                                                      if (process == null) continue;
                                                                                      active++;
                                                                                      boost |= BOOSTER.equals(process.recipe().id());
                                                                                  }
                                                                              }
                                                                              long rate = boost ? energyPerTick * 5 * active : energyPerTick;
                                                                              energyRate(event, output, "energized_fuel", -1, rate);
                                                                              return ProcessResult.SUCCESS;
                                                                          });
    }
}
