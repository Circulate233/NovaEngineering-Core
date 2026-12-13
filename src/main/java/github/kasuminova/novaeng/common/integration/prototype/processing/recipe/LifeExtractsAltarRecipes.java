package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.Sync;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.LifeExtractsState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.BloodAltarController;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.LifeExtractsAltarMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommitOnOwner;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LifeExtractsAltarRecipes {
    private static final int BASE_BLOOD = 5_000;
    private static final OrbRecipe[] ORB_RECIPES = {
        new OrbRecipe("weak", 400, 90, 2_000),
        new OrbRecipe("apprentice", 400, 70, 3_000),
        new OrbRecipe("magician", 400, 50, 4_500),
        new OrbRecipe("master", 300, 20, 8_000),
        new OrbRecipe("archmage", 200, 10, 12_000)
    };

    private LifeExtractsAltarRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(ORB_RECIPES.length + 1);
        for (var recipe : ORB_RECIPES) {
            String orb = "bloodmagic:" + recipe.orb();
            var resources = id("life_extracts_altar/orb");
            var builder = new RecipeBuilder(id("life_extracts_altar/extract_" + recipe.orb()), recipe.duration());
            itemInput(builder, resources, taggedItem(RegistrarBloodMagicItems.BLOOD_ORB, 0, 1, tag -> tag.setString("orb", orb)));
            var input = builder.resources(resources);
            builder.replaceRequirement(RecipeRequirements.RESOURCES.requirement(resources,
                new ResourceRequirement(input.inputs(), input.inputsPerTick(), input.outputsPerTick(), input.outputs(),
                    false, new ResourceChance(recipe.chance(), null), null, input.fuzzyInputs(), input.dynamicInputs())));
            builder.addOutput(id("life_extracts_altar/blood"), fluid("lifeessence", recipe.blood()));
            recipes.add(builder.build());
        }
        var suffering = new RecipeBuilder(id("life_extracts_altar/knzj"), 20)
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .addRequirement(RecipeRequirements.CONDITION.requirement(id("life_extracts_altar/binding"),
                (process, _) -> check(process.owner())))
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, value -> {
                if (value.phase() == RecipeEvent.Phase.POST && !value.probing())
                    LifeExtractsState.get(value.machine()).running();
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, value -> value.phase() == RecipeEvent.Phase.PRE && value.process().state().successfulTicks() == 0
                ? Sync.callSync(() -> check(value.machine())) : ProcessResult.SUCCESS)
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, value -> {
                var target = Sync.callSync(() -> {
                    var altar = LifeExtractsState.get(value.machine()).altar(value.machine());
                    return altar == null ? null : new Target(altar, altar.sacrificeRunes());
                });
                if (target == null) return new ProcessResult.Blocked("novaeng.life_extracts_altar.failed.0");
                int amount = BASE_BLOOD + BASE_BLOOD / 10 * target.runes();
                afterCommitOnOwner(value, () -> target.altar().addBlood(amount));
                return ProcessResult.SUCCESS;
            });
        recipes.add(RecipeInformation.add(suffering,
            line("novaeng.life_extracts_altar.recipe.1"),
            line("tooltip.novaeng_core.life_extracts_altar.binding"),
            line("novaeng.life_extracts_altar.recipe.3"),
            line("novaeng.life_extracts_altar.recipe.4", BASE_BLOOD)).build());
        register(event, new DefaultRecipePool(LifeExtractsAltarMachine.POOL_ID,
            "tile.novaeng_core.life_extracts_altar.name", recipes));
    }

    private static ProcessResult check(MachineInstance machine) {
        var state = LifeExtractsState.get(machine);
        if (!state.ready()) return new ProcessResult.Blocked("novaeng.life_extracts_altar.failed.0");
        var altar = state.altar(machine);
        if (altar == null) return new ProcessResult.Blocked("novaeng.life_extracts_altar.failed.0");
        if (altar.altar() == null) return new ProcessResult.Blocked("novaeng.life_extracts_altar.failed.1");
        return altar.hasWellOfSuffering() ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.life_extracts_altar.failed.2");
    }

    private record Target(BloodAltarController altar, int runes) {
    }

    private record OrbRecipe(String orb, int duration, int chance, int blood) {
    }
}
