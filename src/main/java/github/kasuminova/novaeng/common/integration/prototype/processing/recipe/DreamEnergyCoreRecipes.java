package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifiers;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DreamEnergyCoreMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DreamEnergyCoreRecipes {
    private static final int ACCELERATION_MULTIPLIER = 4;
    private static final PortalRecipe[] PORTAL_RECIPES = {
        new PortalRecipe(Item.getItemFromBlock(ModBlocks.livingwood), 0, 1, Item.getItemFromBlock(ModBlocks.dreamwood), 0, 50_000_000),
        new PortalRecipe(Item.getItemFromBlock(ModBlocks.storage), 0, 2, Item.getItemFromBlock(ModBlocks.storage), 2, 450_000_000),
        new PortalRecipe(Item.getItemFromBlock(ModBlocks.storage), 3, 1, Item.getItemFromBlock(ModBlocks.storage), 4, 900_000_000),
        new PortalRecipe(ModItems.manaResource, 0, 2, ModItems.manaResource, 7, 50_000_000),
        new PortalRecipe(ModItems.manaResource, 1, 1, ModItems.manaResource, 8, 50_000_000),
        new PortalRecipe(ModItems.manaResource, 2, 1, ModItems.manaResource, 9, 100_000_000),
        new PortalRecipe(Items.QUARTZ, 0, 1, ModItems.quartz, 5, 50_000_000),
        new PortalRecipe(Item.getItemFromBlock(ModBlocks.manaGlass), 0, 1, Item.getItemFromBlock(ModBlocks.elfGlass), 0, 50_000_000)
    };
    private static final CrystalRecipe[] CRYSTAL_RECIPES = {
        new CrystalRecipe(WizardryItems.magic_crystal, RegistryPackItems.MANA_CRYSTAL_1, 200, 20_000_000),
        new CrystalRecipe(RegistryPackItems.MANA_CRYSTAL_1.item(), RegistryPackItems.MANA_CRYSTAL_2, 400, 200_000_000),
        new CrystalRecipe(RegistryPackItems.MANA_CRYSTAL_2.item(), RegistryPackItems.MANA_CRYSTAL_3, 800, 1_500_000_000)
    };

    private DreamEnergyCoreRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(transfer(true));
        recipes.add(transfer(false));
        var resources = id("dream_energy_core/resources");
        for (int i = 0; i < PORTAL_RECIPES.length; i++) {
            var recipe = PORTAL_RECIPES[i];
            var builder = crafting("alfheim_portal_" + (i + 3), 5, 100000000000000L, recipe.energy(), false);
            builder.recipeGroups(ObjectSets.singleton(DreamEnergyCoreMachine.FAIRY))
                   .addInput(resources, item(recipe.input(), recipe.inputMeta(), recipe.amount()))
                   .addOutput(resources, item(recipe.output(), recipe.outputMeta(), 1));
            recipes.add(builder.build());
        }
        var small = crafting("energy_crystal_small", 400, 1000000000000000L, 200_000_000, true);
        ore(small, id("dream_energy_core/resources"), "itemVibrantCrystal", 16);
        small.addOutput(id("dream_energy_core/resources"), RegistryPackItems.CHARGING_CRYSTAL.genericStack(1));
        recipes.add(small.build());
        recipes.add(crafting("energy_crystal_large", 1800, 10000000000000000L, 500_000_000_000L, true)
            .addInput(id("dream_energy_core/resources"), RegistryPackItems.CHARGING_CRYSTAL.genericStack(4))
            .addOutput(id("dream_energy_core/resources"), RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(1)).build());
        for (int tier = 1; tier <= CRYSTAL_RECIPES.length; tier++) {
            var recipe = CRYSTAL_RECIPES[tier - 1];
            var builder = crafting("energy_core_mana_crystal_v" + tier, recipe.duration(), 50000000000000000L, recipe.energy(), true);
            builder.addInput(id("dream_energy_core/resources"),
                item(recipe.input(), 0, 1));
            if (tier > 1)
                ore(builder, id("dream_energy_core/resources"), tier == 2 ? "elvenDragonstone" : "eternalLifeEssence", 1);
            builder.addOutput(id("dream_energy_core/resources"), recipe.output().genericStack(1));
            recipes.add(builder.build());
        }
        register(event, new DefaultRecipePool(DreamEnergyCoreMachine.POOL_ID, "tile.novaeng_core.dream_energy_core.name", recipes));
    }

    private static MachineRecipe transfer(boolean receive) {
        var name = receive ? "receive" : "extract";
        var group = receive ? DreamEnergyCoreMachine.RECEIVE : DreamEnergyCoreMachine.EXTRACT;
        return new RecipeBuilder(id("dream_energy_core/" + name), 1)
            .recipeGroups(ObjectSets.singleton(group)).parallelismSelection(RecipeParallelismSelection.fixed(1))
            .addRequirement(DreamEnergyRequirement.TYPE.requirement(id("dream_energy_core/" + name + "/buffer"),
                new DreamEnergyRequirement(0, 0, receive ? 1 : -1, false))).build();
    }

    private static RecipeBuilder crafting(String name, int duration, long threshold, long cost, boolean accelerate) {
        var builder = new RecipeBuilder(id("dream_energy_core/" + name), duration)
            .recipeGroups(ObjectSets.singleton(DreamEnergyCoreMachine.MANA));
        if (accelerate) {
            var candidate = DreamEnergyRequirement.TYPE.requirement(id("dream_energy_core/" + name + "/acceleration_threshold"),
                new DreamEnergyRequirement(200_000_000_000_000_001L, 0, 0, false));
            builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("dream_energy_core/" + name + "/acceleration"),
                new SelectiveRequirement(ObjectLists.singleton(candidate),
                    ObjectLists.singleton(SelectiveModifiers.processSpeedMultiplier(id("dream_energy_core/charged_speed"), "charged_speed", ACCELERATION_MULTIPLIER)))));
        }
        return builder.addRequirement(DreamEnergyRequirement.TYPE.requirement(id("dream_energy_core/" + name + "/buffer"),
            new DreamEnergyRequirement(threshold, cost, 0, true)));
    }

    private record PortalRecipe(Item input, int inputMeta, int amount, Item output, int outputMeta, long energy) {
    }

    private record CrystalRecipe(Item input, ItemDefinition<?> output, int duration, long energy) {
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Displays {
        private Displays() {
        }

        @SubscribeEvent
        public static void register(RecipePoolJeiRegistrationEvent event) {
            event.displays().register(DreamEnergyRequirement.TYPE, (_, requirement, display) -> {
                var buffer = requirement.payload();
                if (buffer.transfer() != 0) {
                    String key = buffer.transfer() > 0 ? "novaeng.dream_energy_core.jei.receive" : "novaeng.dream_energy_core.jei.extract";
                    display.information(JeiRecipeDisplay.Text.of(() -> key));
                } else if (buffer.cost() == 0) {
                    display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.dream_energy_core.jei.acceleration",
                        buffer.threshold(), ACCELERATION_MULTIPLIER));
                } else {
                    display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.dream_energy_core.jei.cost", buffer.cost()));
                    display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.dream_energy_core.jei.threshold", buffer.threshold()));
                    if (buffer.upgrade()) {
                        display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.dream_energy_core.jei.upgrade"));
                    }
                }
            });
        }
    }
}
