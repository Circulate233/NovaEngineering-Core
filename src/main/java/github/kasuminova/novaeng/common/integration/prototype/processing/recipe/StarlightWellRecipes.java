package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.meteor.extrabotany.common.item.ModItems;
import com.windanesz.ancientspellcraft.registry.ASItems;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.StarlightWellMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StarlightWellRecipes {

    private StarlightWellRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        {
            var builder = new RecipeBuilder(id("starlight_well/well_lava_netherrack"), 10);
            var material = new RecipeBuilder(id("starlight_well/well_lava_netherrack/input"), 0);
            ore(material, id("starlight_well/well_lava_netherrack/input"), "netherrack", 1);
            builder.addRequirement(chanceInput(id("starlight_well/well_lava_netherrack/input"), material.resources(id("starlight_well/well_lava_netherrack/input")), 90));
            builder.addOutputPerTick(id("starlight_well/well_lava_netherrack/output"), fluid("lava", 5));
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_lava_magma"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_lava_magma/input"), 0);
            ore(material, id("starlight_well/well_lava_magma/input"), "blockMagma", 1);
            builder.addRequirement(chanceInput(id("starlight_well/well_lava_magma/input"), material.resources(id("starlight_well/well_lava_magma/input")), 50));
            builder.addOutputPerTick(id("starlight_well/well_lava_magma/output"), fluid("lava", 20));
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_aquamarine"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_aquamarine/input"), 0);
            ore(material, id("starlight_well/well_aquamarine/input"), "gemAquamarine", 1);
            builder.addRequirement(chanceInput(id("starlight_well/well_aquamarine/input"), material.resources(id("starlight_well/well_aquamarine/input")), 15));
            builder.addOutputPerTick(id("starlight_well/well_aquamarine/output"), fluid("astralsorcery.liquidstarlight", 15));
            amplifier(builder, "well_aquamarine/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_aquamarine/output"), 2);
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_resonating"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_resonating/input"), 0);
            itemInput(material, id("starlight_well/well_resonating/input"), item(ItemsAS.craftingComponent, 4, 1));
            builder.addRequirement(chanceInput(id("starlight_well/well_resonating/input"), material.resources(id("starlight_well/well_resonating/input")), 10));
            builder.addOutputPerTick(id("starlight_well/well_resonating/output"), fluid("astralsorcery.liquidstarlight", 20));
            amplifier(builder, "well_resonating/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_resonating/output"), 2);
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_rock"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_rock/input"), 0);
            itemInput(material, id("starlight_well/well_rock/input"), item(ItemsAS.rockCrystal, 0, 1));
            builder.addRequirement(chanceInput(id("starlight_well/well_rock/input"), material.resources(id("starlight_well/well_rock/input")), 4));
            builder.addOutputPerTick(id("starlight_well/well_rock/output"), fluid("astralsorcery.liquidstarlight", 10));
            amplifier(builder, "well_rock/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_rock/output"), 2);
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_celestial"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_celestial/input"), 0);
            itemInput(material, id("starlight_well/well_celestial/input"), item(ItemsAS.celestialCrystal, 0, 1));
            builder.addRequirement(chanceInput(id("starlight_well/well_celestial/input"), material.resources(id("starlight_well/well_celestial/input")), 2.5));
            builder.addOutputPerTick(id("starlight_well/well_celestial/output"), fluid("astralsorcery.liquidstarlight", 25));
            amplifier(builder, "well_celestial/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_celestial/output"), 2);
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_manadiamond"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_manadiamond/input"), 0);
            ore(material, id("starlight_well/well_manadiamond/input"), "manaDiamond", 1);
            builder.addRequirement(chanceInput(id("starlight_well/well_manadiamond/input"), material.resources(id("starlight_well/well_manadiamond/input")), 5));
            builder.addOutputPerTick(id("starlight_well/well_manadiamond/output"), fluid("astralsorcery.liquidstarlight", 25));
            amplifier(builder, "well_manadiamond/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_manadiamond/output"), 2);
            recipes.add(builder.build());
        }
        {
            var builder = new RecipeBuilder(id("starlight_well/well_hero"), 150);
            var material = new RecipeBuilder(id("starlight_well/well_hero/input"), 0);
            itemInput(material, id("starlight_well/well_hero/input"), item(ModItems.material, 3, 1));
            builder.addRequirement(chanceInput(id("starlight_well/well_hero/input"), material.resources(id("starlight_well/well_hero/input")), 0.5));
            builder.addOutputPerTick(id("starlight_well/well_hero/output"), fluid("astralsorcery.liquidstarlight", 75));
            amplifier(builder, "well_hero/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_hero/output"), 2);
            recipes.add(builder.build());
        }
        var builder = new RecipeBuilder(id("starlight_well/well_astral_diamond"), 150);
        var material = new RecipeBuilder(id("starlight_well/well_astral_diamond/input"), 0);
        itemInput(material, id("starlight_well/well_astral_diamond/input"), item(WizardryItems.astral_diamond, 0, 1));
        builder.addRequirement(chanceInput(id("starlight_well/well_astral_diamond/input"), material.resources(id("starlight_well/well_astral_diamond/input")), 0.25));
        builder.addOutputPerTick(id("starlight_well/well_astral_diamond/output"), fluid("astralsorcery.liquidstarlight", 35));
        amplifier(builder, "well_astral_diamond/lens", item(ItemsAS.coloredLens, 6, 1), id("starlight_well/well_astral_diamond/output"), 2);
        amplifier(builder, "well_astral_diamond/diamond", item(ASItems.astral_diamond_charged, 0, 1), id("starlight_well/well_astral_diamond/output"), 3);
        recipes.add(builder.build());
        register(event, new DefaultRecipePool(StarlightWellMachine.POOL_ID, "tile.novaeng_core.starlight_well.name", recipes));
    }

    private static RecipeRequirement<ResourceRequirement> chanceInput(ResourceLocation name, ResourceRequirement base, double percent) {
        return RecipeRequirements.RESOURCES.requirement(name, new ResourceRequirement(base.inputs(), base.inputsPerTick(),
            base.outputsPerTick(), base.outputs(), base.voidExcessOutputs(), new ResourceChance(percent, null),
            base.randomOutputs(), base.fuzzyInputs(), base.dynamicInputs(), base.inputAllocation()));
    }

    @SuppressWarnings("unchecked")
    private static void amplifier(RecipeBuilder builder, String name, GenericStack catalyst, ResourceLocation outputId, double factor) {
        var target = (RecipeRequirement<ResourceRequirement>) builder.requirements().stream()
                                                                     .filter(requirement -> requirement.id().equals(outputId)).findFirst().orElseThrow();
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("starlight_well/" + name),
            new SelectiveRequirement(ObjectLists.singleton(presence("starlight_well/" + name + "/catalyst", catalyst)),
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("starlight_well/" + name + "/amplify"), CallbackThread.ASYNC, context -> {
                    var current = RecipeOverlays.getOrCreate(context.process()).resolve(target).payload();
                    var rates = new ObjectArrayList<GenericStack>();
                    for (var stack : current.outputsPerTick()) {
                        rates.add(new GenericStack(stack.what(), Math.round(stack.amount() * factor)));
                    }
                    context.putRequirementOverlay(target, name, RecipeOverlayTypes.RESOURCE_IO,
                        new ResourceRequirementPatch(null, null, rates, null, -1));
                })))));
    }
}
