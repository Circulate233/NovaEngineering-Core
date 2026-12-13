package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeOutputEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink.Mode;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudReceiverMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mekanism.common.MekanismItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.concurrent.ThreadLocalRandom;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.singleTickOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonCloudReceiverRecipes {
    private static final ResourceLocation RESOURCES = id("dyson_cloud_receiver/resources");
    private static final ResourceLocation ENERGY = id("dyson_cloud_receiver/energy");
    private static final long ENERGY_PER_SAIL = 3_500_000;

    private DysonCloudReceiverRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = ObjectList.of(receive(Mode.ENERGY), receive(Mode.PHOTONS), lens());
        for (var recipe : recipes) research(event, recipe, "dyson_sphere");
        register(event, new DefaultRecipePool(DysonCloudReceiverMachine.POOL_ID, DysonCloudReceiverMachine.TITLE, recipes));
    }

    private static MachineRecipe receive(Mode mode) {
        boolean electricity = mode == Mode.ENERGY;
        var antimatter = item(MekanismItems.AntimatterPellet, 0, 2);
        var photon = RegistryPackItems.LJGZ.genericStack(1);
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, 0, ENERGY_PER_SAIL, 0, true));
        var products = RecipeRequirements.RESOURCES.requirement(RESOURCES,
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                electricity ? ObjectLists.emptyList() : ObjectLists.singleton(photon), true));
        var builder = new RecipeBuilder(id(electricity ? "dyson_cloud_receiver/energy" : "dyson_cloud_receiver/photons"), 10)
            .recipeGroups(ObjectSets.singleton(DysonCloudReceiverMachine.RECEIVE))
            .addRequirement(products)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var link = DysonLink.get(event.machine());
                var orbit = link.orbit(true);
                if (orbit == null || !orbit.canReceive(event.machine()))
                    return new ProcessResult.Blocked("novaeng.dyson.failed.7");
                return checkMode(mode, link, link.lensTicks() == 0 && DysonLink.daylight(event));
            })
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var link = DysonLink.get(event.machine());
                boolean useLens = DysonLink.daylight(event);
                var result = checkMode(mode, link, useLens);
                if (result != ProcessResult.SUCCESS) return result;
                var orbit = link.orbit(true);
                var supply = orbit == null ? null : orbit.reserveReceiver(event);
                if (supply == null) return new ProcessResult.Blocked("novaeng.dyson.failed.7");
                int chance = 24_000 - 3_000 * Math.max(0, supply.tier() - 7);
                boolean produced = supply.arkSails() > 0 && ThreadLocalRandom.current().nextInt(chance) < supply.arkSails();
                singleTickOutput(event, products, "antimatter", antimatter, produced ? antimatter.amount() : 0);
                if (electricity) energyRate(event, energy, "sail_power", -1, ENERGY_PER_SAIL * supply.used());
                if (useLens) afterCommit(event, () -> link.useLens(1));
                return ProcessResult.SUCCESS;
            });
        if (electricity) builder.addRequirement(energy);
        else builder.onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, event -> {
            var orbit = DysonLink.get(event.process().owner()).orbit(true);
            event.outputs().clear();
            if (orbit == null) return;
            var supply = orbit.supply();
            if (supply.used() > 0)
                event.outputs().add(new GenericStack(photon.what(), (long) (supply.tier() + 1) * supply.used()));
        });
        return add(builder, line("novaeng.dyson.jei.receiver_slots"), line("tooltip.novaeng_core.dyson_receiver"),
            line("novaeng.dyson_cloud_receiver.recipe.3"),
            line("novaeng.dyson_cloud_receiver.recipe.4"), line("novaeng.dyson_cloud_receiver.recipe.5"),
            line("novaeng.dyson_cloud_receiver.recipe.9"), line("novaeng.dyson_cloud_receiver.recipe.10"),
            line("novaeng.dyson_cloud_receiver.recipe.11")).build();
    }

    private static ProcessResult checkMode(Mode mode, DysonLink link, boolean daylight) {
        if (link.mode() != mode) return new ProcessResult.Failure("novaeng.dyson.failed.8");
        if (daylight && link.lensTicks() == 0) return new ProcessResult.Blocked("novaeng.dyson.failed.9");
        return ProcessResult.SUCCESS;
    }

    private static MachineRecipe lens() {
        return add(new RecipeBuilder(id("dyson_cloud_receiver/lens"), 20)
            .recipeGroups(ObjectSets.singleton(DysonCloudReceiverMachine.OPTICS))
            .addInput(RESOURCES, RegistryPackItems.YLTJ.genericStack(1))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> DysonLink.get(event.machine()).addLens(6_000));
                return ProcessResult.SUCCESS;
            }), line("novaeng.dyson.jei.lens", 5), line("novaeng.dyson.jei.receiver_lens")).build();
    }
}
