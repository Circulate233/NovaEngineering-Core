package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.machine.attribute.AttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.NumericAttributeModifier;
import com.circulation.prototype_eng.api.machine.workslot.MachineWorkSlots;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.TransitionOrbitEmitterMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_SPEED;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TransitionOrbitEmitterRecipes {
    private static final ResourceLocation RESOURCES = id("transition_orbit_emitter/resources");
    private static final ResourceLocation ENERGY = id("transition_orbit_emitter/energy");
    private static final NumericAttributeModifier LENS_SPEED =
        new NumericAttributeModifier("novaeng_core:transition_orbit_emitter/lens", 1, AttributeModifier.Operation.MULTIPLY_TOTAL);

    private TransitionOrbitEmitterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var lens = lens();
        var crystal = sail(0, 1, 1, 60, 10_000_000, RegistryPackItems.TYF1);
        var universal = sail(1, 4, 80, 90, 20_000_000, RegistryPackItems.TYF2);
        var ark = sail(2, 7, 100, 120, 40_000_000, RegistryPackItems.TYF3);
        register(event, new DefaultRecipePool(TransitionOrbitEmitterMachine.POOL_ID, TransitionOrbitEmitterMachine.TITLE,
            ObjectList.of(lens, crystal, universal, ark)));
    }

    private static MachineRecipe sail(int type, int tier, int weight, int ticks, long energy, ItemDefinition<? extends Item> sail) {
        return add(new RecipeBuilder(id("transition_orbit_emitter/sail_" + (type + 1)), ticks)
            .recipeGroups(ObjectSets.singleton(TransitionOrbitEmitterMachine.LAUNCH))
            .energy(ENERGY, 0, energy, 0, 0)
            .addInput(RESOURCES, item(sail, 0, 1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() == RecipeEvent.Phase.PRE
                ? check(event, tier, weight, type) : ProcessResult.SUCCESS)
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST && DysonLink.get(event.machine()).lensTicks() > 0) {
                    afterCommit(event, () -> event.process().attributes().addModifier(PROCESS_SPEED, LENS_SPEED));
                }
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.PRE) return check(event, tier, weight, type);
                var link = DysonLink.get(event.machine());
                if (link.lensTicks() > 0) {
                    afterCommit(event, () -> {
                        link.useLens(1);
                        var attributes = event.process().attributes();
                        if (link.lensTicks() == 0) attributes.removeModifier(PROCESS_SPEED, LENS_SPEED.id());
                    });
                }
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                var link = DysonLink.get(event.machine());
                var orbit = link.orbit(false);
                return orbit == null ? new ProcessResult.Blocked("novaeng.dyson.failed.7")
                    : orbit.launch(tier, weight, type, event);
            }), line("novaeng.dyson.jei.sail", tier, weight), line("tooltip.novaeng_core.transition_orbit_emitter")).build();
    }

    private static ProcessResult check(RecipeEvent event, int tier, int weight, int type) {
        var link = DysonLink.get(event.machine());
        var orbit = link.orbit(false);
        if (orbit == null) return new ProcessResult.Blocked("novaeng.dyson.failed.7");
        var result = orbit.launch(tier, weight, type, null);
        if (result != ProcessResult.SUCCESS) return result;
        if (link.lensTicks() == 0 && DysonLink.daylight(event))
            return new ProcessResult.Blocked("novaeng.dyson.failed.15");
        return ProcessResult.SUCCESS;
    }

    private static MachineRecipe lens() {
        return add(new RecipeBuilder(id("transition_orbit_emitter/lens"), 20)
            .recipeGroups(ObjectSets.singleton(TransitionOrbitEmitterMachine.OPTICS))
            .energy(ENERGY, 0, 10_000_000, 0, 0)
            .addInput(RESOURCES, RegistryPackItems.YLTJ.genericStack(1))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    afterCommit(event, () -> {
                        var machine = event.machine();
                        DysonLink.get(machine).addLens(12_000);
                        var launch = machine.components().get(MachineWorkSlots.TYPE)
                                            .requireSlot(TransitionOrbitEmitterMachine.LAUNCH_SLOT).process();
                        if (launch != null) launch.attributes().addModifier(PROCESS_SPEED, LENS_SPEED);
                    });
                }
                return ProcessResult.SUCCESS;
            }), line("novaeng.dyson.jei.lens", 10), line("tooltip.novaeng_core.transition_orbit_emitter")).build();
    }
}
