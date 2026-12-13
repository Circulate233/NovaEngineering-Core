package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.NeutronParticleCrystalMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronParticleCrystalRecipes {
    private static final ResourceLocation RESOURCES = id("neutron_particle_crystal/resources");
    private static final ResourceLocation ENERGY = id("neutron_particle_crystal/energy");

    private NeutronParticleCrystalRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        if (Loader.isModLoaded("super_solar_panels")) addRecipes(recipes);
        register(event, new DefaultRecipePool(NeutronParticleCrystalMachine.POOL_ID, "tile.novaeng_core.neutron_particle_crystal.name", recipes));
    }

    private static void addRecipes(ObjectArrayList<MachineRecipe> recipes) {
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("neutron_particle_crystal/neutron_1"), 20);
        builder.energy(ENERGY, 0, 20000000, 0, 0);
        builder.addRequirement(presence("neutron_particle_crystal/presence_2", RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1)));
        builder.addOutput(RESOURCES, fluid("neutron", 20));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("neutron_particle_crystal/neutron_2"), 20);
        builder.energy(ENERGY, 0, 80000000, 0, 0);
        builder.addRequirement(presence("neutron_particle_crystal/presence_2", RegistryPackItems.PROGRAMMING_CIRCUIT_B.genericStack(1)));
        builder.addOutput(RESOURCES, fluid("neutron", 80));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("neutron_particle_crystal/neutron_3"), 20);
        builder.energy(ENERGY, 0, 320000000, 0, 0);
        builder.addRequirement(presence("neutron_particle_crystal/presence_2", RegistryPackItems.PROGRAMMING_CIRCUIT_C.genericStack(1)));
        builder.addOutput(RESOURCES, fluid("neutron", 320));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("neutron_particle_crystal/neutron_4"), 20);
        builder.energy(ENERGY, 0, 640000000, 0, 0);
        builder.addRequirement(presence("neutron_particle_crystal/presence_2", RegistryPackItems.PROGRAMMING_CIRCUIT_D.genericStack(1)));
        builder.addOutput(RESOURCES, fluid("neutron", 640));
        recipe = builder.build();
        recipes.add(recipe);
    }
}
