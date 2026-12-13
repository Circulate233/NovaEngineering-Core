package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.TokamakReactorMk2Machine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.TokamakReactorMk2Machine.get;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TokamakReactorMk2Recipes {
    private static final ResourceLocation RESOURCES = id("mk2/resources");
    private static final ResourceLocation ENERGY = id("mk2/energy");

    private TokamakReactorMk2Recipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(5);
        recipes.add(fusion("helium", 200, 400_000_000)
            .addInput(RESOURCES, fluid("hydrogen", 2_000)).addOutput(RESOURCES, fluid("helium", 1_000)).build());
        recipes.add(fusion("excited_helium", 100, 800_000_000)
            .addInput(RESOURCES, fluid("deuterium", 1_000)).addInput(RESOURCES, fluid("tritium", 1_000))
            .addOutput(RESOURCES, fluid("jfh", 1_000)).build());
        recipes.add(fusion("phi_matter", 50, 800_000_000)
            .addInput(RESOURCES, fluid("refined_glowstone", 1_440)).addInput(RESOURCES, fluid("pyrotheum", 4_000))
            .addOutput(RESOURCES, fluid("phi_matter", 100)).build());
        recipes.add(fusion("oslash_matter", 50, 800_000_000)
            .addInput(RESOURCES, fluid("refined_obsidian", 1_440)).addInput(RESOURCES, fluid("crystalloid", 40))
            .addOutput(RESOURCES, fluid("oslash_matter", 100)).build());
        recipes.add(fusion("ancient_debris", 100, 1_600_000_000)
            .addInput(RESOURCES, fluid("oslash_matter", 100)).addInput(RESOURCES, fluid("phi_matter", 100))
            .addOutput(RESOURCES, fluid("ancient_debris", 144)).build());
        for (var recipe : recipes) research(event, recipe, "tokmak_reactor");
        register(event, new DefaultRecipePool(TokamakReactorMk2Machine.POOL_ID, TokamakReactorMk2Machine.TITLE, recipes));
    }

    private static RecipeBuilder fusion(String name, int duration, long ignition) {
        return add(new RecipeBuilder(id("mk2/" + name), duration).energy(ENERGY, 0, 100_000_000, 0, 0)
                                                                 .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE || get(event.machine()).canStart(ignition)
                                                                     ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.mk2.charge_low"))
                                                                 .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                                                                     if (event.phase() == RecipeEvent.Phase.POST)
                                                                         afterCommit(event, () -> get(event.machine()).start(ignition));
                                                                     return ProcessResult.SUCCESS;
                                                                 })
                                                                 .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                                                                     if (event.phase() == RecipeEvent.Phase.POST)
                                                                         afterCommit(event, get(event.machine())::continueReaction);
                                                                     return ProcessResult.SUCCESS;
                                                                 }), line("novaeng.mk2.jei.ignition", ignition));
    }
}
