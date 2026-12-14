package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.api.stacks.AEItemKey;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.OrbitalFrameworkLaunchSiteMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import morph.avaritia.init.ModBlocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.libVulpes.api.material.MaterialRegistry;
import zmaster587.libVulpes.api.material.AllowedProducts;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class OrbitalFrameworkLaunchSiteRecipes {
    private static final ResourceLocation RESOURCES = id("orbital_framework_launch_site/resources");
    private static final ResourceLocation ENERGY = id("orbital_framework_launch_site/energy");

    private OrbitalFrameworkLaunchSiteRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(10);
        var channel = channel();
        recipes.add(channel);
        research(event, channel, "dyson_sphere");
        for (int tier = 1; tier <= 9; tier++) {
            var builder = launch(tier)
                .addInput(RESOURCES, RegistryPackItems.KJCL.genericStack(1L << tier))
                .addInput(RESOURCES, RegistryPackItems.KJZJ.genericStack(1L << Math.max(0, tier - 2)));
            switch (tier) {
                case 1 -> builder.addInput(RESOURCES, item(ModBlocks.resource, 1, 1));
                case 2 -> ore(builder, RESOURCES, "plateDraconicMetal", 16);
                case 3 -> builder.addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 8));
                case 4 -> builder.addInput(RESOURCES, RegistryPackItems.WORLD_ENERGY_CORE.genericStack(1));
                case 5 -> builder.addInput(RESOURCES, item("avaritiaio:infinitecapacitor", 0, 1));
                case 6, 7, 8 -> builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(tier - 5));
                case 9 -> builder.addInput(RESOURCES, item(RegistryPackBlocks.ARKFORCEFIELDCONTROLBLOCK, 0, 8));
            }
            if (tier <= 3) {
                builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(tier * 8L));
                builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(2L * tier + 1));
                builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(tier * 4L));
            } else {
                long circuits = tier <= 6 ? (tier - 3) * 2L : (tier - 5) * 4L;
                builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(circuits));
                builder.addInput(RESOURCES, item((tier <= 6 ? RegistryPackItems.FIELD_GENERATOR_V3 : RegistryPackItems.FIELD_GENERATOR_V4).item(), 0,
                    tier <= 6 ? (tier - 3) * 4L : (tier - 6) * 6L));
            }
            var framework = builder.build();
            recipes.add(framework);
            research(event, framework, tier <= 3 ? "dyson_sphere" : tier <= 6 ? "dyson_sphere_v2" : "dyson_sphere_v3");
        }
        register(event, new DefaultRecipePool(OrbitalFrameworkLaunchSiteMachine.POOL_ID, OrbitalFrameworkLaunchSiteMachine.TITLE, recipes));
    }

    private static MachineRecipe channel() {
        return add(new RecipeBuilder(id("orbital_framework_launch_site/channel"), 8_000)
            .energy(ENERGY, 0, 100_000_000, 0, 0)
            .addInput(RESOURCES, new GenericStack(AEItemKey.of(MaterialRegistry.getItemStackFromMaterialAndType("Dilithium", AllowedProducts.getProductByName("GEM"))), 64))
            .addInput(RESOURCES, item(AdvancedRocketryBlocks.blockWarpCore, 0, 1))
            .addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V2.genericStack(64))
            .addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V2.genericStack(64))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var link = DysonLink.get(event.machine());
                if (link.orbit(false) == null) return new ProcessResult.Blocked("novaeng.dyson.failed.10");
                if (link.channel()) return new ProcessResult.Blocked("novaeng.dyson.failed.11");
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> DysonLink.get(event.machine()).setChannel(true));
                return ProcessResult.SUCCESS;
            }), line("novaeng.orbital_framework_launch_site.recipe.1"), line("tooltip.novaeng_core.dyson_link")).build();
    }

    private static RecipeBuilder launch(int tier) {
        return add(new RecipeBuilder(id("orbital_framework_launch_site/framework_" + tier), 600)
                .energy(ENERGY, 0, 10_000_000L << (tier - 1), 0, 0)
                .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() == RecipeEvent.Phase.PRE ? checkLaunch(event, tier) : ProcessResult.SUCCESS)
                .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> checkLaunch(event, tier)), line("novaeng.orbital_framework_launch_site.recipe.2", tier), line("novaeng.orbital_framework_launch_site.recipe.3"),
            line("new.orbital_framework_launch_site.tooltip2"));
    }

    private static ProcessResult checkLaunch(RecipeEvent event, int tier) {
        var link = DysonLink.get(event.machine());
        var orbit = link.orbit(false);
        if (orbit == null) return new ProcessResult.Blocked("novaeng.dyson.failed.7");
        if (!link.channel()) return new ProcessResult.Blocked("novaeng.dyson.failed.12");
        return orbit.upgrade(tier, event instanceof RecipeFinishEvent ? event : null, link)
            ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.dyson.failed.13");
    }
}
