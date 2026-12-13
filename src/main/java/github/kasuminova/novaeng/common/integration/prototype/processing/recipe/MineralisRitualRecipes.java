package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEItems;
import cofh.thermalfoundation.init.TFBlocks;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.machine.attribute.AttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.NumericAttributeModifier;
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
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifiers;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MineralisRitualMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mcjty.rftools.blocks.ModBlocks;
import mcjty.rftools.items.ModItems;
import mekanism.common.MekanismBlocks;
import nc.init.NCBlocks;
import net.lrsoft.mets.manager.BlockManager;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerCommons;
import xy177.farmersfuturedelight.common.registry.FFDBlocks;

import java.util.List;

import static com.sosnitzka.taiga.Blocks.abyssumOre;
import static com.sosnitzka.taiga.Blocks.auroriumOre;
import static com.sosnitzka.taiga.Blocks.duraniteOre;
import static com.sosnitzka.taiga.Blocks.eezoOre;
import static com.sosnitzka.taiga.Blocks.jauxumOre;
import static com.sosnitzka.taiga.Blocks.karmesineOre;
import static com.sosnitzka.taiga.Blocks.osramOre;
import static com.sosnitzka.taiga.Blocks.oviumOre;
import static com.sosnitzka.taiga.Blocks.palladiumOre;
import static com.sosnitzka.taiga.Blocks.prometheumOre;
import static com.sosnitzka.taiga.Blocks.tiberiumOre;
import static com.sosnitzka.taiga.Blocks.uruOre;
import static com.sosnitzka.taiga.Blocks.valyriumOre;
import static com.sosnitzka.taiga.Blocks.vibraniumOre;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MineralisRitualRecipes {
    private MineralisRitualRecipes() {
    }

    private static OreInput oreInput(String name, long amount) {
        return new OreInput(name, amount);
    }

    private static ChanceInput chanceInput(GenericStack stack, double chance) {
        return new ChanceInput(stack, chance);
    }

    private static Output output(GenericStack stack, double chance) {
        return new Output(stack, chance);
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();

        recipes.add(recipe(event, "mineralis_iron", 100,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("oreIron", 8)), ObjectLists.emptyList(), ObjectLists.emptyList(),
            ObjectArrayList.of(
                output(item(BlocksAS.customOre, 1, 7), 1.0),
                output(item(BlocksAS.customOre, 1, 1), 0.99),
                output(item(ItemsAS.craftingComponent, 2, 4), 0.5)),
            false, 0, 0));

        recipes.add(recipe(event, "mineralis_0", 60,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("stone", 16)),
            ObjectArrayList.of(chanceInput(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1), 0.002)),
            ObjectArrayList.of(RegistryPackItems.PROGRAMMING_CIRCUIT_0.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(Blocks.IRON_ORE, 0, 2), 0.95),
                output(item(Blocks.COAL_ORE, 0, 2), 0.98),
                output(item(Blocks.GOLD_ORE, 0, 2), 0.75),
                output(item(Blocks.REDSTONE_ORE, 0, 3), 0.75),
                output(item(Blocks.DIAMOND_ORE, 0, 2), 0.55),
                output(item(Blocks.EMERALD_ORE, 0, 2), 0.4),
                output(item(Blocks.LAPIS_ORE, 0, 2), 0.62),
                output(item(RegistryExtended.WILLOWALLOY_ORE, 0, 1), 0.42)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_0_un", 60,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 80)), ObjectArrayList.of(oreInput("stone", 16)), ObjectLists.emptyList(),
            ObjectArrayList.of(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1),
                RegistryPackItems.PROGRAMMING_CIRCUIT_0.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(Blocks.IRON_ORE, 0, 2), 0.95),
                output(item(Blocks.COAL_ORE, 0, 2), 0.98),
                output(item(Blocks.GOLD_ORE, 0, 2), 0.75),
                output(item(Blocks.REDSTONE_ORE, 0, 3), 0.75),
                output(item(Blocks.DIAMOND_ORE, 0, 2), 0.55),
                output(item(Blocks.EMERALD_ORE, 0, 2), 0.4),
                output(item(Blocks.LAPIS_ORE, 0, 2), 0.62),
                output(item(RegistryExtended.WILLOWALLOY_ORE, 0, 1), 0.42)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_A", 120,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("stone", 32)),
            ObjectArrayList.of(chanceInput(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1), 0.002)),
            ObjectArrayList.of(RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(AEItems.CERTUS_QUARTZ_CRYSTAL, 0, 3), 0.85),
                output(item(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 0, 1), 0.35),
                output(item(MekanismBlocks.OreBlock, 0, 3), 0.9),
                output(item(MekanismBlocks.OreBlock, 1, 2), 0.85),
                output(item(MekanismBlocks.OreBlock, 2, 2), 0.8),
                output(item(MekanismBlocks.OreBlock, 3, 2), 0.5),
                output(item(MekanismBlocks.OreBlock, 4, 2), 0.8),
                output(item(MekanismBlocks.OreBlock, 5, 1), 0.42),
                output(item(NCBlocks.ore, 3, 2), 0.63),
                output(item(NCBlocks.ore, 5, 2), 0.7),
                output(item(NCBlocks.ore, 6, 2), 0.7),
                output(item(NCBlocks.ore, 7, 2), 0.7),
                output(item(TFBlocks.blockOre, 4, 2), 0.85),
                output(item(TFBlocks.blockOre, 5, 2), 0.65),
                output(item(TFBlocks.blockOreFluid, 2, 2), 0.7)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_A_un", 120,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 120)), ObjectArrayList.of(oreInput("stone", 32)), ObjectLists.emptyList(),
            ObjectArrayList.of(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1),
                RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(AEItems.CERTUS_QUARTZ_CRYSTAL, 0, 3), 0.85),
                output(item(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 0, 1), 0.35),
                output(item(MekanismBlocks.OreBlock, 0, 3), 0.9),
                output(item(MekanismBlocks.OreBlock, 1, 2), 0.85),
                output(item(MekanismBlocks.OreBlock, 2, 2), 0.8),
                output(item(MekanismBlocks.OreBlock, 3, 2), 0.5),
                output(item(MekanismBlocks.OreBlock, 4, 2), 0.8),
                output(item(MekanismBlocks.OreBlock, 5, 1), 0.42),
                output(item(NCBlocks.ore, 3, 2), 0.63),
                output(item(NCBlocks.ore, 5, 2), 0.7),
                output(item(NCBlocks.ore, 6, 2), 0.7),
                output(item(NCBlocks.ore, 7, 2), 0.7),
                output(item(TFBlocks.blockOre, 4, 2), 0.85),
                output(item(TFBlocks.blockOre, 5, 2), 0.65),
                output(item(TFBlocks.blockOreFluid, 2, 2), 0.7)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_B", 300,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("stone", 36)),
            ObjectArrayList.of(chanceInput(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1), 0.002)),
            ObjectArrayList.of(RegistryPackItems.PROGRAMMING_CIRCUIT_B.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(DEFeatures.draconiumOre, 0, 2), 0.42),
                output(item(BlockManager.niobiumOre, 0, 2), 0.28),
                output(item(BlockManager.titaniumOre, 0, 2), 0.31),
                output(item(ModBlocks.dimensionalShardBlock, 0, 3), 0.56),
                output(item(TFBlocks.blockOre, 2, 3), 0.51),
                output(item(TFBlocks.blockOre, 6, 3), 0.43),
                output(item(TFBlocks.blockOre, 7, 3), 0.42)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_B_un", 300,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 180)), ObjectArrayList.of(oreInput("stone", 36)), ObjectLists.emptyList(),
            ObjectArrayList.of(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1),
                RegistryPackItems.PROGRAMMING_CIRCUIT_B.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(DEFeatures.draconiumOre, 0, 2), 0.42),
                output(item(BlockManager.niobiumOre, 0, 2), 0.28),
                output(item(BlockManager.titaniumOre, 0, 2), 0.31),
                output(item(ModBlocks.dimensionalShardBlock, 0, 3), 0.56),
                output(item(TFBlocks.blockOre, 2, 3), 0.51),
                output(item(TFBlocks.blockOre, 6, 3), 0.43),
                output(item(TFBlocks.blockOre, 7, 3), 0.42)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_C", 360,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("stone", 20)),
            ObjectArrayList.of(chanceInput(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1), 0.006)),
            ObjectArrayList.of(RegistryPackItems.PROGRAMMING_CIRCUIT_C.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(vibraniumOre, 0, 2), 0.19),
                output(item(karmesineOre, 0, 2), 0.27),
                output(item(oviumOre, 0, 2), 0.27),
                output(item(jauxumOre, 0, 2), 0.27),
                output(item(eezoOre, 0, 2), 0.13)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_C_un", 360,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 240)), ObjectArrayList.of(oreInput("stone", 20)), ObjectLists.emptyList(),
            ObjectArrayList.of(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1),
                RegistryPackItems.PROGRAMMING_CIRCUIT_C.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(vibraniumOre, 0, 2), 0.19),
                output(item(karmesineOre, 0, 2), 0.27),
                output(item(oviumOre, 0, 2), 0.27),
                output(item(jauxumOre, 0, 2), 0.27),
                output(item(eezoOre, 0, 2), 0.13)),
            true, 0.66, 0));

        recipes.add(recipe(event, "mineralis_D", 360,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("netherrack", 36)),
            ObjectArrayList.of(chanceInput(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1), 0.006),
                chanceInput(item(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 140, 2), 0.01)),
            ObjectArrayList.of(RegistryPackItems.PROGRAMMING_CIRCUIT_D.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(FFDBlocks.ANCIENT_DEBRIS, 0, 2), 0.05),
                output(item(Blocks.QUARTZ_ORE, 0, 2), 0.81),
                output(item(DEFeatures.draconiumOre, 1, 2), 0.42),
                output(item(ModBlocks.dimensionalShardBlock, 1, 2), 0.56),
                output(item(TFBlocks.blockOreFluid, 3, 2), 0.71),
                output(item(tiberiumOre, 0, 2), 0.93),
                output(item(prometheumOre, 0, 2), 0.39),
                output(item(valyriumOre, 0, 2), 0.51),
                output(item(osramOre, 0, 2), 0.43),
                output(item(TinkerCommons.blockOre, 0, 2), 0.61),
                output(item(TinkerCommons.blockOre, 1, 2), 0.55)),
            true, 0.75, 0.001));

        recipes.add(recipe(event, "mineralis_D_un", 360,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 300)), ObjectArrayList.of(oreInput("netherrack", 36)),
            ObjectArrayList.of(chanceInput(item(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 140, 2), 0.01)),
            ObjectArrayList.of(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1),
                RegistryPackItems.PROGRAMMING_CIRCUIT_D.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(FFDBlocks.ANCIENT_DEBRIS, 0, 2), 0.05),
                output(item(Blocks.QUARTZ_ORE, 0, 2), 0.81),
                output(item(DEFeatures.draconiumOre, 1, 2), 0.42),
                output(item(ModBlocks.dimensionalShardBlock, 1, 2), 0.56),
                output(item(TFBlocks.blockOreFluid, 3, 2), 0.71),
                output(item(tiberiumOre, 0, 2), 0.93),
                output(item(prometheumOre, 0, 2), 0.39),
                output(item(valyriumOre, 0, 2), 0.51),
                output(item(osramOre, 0, 2), 0.43),
                output(item(TinkerCommons.blockOre, 0, 2), 0.61),
                output(item(TinkerCommons.blockOre, 1, 2), 0.55)),
            true, 0.75, 0.001));

        recipes.add(recipe(event, "mineralis_E", 720,
            ObjectLists.emptyList(), ObjectArrayList.of(oreInput("endstone", 32)),
            ObjectArrayList.of(chanceInput(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1), 0.01),
                chanceInput(item(ModItems.infusedEnderpearl, 0, 3), 0.15)),
            ObjectArrayList.of(RegistryPackItems.PROGRAMMING_CIRCUIT_E.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(DEFeatures.draconiumOre, 2, 2), 0.42),
                output(item(ModBlocks.dimensionalShardBlock, 2, 2), 0.56),
                output(item(TFBlocks.blockOreFluid, 4, 2), 0.85),
                output(item(auroriumOre, 0, 2), 0.13),
                output(item(duraniteOre, 0, 2), 0.29),
                output(item(palladiumOre, 0, 2), 0.31),
                output(item(uruOre, 0, 2), 0.37),
                output(item(abyssumOre, 0, 2), 0.25)),
            true, 0.75, 0.005));

        recipes.add(recipe(event, "mineralis_E_un", 720,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 480)), ObjectArrayList.of(oreInput("endstone", 32)),
            ObjectArrayList.of(chanceInput(item(ModItems.infusedEnderpearl, 0, 3), 0.15)),
            ObjectArrayList.of(RegistryExtended.MEDAL_RADIANT_AURIGA.genericStack(1),
                RegistryPackItems.PROGRAMMING_CIRCUIT_E.genericStack(1), RegistryPackItems.LYRA_STAR_MAP.genericStack(1)),
            ObjectArrayList.of(
                output(item(DEFeatures.draconiumOre, 2, 2), 0.42),
                output(item(ModBlocks.dimensionalShardBlock, 2, 2), 0.56),
                output(item(TFBlocks.blockOreFluid, 4, 2), 0.85),
                output(item(auroriumOre, 0, 2), 0.13),
                output(item(duraniteOre, 0, 2), 0.29),
                output(item(palladiumOre, 0, 2), 0.31),
                output(item(uruOre, 0, 2), 0.37),
                output(item(abyssumOre, 0, 2), 0.25)),
            true, 0.75, 0.005));

        recipes.add(recipe(event, "mineralis_aqua", 400,
            ObjectArrayList.of(fluid("astralsorcery.liquidstarlight", 200)), ObjectArrayList.of(oreInput("sand", 16)), ObjectLists.emptyList(), ObjectLists.emptyList(),
            ObjectArrayList.of(output(item(BlocksAS.customSandOre, 0, 8), 1.0)),
            false, 0, 0, item(ItemsAS.craftingComponent, 0, 1)));

        register(event, new DefaultRecipePool(MineralisRitualMachine.POOL_ID,
            "tile.novaeng_core.mineralis_ritual.name", recipes));
    }

    private static MachineRecipe recipe(RecipeRegistrationEvent event, String name, int duration,
                                        List<GenericStack> fixedInputs, List<OreInput> oreInputs,
                                        List<ChanceInput> chanceInputs, List<GenericStack> presenceInputs,
                                        List<Output> outputs, boolean ulteria, double horologiumDuration,
                                        double blackHoleChance) {
        return recipe(event, name, duration, fixedInputs, oreInputs, chanceInputs, presenceInputs, outputs,
            ulteria, horologiumDuration, blackHoleChance, null);
    }

    private static MachineRecipe recipe(RecipeRegistrationEvent event, String name, int duration,
                                        List<GenericStack> fixedInputs, List<OreInput> oreInputs,
                                        List<ChanceInput> chanceInputs, List<GenericStack> presenceInputs,
                                        List<Output> outputs, boolean ulteria, double horologiumDuration,
                                        double blackHoleChance, GenericStack extraCatalyst) {
        var builder = new RecipeBuilder(id("mineralis_ritual/" + name), duration);
        var outputRequirements = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>(outputs.size());

        for (int index = 0; index < outputs.size(); index++) {
            var output = outputs.get(index);
            double chancePercent = output.chance() * 100.0;
            ResourceLocation chanceAttribute = chancePercent < 100
                ? outputChanceAttribute(name, index) : null;
            var payload = new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(output.stack()), false, new ResourceChance(chancePercent, chanceAttribute), null);
            outputRequirements.add(RecipeRequirements.RESOURCES.requirement(
                id("mineralis_ritual/" + name + "/output/" + index), payload));
        }

        if (ulteria) builder.addRequirement(ulteriaSelector(name, outputRequirements));
        if (horologiumDuration > 0) {
            builder.addRequirement(speedSelector(name, "horologium", RegistryExtended.MEDAL_RADIANT_HOROLOGIUM.genericStack(1), horologiumDuration));
        }
        if (blackHoleChance > 0) {
            builder.addRequirement(blackHoleSelector(name, blackHoleChance, outputs));
        }
        if (extraCatalyst != null) {
            builder.addRequirement(speedSelector(name, "lens", extraCatalyst, 0.5));
        }

        var materialId = id("mineralis_ritual/" + name + "/materials");
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(materialId,
            new ResourceRequirement(fixedInputs, ObjectLists.emptyList())));
        for (var input : oreInputs) ore(builder, materialId, input.name(), input.amount());

        for (int index = 0; index < presenceInputs.size(); index++) {
            builder.addRequirement(presence("mineralis_ritual/" + name + "/presence/" + index, presenceInputs.get(index)));
        }
        for (int index = 0; index < chanceInputs.size(); index++) {
            var input = chanceInputs.get(index);
            var payload = new ResourceRequirement(ObjectLists.singleton(input.stack()), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.emptyList(), false, new ResourceChance(input.chance() * 100.0, null), null);
            builder.addRequirement(RecipeRequirements.RESOURCES.requirement(
                id("mineralis_ritual/" + name + "/input_chance/" + index), payload));
        }
        for (var requirement : outputRequirements) builder.addRequirement(requirement);

        var recipe = builder.build();
        research(event, recipe, "mineralis_ritual");
        return recipe;
    }

    private static RecipeRequirement<SelectiveRequirement> ulteriaSelector(
        String name, List<RecipeRequirement<ResourceRequirement>> outputRequirements) {
        var modifier = new SelectiveModifierDescriptor(id("mineralis_ritual/" + name + "/modifier/ulteria"), CallbackThread.ASYNC, context -> {
            var overlays = RecipeOverlays.getOrCreate(context.process());
            for (int index = 0; index < outputRequirements.size(); index++) {
                var output = outputRequirements.get(index);
                var current = overlays.resolve(output).payload().outputs();
                var scaled = new ObjectArrayList<GenericStack>(current.size());
                for (var stack : current)
                    scaled.add(new GenericStack(stack.what(), Math.multiplyExact(stack.amount(), 2)));
                context.putRequirementOverlay(output, "mineralis_ritual/" + name + "/ulteria/output/" + index,
                    RecipeOverlayTypes.RESOURCE_IO, new ResourceRequirementPatch(null, null, null, scaled, -1));
            }
        });
        return selector(name, "ulteria", presence("mineralis_ritual/" + name + "/catalyst/ulteria",
            RegistryExtended.MEDAL_RADIANT_CHAMAELEON.genericStack(1)), modifier);
    }

    private static RecipeRequirement<SelectiveRequirement> speedSelector(String name, String key,
                                                                         GenericStack catalyst, double durationFactor) {
        var modifier = SelectiveModifiers.processSpeedMultiplier(
            id("mineralis_ritual/" + name + "/modifier/" + key),
            "mineralis_ritual_" + name + "_" + key + "_speed", 1.0 / durationFactor);
        return selector(name, key, presence("mineralis_ritual/" + name + "/catalyst/" + key, catalyst), modifier);
    }

    private static RecipeRequirement<SelectiveRequirement> blackHoleSelector(String name, double consumptionChance,
                                                                             List<Output> outputs) {
        var modifier = new SelectiveModifierDescriptor(id("mineralis_ritual/" + name + "/modifier/black_hole"), CallbackThread.ASYNC, context -> {
            for (int index = 0; index < outputs.size(); index++) {
                double baseChance = outputs.get(index).chance();
                if (baseChance <= 0 || baseChance >= 1) continue;
                double factor = Math.min(3.0, 1.0 / baseChance);
                context.putProcessAttributeModifier(outputChanceAttribute(name, index),
                    new NumericAttributeModifier("black_hole_" + name + "_output_" + index,
                        factor - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
            context.mulProcessSpeed("black_hole_" + name + "_speed", 5.0);
        });
        var stack = item(WizardryItems.charm_black_hole, 0, 1);
        var candidate = RecipeRequirements.RESOURCES.requirement(
            id("mineralis_ritual/" + name + "/catalyst/black_hole"),
            new ResourceRequirement(ObjectLists.singleton(stack), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.emptyList(), false, new ResourceChance(consumptionChance * 100.0, null), null));
        return selector(name, "black_hole", candidate, modifier);
    }

    private static RecipeRequirement<SelectiveRequirement> selector(String name, String key,
                                                                    RecipeRequirement<?> candidate,
                                                                    SelectiveModifierDescriptor modifier) {
        return RecipeRequirements.SELECTIVE.requirement(id("mineralis_ritual/" + name + "/selector/" + key),
            new SelectiveRequirement(ObjectLists.singleton(candidate), ObjectLists.singleton(modifier)));
    }

    private static ResourceLocation outputChanceAttribute(String recipe, int index) {
        return id("mineralis_ritual/" + recipe + "/output_chance/" + index);
    }

    private record OreInput(String name, long amount) {
    }

    private record ChanceInput(GenericStack stack, double chance) {
    }

    private record Output(GenericStack stack, double chance) {
    }
}
