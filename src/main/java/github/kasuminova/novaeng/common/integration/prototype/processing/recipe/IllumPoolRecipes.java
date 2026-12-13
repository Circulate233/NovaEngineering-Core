package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.ResourceKeys;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.importing.astralsorcery.InfusionRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.botania.ManaAlchemyRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.botania.ManaConjurationRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.botania.ManaInfusionRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.botania.MiniFlowerRecipePool;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.meteor.extrabotany.api.ExtraBotanyAPI;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.IllumPoolState;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.IllumPoolMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class IllumPoolRecipes {
    private static final int DURATION = 20;
    private static final String TITLE = "tile.novaeng_core.illum_pool.name";
    private static final RecipeRequirementType<Infusion> INFUSION_INFO =
        new RecipeRequirementType<>(id("illum_pool/infusion_info"), new RecipeRequirementSystem<>() {
        });

    private IllumPoolRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var charging = ObjectList.of(
            charging("pool_add_mana", true, 20_000).addInput(id("illum_pool/charge_input"), mana(20_000)).build(),
            charging("pool_add_illum", false, 40).addInput(id("illum_pool/charge_input"), item(ItemsAS.useableDust, 0, 1)).build());
        register(event, new CompositeRecipePool(IllumPoolMachine.POOL_ID, TITLE, ObjectList.of(
            new DefaultRecipePool(id("illum_pool/charging"), TITLE, charging),
            new ManaInfusionRecipePool(id("illum_pool/mana_infusion"), TITLE, (recipe, _, mana, catalyst) -> {
                if (catalyst == null) return botania(recipe, "normal", mana);
                return catalyst.equals(ExtraBotanyAPI.dimensionState) && botania(recipe, "dimensionCatalyst", mana);
            }),
            new ManaAlchemyRecipePool(id("illum_pool/mana_alchemy"), TITLE,
                (recipe, _, mana, _) -> botania(recipe, "alchemyCatalyst", mana)),
            new ManaConjurationRecipePool(id("illum_pool/mana_conjuration"), TITLE,
                (recipe, _, mana, _) -> botania(recipe, "conjurationCatalyst", mana)),
            new MiniFlowerRecipePool(id("illum_pool/mini_flower"), TITLE,
                (recipe, _, mana, catalyst, _, _) -> catalyst == null && botania(recipe, "normal", mana)),
            InfusionRecipePool.withDetails(id("illum_pool/starlight_infusion"), TITLE,
                (recipe, _, _, chance, _, _, _, requiresAdapter) ->
                    !requiresAdapter && starlight(recipe, chance)))));
    }

    private static RecipeBuilder charging(String name, boolean mana, int amount) {
        var recipe = new RecipeBuilder(id("illum_pool/" + name), DURATION);
        String info = mana ? "novaeng.illum_pool.recipe.mana" : "novaeng.illum_pool.recipe.illum";
        return RecipeInformation.add(recipe, line(info, amount)).recipeGroups(ObjectLists.singleton(IllumPoolMachine.CHARGING))
                                .maxConcurrentThreads(1).parallelismSelection(process -> {
                var state = IllumPoolState.get(process.owner());
                int capacity = mana ? IllumPoolState.MAX_MANA - state.mana : IllumPoolState.MAX_ILLUM - state.illum;
                int capacityParallels = capacity / amount;
                int suggested = (int) process.attributes().value(StandardMachineAttributes.PROCESS_PARALLELISM);
                process.attributes().setResolvedBase(StandardMachineAttributes.PROCESS_PARALLELISM,
                    Math.clamp(capacityParallels, 1, Math.max(1, suggested)));
            }).onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.POST) return ProcessResult.SUCCESS;
                var state = IllumPoolState.get(event.machine());
                if (mana ? (long) state.mana + (long) amount * event.parallelism() > IllumPoolState.MAX_MANA
                    : (long) state.illum + (long) amount * event.parallelism() > IllumPoolState.MAX_ILLUM) {
                    return new ProcessResult.Blocked(mana ? "novaeng.illum_pool.failed.mana.max" : "novaeng.illum_pool.failed.illum.max");
                }
                return ProcessResult.SUCCESS;
            }).onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                int charge = amount / DURATION * event.parallelism();
                return IllumPoolState.change(event, mana ? charge : 0, mana ? 0 : charge);
            });
    }

    private static boolean botania(RecipeBuilder recipe, String mode, int mana) {
        var manaKey = ResourceKeys.mana();
        // 辉光魔力池由子结构提供催化剂，魔力从机器缓存扣除。
        recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.RESOURCE_PRESENCE);
        for (var requirement : recipe.requirements()) {
            if (requirement.payload() instanceof ResourceRequirement resources) {
                for (int index = resources.inputs().size() - 1; index >= 0; index--) {
                    if (resources.inputs().get(index).what().equals(manaKey))
                        recipe.removeInput(requirement.id(), index);
                }
            }
        }
        return infusion(recipe, mode, mana);
    }

    private static boolean starlight(RecipeBuilder recipe, float consumptionChance) {
        int mana = Math.round(recipe.durationTicks() * 10 * (1 - consumptionChance));
        String bath = recipe.id().getPath() + "/infusion_bath/";
        String bathConsumption = recipe.id().getPath() + "/liquid_starlight/";
        recipe.requirements().removeIf(requirement -> {
            String path = requirement.id().getPath();
            return path.startsWith(bath) || path.startsWith(bathConsumption);
        });
        return infusion(recipe, "starlightCatalyst", mana);
    }

    private static boolean infusion(RecipeBuilder recipe, String mode, int mana) {
        recipe.addRequirement(INFUSION_INFO.requirement(recipe.id(), new Infusion(mode, mana))).durationTicks(DURATION)
              .recipeGroups(ObjectLists.singleton(IllumPoolMachine.INFUSION)).maxConcurrentThreads(1)
              .parallelismSelection(process -> {
                  var state = IllumPoolState.get(process.owner());
                  int required = state.manaCost(mana);
                  int maximum = Math.min(RecipeParallelism.effective(process), state.maximumParallelism());
                  process.attributes().setResolvedBase(StandardMachineAttributes.PROCESS_PARALLELISM,
                      Math.clamp(state.mana / required, 1, Math.max(1, maximum)));
              }).onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                  if (event.phase() != RecipeEvent.Phase.POST) return ProcessResult.SUCCESS;
                  var state = IllumPoolState.get(event.machine());
                  if (!state.mode.equals(mode)) return new ProcessResult.Blocked("novaeng.illum_pool.failed.input");
                  if (state.mana < (long) state.manaCost(mana) * event.parallelism())
                      return new ProcessResult.Blocked("novaeng.illum_pool.failed.mana.min.0");
                  return ProcessResult.SUCCESS;
              }).onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                  var state = IllumPoolState.get(event.machine());
                  int cost = state.manaCost(mana) * event.parallelism();
                  afterCommit(event, () -> state.infusionCost = cost);
                  return ProcessResult.SUCCESS;
              }).onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                  if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                  var state = IllumPoolState.get(event.machine());
                  int total = state.infusionCost > 0 ? state.infusionCost : state.manaCost(mana) * event.parallelism();
                  int due = total / DURATION + (event.process().state().successfulTicks() < total % DURATION ? 1 : 0);
                  return IllumPoolState.change(event, -due, 0);
              }).onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> IllumPoolState.change(event, 0, -1));
        return true;
    }

    private record Infusion(String mode, int mana) {
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Displays {
        private Displays() {
        }

        @SubscribeEvent
        public static void register(RecipePoolJeiRegistrationEvent event) {
            event.displays().register(INFUSION_INFO, (_, requirement, display) -> {
                var infusion = requirement.payload();
                String modeKey = switch (infusion.mode()) {
                    case "alchemyCatalyst" -> "top.illum_pool.mode.a";
                    case "conjurationCatalyst" -> "top.illum_pool.mode.b";
                    case "dimensionCatalyst" -> "top.illum_pool.mode.c";
                    case "starlightCatalyst" -> "top.illum_pool.mode.d";
                    default -> "top.illum_pool.mode.e";
                };
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.illum_pool.illum_pool.mode",
                    TextFormatting.getTextWithoutFormattingCodes(I18n.format(modeKey))));
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.illum_pool.input.mana", infusion.mana()));
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.illum_pool.input.illum"));
            });
        }
    }
}
