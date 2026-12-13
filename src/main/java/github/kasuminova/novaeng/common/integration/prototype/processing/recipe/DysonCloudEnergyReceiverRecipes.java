package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeOutputEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.matching.NamedResourceMatcher;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudEnergyReceiverMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.common.util.LocalizedItemText;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudEnergyReceiverMachine.ENERGY_PER_CLOUD;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudEnergyReceiverMachine.MAX_CLOUDS;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudEnergyReceiverMachine.clouds;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonCloudEnergyReceiverRecipes {
    private static final ResourceLocation RESOURCES = id("dyson_cloud_energy_receiver/resources");
    private static final ResourceLocation CARD = id("dyson_cloud_pos_data_card");
    private static final String CLOUD_AMOUNT = "dysonCloudAmount";

    private DysonCloudEnergyReceiverRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var generation = generation();
        compute(event, generation, 25);
        register(event, new DefaultRecipePool(DysonCloudEnergyReceiverMachine.POOL_ID, DysonCloudEnergyReceiverMachine.TITLE,
            ObjectList.of(importData(), exportData(), generation)));
    }

    static GenericStack card(int amount) {
        return taggedItem(CARD.toString(), 0, 1, tag -> {
            tag.setInteger(CLOUD_AMOUNT, amount);
            var lore = new NBTTagList();
            lore.appendTag(LocalizedItemText.line("text.novaeng_core.dyson.cloud_amount", amount));
            var display = new NBTTagCompound();
            display.setTag(LocalizedItemText.LORE, lore);
            tag.setTag("display", display);
        });
    }

    private static int amount(AEKey key) {
        if (!(key instanceof AEItemKey item) || !CARD.equals(item.getItem().getRegistryName())) return 0;
        var tag = item.getReadOnlyStack().getTagCompound();
        return tag == null ? 0 : Math.max(0, tag.getInteger(CLOUD_AMOUNT));
    }

    private static int amount(List<GenericStack> stacks) {
        for (var stack : stacks) {
            int amount = amount(stack.what());
            if (amount > 0) return amount;
        }
        return 0;
    }

    private static MachineRecipe importData() {
        var card = card(1);
        var matcher = new NamedResourceMatcher(id("dyson_cloud_energy_receiver/populated_card"), (key, _) -> amount(key) > 0);
        var input = new DynamicInputGroup(matcher, card.what(), 1, ObjectLists.singleton(card.what()), Integer.MAX_VALUE);
        var builder = new RecipeBuilder(id("dyson_cloud_energy_receiver/import"), 20)
            .addRequirement(RecipeRequirements.RESOURCES.requirement(RESOURCES, new ResourceRequirement(
                ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.singleton(card),
                false, ResourceChance.ALWAYS, null, ObjectLists.emptyList(), ObjectLists.singleton(input))))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE
                || clouds(event.machine()).amount() < MAX_CLOUDS ? ProcessResult.SUCCESS
                : new ProcessResult.Blocked("novaeng.dyson.cloud_capacity"));
        builder.onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, event -> {
            int excess = amount(event.inputs()) - (MAX_CLOUDS - clouds(event.machine()).amount());
            event.outputs().set(0, excess > 0 ? card(excess) : RegistryPackItems.GENERAL_DATA_CARD.genericStack(1));
        });
        builder.onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
            if (event.phase() == RecipeEvent.Phase.POST) {
                int count = amount(event.inputs());
                afterCommit(event, () -> clouds(event.machine()).insert(count));
            }
            return ProcessResult.SUCCESS;
        });
        return add(builder, line("novaeng.dyson.jei.import_clouds", MAX_CLOUDS)).build();
    }

    private static MachineRecipe exportData() {
        var builder = new RecipeBuilder(id("dyson_cloud_energy_receiver/export"), 20)
            .addInput(RESOURCES, RegistryPackItems.GENERAL_DATA_CARD.genericStack(1))
            .addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1))
            .addOutput(RESOURCES, card(1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, DysonCloudEnergyReceiverRecipes::requireClouds);
        builder.onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, event -> event.outputs().set(0, card(clouds(event.machine()).amount())));
        builder.onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
            if (event.phase() == RecipeEvent.Phase.POST) afterCommit(event, clouds(event.machine())::clear);
            return ProcessResult.SUCCESS;
        });
        return add(builder, line("novaeng.dyson.jei.export_clouds")).build();
    }

    private static MachineRecipe generation() {
        var energy = RecipeRequirements.ENERGY.requirement(id("dyson_cloud_energy_receiver/energy"),
            new EnergyRequirement(0, 0, ENERGY_PER_CLOUD, 0, false));
        var builder = new RecipeBuilder(id("dyson_cloud_energy_receiver/generation"), 200)
            .addRequirement(energy).onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, DysonCloudEnergyReceiverRecipes::requireClouds)
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                energyRate(event, energy, "clouds", -1, ENERGY_PER_CLOUD * clouds(event.machine()).amount());
                return ProcessResult.SUCCESS;
            });
        return add(builder, line("novaeng.dyson.jei.cloud_power", ENERGY_PER_CLOUD)).build();
    }

    private static ProcessResult requireClouds(RecipeCheckEvent event) {
        return event.phase() != RecipeEvent.Phase.PRE || clouds(event.machine()).amount() > 0
            ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.dyson.cloud_empty");
    }
}
