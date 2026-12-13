package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEBlocks;
import com.blakebr0.extendedcrafting.item.ModItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.sosnitzka.taiga.Blocks;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhasePlanetTractionTowerMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PhasePlanetTractionTowerRecipes {
    private static final ResourceLocation ENERGY = id("phase_planet_traction_tower/energy");
    private static final ResourceLocation RESOURCES = id("phase_planet_traction_tower/resources");

    private PhasePlanetTractionTowerRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var night = recipe("tower_working")
            .addRequirement(EnvironmentConditions.night(id("phase_planet_traction_tower/night")))
            .build();
        var horologium = recipe("tower_working_horologium")
            .addRequirement(presence("phase_planet_traction_tower/horologium",
                RegistryPackItems.HOROLOGIUM_STAR_MAP.genericStack(1)))
            .build();

        compute(event, night, 12);
        compute(event, horologium, 12);
        register(event, new DefaultRecipePool(PhasePlanetTractionTowerMachine.POOL_ID, PhasePlanetTractionTowerMachine.TITLE,
            ObjectList.of(night, horologium)));
    }

    private static RecipeBuilder recipe(String name) {
        return new RecipeBuilder(id("phase_planet_traction_tower/" + name), 576)
            .energy(ENERGY, 0, 160_000, 0, 0)
            .addRequirement(presence("phase_planet_traction_tower/monoceros",
                RegistryPackItems.MONOCEROS_STAR_MAP.genericStack(1)))
            .addRequirement(chancedInput(id("phase_planet_traction_tower/ender_material"),
                item(ModItems.itemMaterial, 40, 1), 12))
            .addOutput(RESOURCES, item(AEBlocks.SKY_STONE_BLOCK.block(), 0, 84))
            .addOutput(RESOURCES, item(Blocks.blockObsidiorite, 0, 18))
            .addRequirement(chancedOutput(id("phase_planet_traction_tower/sky_stone_bonus"),
                item(AEBlocks.SKY_STONE_BLOCK.block(), 0, 38), 42))
            .addRequirement(chancedOutput(id("phase_planet_traction_tower/sky_stone_rare"),
                item(AEBlocks.SKY_STONE_BLOCK.block(), 0, 18), 21))
            .addRequirement(chancedOutput(id("phase_planet_traction_tower/obsidiorite_bonus"),
                item(Blocks.blockObsidiorite, 0, 10), 42))
            .addRequirement(chancedOutput(id("phase_planet_traction_tower/obsidiorite_rare"),
                item(Blocks.blockObsidiorite, 0, 4), 21));
    }
}
