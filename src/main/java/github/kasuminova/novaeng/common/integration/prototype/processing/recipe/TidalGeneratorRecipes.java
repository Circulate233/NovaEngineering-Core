package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.CatalystRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeCondition;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.TidalGeneratorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TidalGeneratorRecipes {
    private static final ResourceLocation ENERGY = id("tidal_generator/energy");
    private static final ResourceLocation TIER = id("tidal_generator/tier");
    private static final ResourceLocation TIME_MODIFIER = id("tidal_generator/time_modifier");
    private static final ResourceLocation AQUAMARINE = id("tidal_generator/aquamarine");
    private static final ResourceLocation AQUAMARINE_MODIFIER = id("tidal_generator/aquamarine_modifier");

    private TidalGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(TidalGeneratorMachine.POOL_ID, TidalGeneratorMachine.TITLE,
            ObjectList.of(
                recipe("base", 0, 10, 1_500_000_000L),
                recipe("alloy", 1, 20, 1_875_000_000L),
                recipe("avaritia", 2, 30, 2_250_000_000L))));
    }

    private static MachineRecipe recipe(String name, int tier, int aquamarineAmount, long output) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, 0, output, 0, false));
        var catalyst = RecipeRequirements.CATALYST.requirement(AQUAMARINE,
            new CatalystRequirement(candidates("gemAquamarine", aquamarineAmount), 100,
                ObjectLists.singleton(new SelectiveModifierDescriptor(AQUAMARINE_MODIFIER, CallbackThread.ASYNC, context -> {
                    int time = context.process().environment().dayTick();
                    scaleRecipeEnergy(context, energy, false, time >= 12_000 && time <= 15_000 ? 3.75 : 1.25);
                })), ObjectLists.emptyList()));
        var builder = new RecipeBuilder(id("tidal_generator/" + name), 100)
            .addRequirement(RecipeRequirements.CONDITION.requirement(TIER, new Tier(tier)))
            .addRequirement(energy)
            .addRequirement(catalyst)
            .addRequirement(recipeModifier("tidal_generator/time_bonus",
                new SelectiveModifierDescriptor(TIME_MODIFIER, CallbackThread.ASYNC, context -> {
                    int time = context.process().environment().dayTick();
                    if (time >= 10 && time <= 3_000) {
                        scaleRecipeEnergy(context, energy, false, 1.5);
                    } else if (time >= 12_000 && time <= 15_000) {
                        scaleRecipeEnergy(context, energy, false, 2);
                    }
                })));
        return add(builder, line("novaeng.tidal_generator.jei.tides"),
            line("novaeng.tidal_generator.jei.aquamarine")).build();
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

    private record Tier(int level) implements RecipeCondition {
        @Override
        public boolean requiresOwnerThread() {
            return false;
        }

        @Override
        public ProcessResult check(RecipeProcess process, int parallelism) {
            return StructureTier.get(process.owner()) == level ? ProcessResult.SUCCESS
                : ProcessResult.blocked(new TextComponentTranslation("recipe.novaeng_core.tidal_generator.tier"));
        }
    }
}
