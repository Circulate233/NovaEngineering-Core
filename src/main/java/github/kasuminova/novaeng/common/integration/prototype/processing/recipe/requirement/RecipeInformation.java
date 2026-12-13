package github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement;

import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class RecipeInformation {
    private static final RecipeRequirementType<ObjectList<Line>> TYPE =
        new RecipeRequirementType<>(id("processing/recipe_information"), new RecipeRequirementSystem<>() {
        });

    private RecipeInformation() {
    }

    public static RecipeBuilder add(RecipeBuilder recipe, Line... lines) {
        var recipeId = recipe.id();
        var infoId = new ResourceLocation(recipeId.getNamespace(), recipeId.getPath() + "/information");
        return recipe.addRequirement(TYPE.requirement(infoId, ObjectList.of(lines)));
    }

    public static Line line(String key, Object... arguments) {
        return new Line(key, ObjectList.of(arguments));
    }

    public record Line(String key, ObjectList<Object> arguments) {
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Displays {
        private Displays() {
        }

        @SubscribeEvent
        public static void register(RecipePoolJeiRegistrationEvent event) {
            event.displays().register(TYPE, (_, requirement, display) -> {
                for (var line : requirement.payload()) {
                    display.information(new JeiRecipeDisplay.Text(line::key, line.arguments()));
                }
            });
        }
    }
}
