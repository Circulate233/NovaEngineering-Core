package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.probability.WeightedSampling;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RandomOutputPool;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.NeutronAccretionPlateMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import morph.avaritia.init.ModItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronAccretionPlateRecipes {
    private static final ResourceLocation HEIGHT = id("neutron_accretion_plate/height");
    private static final ResourceLocation OUTPUT = id("neutron_accretion_plate/dust");

    private NeutronAccretionPlateRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(NeutronAccretionPlateMachine.POOL_ID, NeutronAccretionPlateMachine.TITLE,
            ObjectList.of(
                recipe("base", -64, 100, 1),
                recipe("height_101", 101, 150, 1.25),
                recipe("height_151", 151, 200, 1.5),
                recipe("height_201", 201, 230, 1.75),
                recipe("height_231", 231, 319, 2))));
    }

    private static MachineRecipe recipe(String name, int minimumHeight, int maximumHeight, double multiplier) {
        var quantities = new ObjectArrayList<WeightedSampling.Weighted<GenericStack>>(4);
        for (int amount = 1; amount <= 4; amount++) {
            quantities.add(new WeightedSampling.Weighted<>(
                item(ModItems.resource, 2, Math.round(amount * multiplier)), 1));
        }
        return new RecipeBuilder(id("neutron_accretion_plate/" + name), 30)
            .addRequirement(EnvironmentConditions.height(HEIGHT, minimumHeight, maximumHeight))
            .addRequirement(RecipeRequirements.RESOURCES.requirement(OUTPUT,
                new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                    ObjectLists.emptyList(), false, ResourceChance.ALWAYS,
                    new RandomOutputPool(quantities, 1))))
            .build();
    }
}
