package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEItems;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.circulation_networks.registry.CFNItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import crazypants.enderio.endergy.init.EndergyObject;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudTransmitterMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import nc.init.NCItems;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonCloudTransmitterRecipes {
    private static final ResourceLocation RESOURCES = id("dyson_cloud_transmitter/resources");

    private DysonCloudTransmitterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        if (!Loader.isModLoaded("super_solar_panels")) {
            register(event, new DefaultRecipePool(DysonCloudTransmitterMachine.POOL_ID, DysonCloudTransmitterMachine.TITLE, ObjectLists.emptyList()));
            return;
        }
        var launch = new RecipeBuilder(id("dyson_cloud_transmitter/launch"), 1_800)
            .energy(id("dyson_cloud_transmitter/energy"), 0, 10_000_000, 0, 0)
            .addInput(RESOURCES, item(ItemName.crafting.getInstance(), 15, 64))
            .addInput(RESOURCES, RegistryPackItems.CARBON_NANOTUBE.genericStack(48))
            .addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 64))
            .addInput(RESOURCES, item(ItemCraftingManager.nano_living_metal, 0, 64))
            .addInput(RESOURCES, item(NCItems.gem, 5, 64))
            .addInput(RESOURCES, item("super_solar_panels:crafting", 17, 32))
            .addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 32))
            .addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 32))
            .addInput(RESOURCES, item(ItemCraftingManager.living_circuit, 0, 16))
            .addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 2))
            .addInput(RESOURCES, RegistryPackItems.GENERAL_DATA_CARD.genericStack(1))
            .addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1))
            .addOutput(RESOURCES, DysonCloudEnergyReceiverRecipes.card(1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, check -> {
                if (check.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                return check.machine().lifecycle().host().identity().dimension() == -2 ? ProcessResult.SUCCESS
                    : new ProcessResult.Blocked("novaeng.dyson.jei.station");
            });
        register(event, new DefaultRecipePool(DysonCloudTransmitterMachine.POOL_ID, DysonCloudTransmitterMachine.TITLE,
            ObjectLists.singleton(add(launch, line("novaeng.dyson.jei.station")).build())));
    }
}
