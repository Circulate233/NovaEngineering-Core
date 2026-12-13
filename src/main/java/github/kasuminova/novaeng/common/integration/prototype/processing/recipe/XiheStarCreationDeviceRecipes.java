package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.Sync;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.XiheStarCreationDeviceMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommitOnOwner;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class XiheStarCreationDeviceRecipes {
    private static final ResourceLocation RESOURCES = id("xihe_star_creation_device/materials");
    private static final ResourceLocation ENERGY = id("xihe_star_creation_device/energy");

    private XiheStarCreationDeviceRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var small = fusion("microstar", RegistryPackItems.FWZRLB, 200_000_000_000L, 10).build();
        var supernova = fusion("supernova", RegistryPackItems.HXSRLB, 1_600_000_000_000L, 100)
            .addInputPerTick(RESOURCES, fluid("oslash_matter", 4))
            .addInputPerTick(RESOURCES, fluid("phi_matter", 4))
            .addOutput(RESOURCES, RegistryPackItems.CRYSTALGREEN.genericStack(64))
            .addOutput(RESOURCES, RegistryPackItems.CRYSTALRED.genericStack(64))
            .addOutput(RESOURCES, RegistryPackItems.CRYSTALPURPLE.genericStack(192))
            .addOutput(RESOURCES, fluid("neutronium", 200_000))
            .build();
        register(event, new DefaultRecipePool(XiheStarCreationDeviceMachine.POOL_ID, XiheStarCreationDeviceMachine.TITLE,
            ObjectList.of(small, supernova)));
    }

    private static RecipeBuilder fusion(String name, ItemDefinition<?> fuel, long rate, int crystalloid) {
        return add(new RecipeBuilder(id("xihe_star_creation_device/" + name), 2_000)
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .addRequirement(RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, 0, rate, 0, true)))
            .addInput(RESOURCES, fuel.genericStack(1))
            .addInputPerTick(RESOURCES, fluid("crystalloid", crystalloid))
            .addOutput(RESOURCES, RegistryPackItems.YMYSQ.genericStack(1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE
                || Sync.callSync(() -> XiheStarCreationDeviceMachine.storage(event.machine()) != null)
                ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.xihe.core_missing"))
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                var storage = Sync.callSync(() -> XiheStarCreationDeviceMachine.storage(event.machine()));
                if (storage == null) return new ProcessResult.Blocked("novaeng.xihe.core_missing");
                afterCommitOnOwner(event, () -> XiheStarCreationDeviceMachine.ignite(storage));
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE
                || Sync.callSync(() -> XiheStarCreationDeviceMachine.reactor(event.machine()) != null)
                ? ProcessResult.SUCCESS : new ProcessResult.Failure("novaeng.xihe.core_missing"))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                var core = Sync.callSync(() -> XiheStarCreationDeviceMachine.reactor(event.machine()));
                if (core == null) return new ProcessResult.Failure("novaeng.xihe.core_missing");
                afterCommitOnOwner(event, () -> XiheStarCreationDeviceMachine.stabilize(core));
                return ProcessResult.SUCCESS;
            }), line("novaeng.xihe.jei.ignition"));
    }
}
