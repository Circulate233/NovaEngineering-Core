package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesBlocks;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.IridescentObservatoryMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import it.unimi.dsi.fastutil.objects.ObjectList;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class IridescentObservatoryRecipes {
    private static final ObjectList<ItemDefinition<?>> STAR_MAPS = ObjectList.of(
        RegistryPackItems.CORVUS_STAR_MAP, RegistryPackItems.BOOTES_STAR_MAP,
        RegistryPackItems.MONOCEROS_STAR_MAP, RegistryPackItems.LYRA_STAR_MAP,
        RegistryPackItems.FORNAX_STAR_MAP, RegistryPackItems.THUNDERBOLT_STAR_MAP);
    private static final ResourceLocation RESOURCES = id("iridescentobservatory/resources");
    private static final ResourceLocation ENERGY = id("iridescentobservatory/energy");
    private static final ResourceLocation NIGHT = id("iridescentobservatory/night");
    private static final ResourceLocation MOON = id("iridescentobservatory/moon");

    private IridescentObservatoryRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var monoceros = starMap(RegistryPackItems.MONOCEROS_STAR_MAP, 4)
            .addInput(RESOURCES, item(ModBlocks.storage, 4, 4))
            .addInput(RESOURCES, item(ModBlocks.storage, 2, 4));
        ore(monoceros, RESOURCES, "gemCrystalFlux", 64);
        ore(monoceros, RESOURCES, "blockPsiGem", 4);

        var bootes = starMap(RegistryPackItems.BOOTES_STAR_MAP, 3, 5)
            .addInput(RESOURCES, item(ModItems.grassSeeds, 0, 1));
        ore(bootes, RESOURCES, "treeSapling", 64);
        ore(bootes, RESOURCES, "dirt", 64);
        ore(bootes, RESOURCES, "wool", 64);

        var corvus = starMap(RegistryPackItems.CORVUS_STAR_MAP, 4);
        ore(corvus, RESOURCES, "blockDraconium", 64);
        ore(corvus, RESOURCES, "blockEmerald", 64);
        ore(corvus, RESOURCES, "blockOsmium", 64);
        ore(corvus, RESOURCES, "ingotTerrasteel", 1);

        var lyra = starMap(RegistryPackItems.LYRA_STAR_MAP, 2, 6)
            .addInput(RESOURCES, item(Blocks.SNOW, 0, 64));
        ore(lyra, RESOURCES, "blockPrismarineBrick", 64);
        ore(lyra, RESOURCES, "listAllfishraw", 64);
        ore(lyra, RESOURCES, "manaPearl", 1);

        var fornax = starMap(RegistryPackItems.FORNAX_STAR_MAP, 1, 7)
            .addInput(RESOURCES, item(Blocks.NETHER_BRICK, 0, 64));
        ore(fornax, RESOURCES, "obsidian", 64);
        ore(fornax, RESOURCES, "blockCoal", 64);

        var thunderbolt = starMap(RegistryPackItems.THUNDERBOLT_STAR_MAP, 0)
            .addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(64));
        ore(thunderbolt, RESOURCES, "elvenDragonstone", 1);

        var horologium = recipe("horologium", 6_000, 6_400)
            .addOutput(RESOURCES, RegistryPackItems.HOROLOGIUM_STAR_MAP.genericStack(1));
        for (var map : STAR_MAPS) {
            horologium.addRequirement(presence("iridescentobservatory/map_" + map.id().getPath(),
                map.genericStack(1)));
        }
        ore(horologium, RESOURCES, "ingotOrichalcos", 1);
        ore(horologium, RESOURCES, "paper", 1);

        var devour = recipe("medal_chaotic_devour", 3_000, 10_000)
            .addRequirement(EnvironmentConditions.moonPhase(MOON, 1, 2, 3))
            .addInput(RESOURCES, RegistryExtended.MEDAL_RADIANT.genericStack(3))
            .addInput(RESOURCES, item("jaopca:item_platedensewillowalloy", 0, 16))
            .addInput(RESOURCES, item(EnderUtilitiesBlocks.STORAGE_0, 6, 32))
            .addOutput(RESOURCES, RegistryExtended.MEDAL_CHAOTIC_DEVOUR.genericStack(2))
            .build();
        var invert = recipe("medal_chaotic_invert", 3_000, 10_000)
            .addRequirement(EnvironmentConditions.moonPhase(MOON, 0, 4))
            .addInput(RESOURCES, RegistryExtended.MEDAL_RADIANT.genericStack(3))
            .addInput(RESOURCES, item(ItemsAS.craftingComponent, 4, 64))
            .addInput(RESOURCES, item(DMLRegistry.ITEM_GLITCH_INGOT, 0, 32))
            .addOutput(RESOURCES, RegistryExtended.MEDAL_CHAOTIC_INVERT.genericStack(2))
            .build();

        register(event, new DefaultRecipePool(IridescentObservatoryMachine.POOL_ID, IridescentObservatoryMachine.TITLE,
            ObjectList.of(monoceros.build(), bootes.build(), corvus.build(), lyra.build(), fornax.build(),
                thunderbolt.build(), horologium.build(), devour, invert)));
    }

    private static RecipeBuilder starMap(ItemDefinition<?> map, int... moonPhases) {
        var builder = recipe(map.id().getPath().replace("_star_map", ""), 3_000, 6_400)
            .addRequirement(EnvironmentConditions.moonPhase(MOON, moonPhases))
            .addOutput(RESOURCES, map.genericStack(1));
        ore(builder, RESOURCES, "paper", 1);
        return builder;
    }

    private static RecipeBuilder recipe(String name, int duration, long energy) {
        return new RecipeBuilder(id("iridescentobservatory/" + name), duration)
            .addRequirement(EnvironmentConditions.time(NIGHT, 13_000, 23_999))
            .energy(ENERGY, 0, energy, 0, 0);
    }
}
