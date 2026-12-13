package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MoltenCastingMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import morph.avaritia.init.ModItems;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerCommons;
import xyz.phanta.tconevo.init.TconEvoItems;

import static com.sosnitzka.taiga.Items.abyssumIngot;
import static com.sosnitzka.taiga.Items.adamantIngot;
import static com.sosnitzka.taiga.Items.astriumIngot;
import static com.sosnitzka.taiga.Items.auroriumIngot;
import static com.sosnitzka.taiga.Items.basaltIngot;
import static com.sosnitzka.taiga.Items.dilithiumIngot;
import static com.sosnitzka.taiga.Items.duraniteIngot;
import static com.sosnitzka.taiga.Items.dyoniteIngot;
import static com.sosnitzka.taiga.Items.eezoIngot;
import static com.sosnitzka.taiga.Items.fractumIngot;
import static com.sosnitzka.taiga.Items.ignitzIngot;
import static com.sosnitzka.taiga.Items.imperomiteIngot;
import static com.sosnitzka.taiga.Items.ioxIngot;
import static com.sosnitzka.taiga.Items.jauxumIngot;
import static com.sosnitzka.taiga.Items.karmesineIngot;
import static com.sosnitzka.taiga.Items.lumixIngot;
import static com.sosnitzka.taiga.Items.meteoriteIngot;
import static com.sosnitzka.taiga.Items.nihiliteIngot;
import static com.sosnitzka.taiga.Items.niobIngot;
import static com.sosnitzka.taiga.Items.nucleumIngot;
import static com.sosnitzka.taiga.Items.obsidioriteIngot;
import static com.sosnitzka.taiga.Items.osramIngot;
import static com.sosnitzka.taiga.Items.oviumIngot;
import static com.sosnitzka.taiga.Items.prometheumIngot;
import static com.sosnitzka.taiga.Items.proxiiIngot;
import static com.sosnitzka.taiga.Items.seismumIngot;
import static com.sosnitzka.taiga.Items.solariumIngot;
import static com.sosnitzka.taiga.Items.terraxIngot;
import static com.sosnitzka.taiga.Items.tiberiumIngot;
import static com.sosnitzka.taiga.Items.triberiumIngot;
import static com.sosnitzka.taiga.Items.tritoniteIngot;
import static com.sosnitzka.taiga.Items.uruIngot;
import static com.sosnitzka.taiga.Items.valyriumIngot;
import static com.sosnitzka.taiga.Items.vibraniumIngot;
import static com.sosnitzka.taiga.Items.violiumIngot;
import static com.sosnitzka.taiga.Items.yrdeenIngot;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.infiniteWater;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.MoltenCastingMachine.get;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MoltenCastingRecipes {
    private static final ResourceLocation RESOURCES = id("molten_casting/resources");
    private static final ResourceLocation ENERGY = id("molten_casting/energy");

    private MoltenCastingRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        heating(recipes, "plasma", 10_000, 10);
        heating(recipes, "nitronite_fluid", 7_000, 7.5);
        heating(recipes, "pyrotheum", 4_000, 5);
        heating(recipes, "lava", 2_000, 2.5);
        recipes.add(cooling("water", 100).addInput(RESOURCES, fluid("water", 1_000)).build());
        recipes.add(cooling("ice", 50).addInput(RESOURCES, fluid("ice", 1_000)).build());
        recipes.add(cooling("cryotheum", 20).addInput(RESOURCES, fluid("cryotheum", 1_000)).build());
        recipes.add(cooling("gelid_enderium", 5).addInput(RESOURCES, fluid("gelid_enderium", 1_000)).build());
        recipes.add(cooling("infinite_water", 100)
            .addRequirement(presence("molten_casting/infinite_water", new GenericStack(infiniteWater(), 1), item(AEBlocks.IO_PORT.block(), 0, 1)))
            .build());
        recipes.add(casting("singularity", 300, 100_000_000, 9_000, 20, 0.20, 0)
            .addInput(RESOURCES, item(ModItems.singularity, 3, 2))
            .addInput(RESOURCES, item(ModItems.singularity, 1, 1))
            .addInput(RESOURCES, item(ModItems.singularity, 8, 1))
            .addInput(RESOURCES, fluid("pyrotheum", 1_000_000))
            .addOutput(RESOURCES, item(ModItems.singularity, 12, 2))
            .build());
        alloys(recipes);
        register(event, new DefaultRecipePool(MoltenCastingMachine.POOL_ID, MoltenCastingMachine.TITLE, recipes));
    }

    private static void heating(ObjectArrayList<MachineRecipe> recipes, String fuel, int target, double rate) {
        recipes.add(heat(fuel, target, rate, false).build());
        recipes.add(heat(fuel, target, rate, true).build());
    }

    private static RecipeBuilder heat(String fuel, int target, double rate, boolean maintain) {
        var builder = new RecipeBuilder(id("molten_casting/heat/" + fuel + (maintain ? "_hold" : "")), 1)
            .recipeGroups(ObjectSets.singleton(MoltenCastingMachine.HEAT))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .addInput(RESOURCES, fluid(fuel, maintain ? 1 : 10))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                double temperature = get(event.machine()).temperature();
                if ((temperature >= target) == maintain) return ProcessResult.SUCCESS;
                return new ProcessResult.Blocked("novaeng.molten_casting.failed.temperature");
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    var state = get(event.machine());
                    afterCommit(event, () -> state.heat(rate, target));
                }
                return ProcessResult.SUCCESS;
            });
        return add(builder, line("jei.molten_casting.recipe.temperature.up", rate, target));
    }

    private static RecipeBuilder cooling(String coolant, int duration) {
        var builder = new RecipeBuilder(id("molten_casting/cool/" + coolant), duration)
            .recipeGroups(ObjectSets.singleton(MoltenCastingMachine.COOL))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                if (get(event.machine()).cooling() > 0) {
                    for (var host : event.machine().recipeHosts()) {
                        for (var slot : host.slots()) {
                            var process = slot.process();
                            if (process != null && process.recipe().recipeGroups().contains(MoltenCastingMachine.CAST)
                                && process.state().progress() >= process.durationTicks() * 0.7)
                                return ProcessResult.SUCCESS;
                        }
                    }
                }
                return new ProcessResult.Blocked("novaeng.molten_casting.failed.cooling");
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, get(event.machine())::finishCoolingCycle);
                return ProcessResult.SUCCESS;
            });
        return add(builder, line("jei.molten_casting.recipe.cooling.0", duration), line("jei.molten_casting.recipe.cooling.1"));
    }

    private static RecipeBuilder casting(String name, int duration, long rate, int target, int cooling, double loss, int upgrade) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, rate, 0, 0, false));
        var builder = new RecipeBuilder(id("molten_casting/cast/" + name), duration)
            .recipeGroups(ObjectSets.singleton(MoltenCastingMachine.CAST))
            .addRequirement(energy)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var state = get(event.machine());
                if (state.equipmentLevel() < upgrade) return new ProcessResult.Blocked("novaeng.failed.equipment");
                double temperature = state.effectiveTemperature();
                if (temperature < target - 1_000)
                    return new ProcessResult.Blocked("novaeng.molten_casting.failed.temperature");
                event.setParallelism(1 + (int) Math.max(0, (temperature - target - 1_000) / 25));
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    var state = get(event.machine());
                    double temperature = state.effectiveTemperature();
                    long equipment = switch (state.equipmentLevel()) {
                        case 1 -> 1_000_000;
                        case 2 -> 10_000_000;
                        default -> 0;
                    };
                    long input = temperature > target + 1_000 ? rate / 10 : temperature < target ? rate * 10 : rate;
                    energyRate(event, energy, "casting_temperature", input + equipment, -1);
                    afterCommit(event, () -> state.prepareCooling(cooling));
                }
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var process = event.process();
                if (process.state().progress() >= process.durationTicks() * 0.7 && get(event.machine()).cooling() > 0) {
                    return new ProcessResult.Blocked("novaeng.molten_casting.failed.cooling");
                }
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    var state = get(event.machine());
                    afterCommit(event, () -> state.cool(state.temperature() * loss));
                }
                return ProcessResult.SUCCESS;
            });
        var batch = line("novaeng.molten_casting.jei.batch", target, cooling);
        var heatLoss = line(loss == 0.20 ? "jei.molten_casting.recipe.s.0" : "jei.molten_casting.recipe.0");
        var energyInfo = line("novaeng.molten_casting.jei.energy");
        if (upgrade == 0) return add(builder, batch, heatLoss, energyInfo);
        var equipment = line(upgrade == 2 ? "novaeng.precision_assembler.jei.chaos" : "novaeng.precision_assembler.jei.dragon");
        return add(builder, batch, heatLoss, energyInfo, equipment);
    }

    private static void alloys(ObjectArrayList<MachineRecipe> recipes) {
        RecipeBuilder builder;
        builder = casting("iox_ingot", 40, 1_000_000, 2_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(eezoIngot, 0, 2));
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 2));
        builder.addInput(RESOURCES, item(osramIngot, 0, 2));
        builder.addInput(RESOURCES, item(obsidioriteIngot, 0, 9));
        recipes.add(builder.addOutput(RESOURCES, item(ioxIngot, 0, 1)).build());

        builder = casting("iox_ingot_2", 40, 1_000_000, 2_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(eezoIngot, 0, 4));
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 4));
        builder.addInput(RESOURCES, item(osramIngot, 0, 4));
        ore(builder, RESOURCES, "obsidian", 9);
        builder.addInput(RESOURCES, item(meteoriteIngot, 0, 18));
        recipes.add(builder.addOutput(RESOURCES, item(ioxIngot, 0, 1)).build());

        builder = casting("proxii_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(prometheumIngot, 0, 3));
        ore(builder, RESOURCES, "ingotPalladium", 3);
        builder.addInput(RESOURCES, item(eezoIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(proxiiIngot, 0, 3)).build());

        builder = casting("astrium_ingot", 40, 1_000_000, 2_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(terraxIngot, 0, 3));
        builder.addInput(RESOURCES, item(auroriumIngot, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(astriumIngot, 0, 2)).build());

        builder = casting("nucleum_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(proxiiIngot, 0, 3));
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 1));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(nucleumIngot, 0, 3)).build());

        builder = casting("nucleum_ingot_2", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(imperomiteIngot, 0, 3));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        builder.addInput(RESOURCES, item(eezoIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(nucleumIngot, 0, 3)).build());

        builder = casting("nucleum_ingot_3", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(niobIngot, 0, 3));
        builder.addInput(RESOURCES, item(eezoIngot, 0, 1));
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(nucleumIngot, 0, 3)).build());

        builder = casting("triberium_ingot", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(tiberiumIngot, 0, 5));
        builder.addInput(RESOURCES, item(basaltIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(triberiumIngot, 0, 1)).build());

        builder = casting("triberium_ingot_2", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(tiberiumIngot, 0, 5));
        builder.addInput(RESOURCES, item(dilithiumIngot, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(triberiumIngot, 0, 1)).build());

        builder = casting("ignitz_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(TinkerCommons.ingots, 1, 2));
        builder.addInput(RESOURCES, item(terraxIngot, 0, 2));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(ignitzIngot, 0, 2)).build());

        builder = casting("terrax_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(karmesineIngot, 0, 1));
        builder.addInput(RESOURCES, item(oviumIngot, 0, 1));
        builder.addInput(RESOURCES, item(jauxumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(terraxIngot, 0, 2)).build());

        builder = casting("imperomite_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(duraniteIngot, 0, 3));
        builder.addInput(RESOURCES, item(prometheumIngot, 0, 1));
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(imperomiteIngot, 0, 2)).build());

        builder = casting("adamant_ingot", 40, 1_000_000, 7_000, 3, 0.005, 0);
        builder.addInput(RESOURCES, item(ioxIngot, 0, 3));
        builder.addInput(RESOURCES, item(solariumIngot, 0, 1));
        builder.addInput(RESOURCES, item(vibraniumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(adamantIngot, 0, 3)).build());

        builder = casting("adamant_ingot_2", 40, 1_000_000, 7_000, 3, 0.005, 0);
        builder.addInput(RESOURCES, item(ioxIngot, 0, 3));
        builder.addInput(RESOURCES, item(nihiliteIngot, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(adamantIngot, 0, 3)).build());

        builder = casting("lumix_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        ore(builder, RESOURCES, "ingotPalladium", 1);
        builder.addInput(RESOURCES, item(terraxIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(lumixIngot, 0, 1)).build());

        builder = casting("niob_ingot", 40, 1_000_000, 3_000, 1, 0.005, 0);
        ore(builder, RESOURCES, "ingotPalladium", 3);
        builder.addInput(RESOURCES, item(duraniteIngot, 0, 1));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(niobIngot, 0, 3)).build());

        builder = casting("fractum_ingot", 40, 1_000_000, 5_000, 2, 0.005, 0);
        builder.addInput(RESOURCES, item(triberiumIngot, 0, 6));
        ore(builder, RESOURCES, "obsidian", 3);
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(fractumIngot, 0, 4)).build());

        builder = casting("solarium_ingot", 40, 1_000_000, 2_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(valyriumIngot, 0, 2));
        builder.addInput(RESOURCES, item(uruIngot, 0, 2));
        builder.addInput(RESOURCES, item(nucleumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(solariumIngot, 0, 2)).build());

        builder = casting("tritonite_ingot", 40, 1_000_000, 2_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(TinkerCommons.ingots, 0, 3));
        builder.addInput(RESOURCES, item(terraxIngot, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(tritoniteIngot, 0, 2)).build());

        builder = casting("dyonite_ingot", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(triberiumIngot, 0, 3));
        builder.addInput(RESOURCES, item(fractumIngot, 0, 1));
        builder.addInput(RESOURCES, item(seismumIngot, 0, 1));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(dyoniteIngot, 0, 3)).build());

        builder = casting("dyonite_ingot_2", 40, 1_000_000, 4_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(tiberiumIngot, 0, 12));
        builder.addInput(RESOURCES, item(fractumIngot, 0, 1));
        builder.addInput(RESOURCES, item(seismumIngot, 0, 1));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(dyoniteIngot, 0, 3)).build());

        builder = casting("seismum_ingot", 40, 1_000_000, 3_000, 1, 0.005, 0);
        ore(builder, RESOURCES, "obsidian", 2);
        builder.addInput(RESOURCES, item(triberiumIngot, 0, 2));
        builder.addInput(RESOURCES, item(eezoIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(seismumIngot, 0, 4)).build());

        builder = casting("yrdeen_ingot", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(uruIngot, 0, 3));
        builder.addInput(RESOURCES, item(valyriumIngot, 0, 3));
        builder.addInput(RESOURCES, item(osramIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(yrdeenIngot, 0, 3)).build());

        builder = casting("yrdeen_ingot_2", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(uruIngot, 0, 3));
        builder.addInput(RESOURCES, item(valyriumIngot, 0, 3));
        builder.addInput(RESOURCES, item(eezoIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(yrdeenIngot, 0, 3)).build());

        builder = casting("yrdeen_ingot_3", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(uruIngot, 0, 3));
        builder.addInput(RESOURCES, item(valyriumIngot, 0, 3));
        builder.addInput(RESOURCES, item(abyssumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(yrdeenIngot, 0, 3)).build());

        builder = casting("violium_ingot", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(auroriumIngot, 0, 3));
        builder.addInput(RESOURCES, item(TinkerCommons.ingots, 1, 2));
        recipes.add(builder.addOutput(RESOURCES, item(violiumIngot, 0, 2)).build());

        builder = casting("nihilite_ingot", 40, 1_000_000, 5_000, 2, 0.005, 0);
        builder.addInput(RESOURCES, item(vibraniumIngot, 0, 1));
        builder.addInput(RESOURCES, item(solariumIngot, 0, 1));
        recipes.add(builder.addOutput(RESOURCES, item(nihiliteIngot, 0, 1)).build());

        builder = casting("metal_40", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 1));
        builder.addInput(RESOURCES, fluid("ic2uu_matter", 72));
        recipes.add(builder.addOutput(RESOURCES, item(TconEvoItems.METAL, 40, 1)).build());

        builder = casting("metal_35", 40, 1_000_000, 3_000, 1, 0.005, 0);
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 16));
        builder.addInput(RESOURCES, item(ItemName.dust.getInstance(), 6, 48));
        recipes.add(builder.addOutput(RESOURCES, item(TconEvoItems.METAL, 35, 16)).build());

        builder = casting("ingotalloyt1", 40, 1_000_000, 2_000, 1, 0.005, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotManasteel", 2),
            oreGroup("ingotDraconium", 2),
            oreGroup("ingotCrystallineAlloy", 6),
            oreGroup("ingotOsmium", 1),
            oreGroup("ingotGold", 1),
            oreGroup("ingotIron", 1),
            oreGroup("ingotCopper", 1),
            oreGroup("ingotTin", 1));
        recipes.add(builder.addOutput(RESOURCES, oreOutput("ingotAlloyT1", 2)).build());

        builder = casting("ingotbluealloy", 40, 1_000_000, 2_000, 1, 0.005, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotAlloyT1", 1),
            oreGroup("ingotCrystallineAlloy", 8));
        builder.addInput(RESOURCES, item(TFItems.itemMaterial, 134, 12));
        recipes.add(builder.addOutput(RESOURCES, oreOutput("ingotBlueAlloy", 6)).build());

        builder = casting("ingot_modularium", 40, 1_000_000, 2_000, 1, 0.005, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotTinSilver", 4),
            oreGroup("dustRedstone", 8),
            oreGroup("ingotBoron", 2));
        recipes.add(builder.addOutput(RESOURCES, RegistryExtended.INGOT_MODULARIUM.genericStack(6)).build());

        builder = casting("ender_pearl", 40, 1_000_000, 1_000, 1, 0.005, 0);
        ore(builder, RESOURCES, "oreClathrateEnder", 16);
        recipes.add(builder.addOutput(RESOURCES, item(Items.ENDER_PEARL, 0, 64)).build());

        builder = casting("ender_pearl_2", 40, 1_000_000, 500, 1, 0.005, 0);
        ore(builder, RESOURCES, "clathrateEnder", 16);
        recipes.add(builder.addOutput(RESOURCES, item(Items.ENDER_PEARL, 0, 16)).build());

        builder = casting("ingotskysteel", 40, 1_000_000, 2_000, 1, 0.005, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustCoal", 1),
            oreGroup("dustFluix", 1),
            oreGroup("ingotIron", 1));
        recipes.add(builder.addOutput(RESOURCES, oreOutput("ingotSkySteel", 1)).build());

        builder = casting("metal", 40, 1_000_000, 5_000, 2, 0.005, 1);
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.wyvernCore, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("blockRedstone", 1),
            oreGroup("gemDiamond", 2));
        recipes.add(builder.addOutput(RESOURCES, item(TconEvoItems.METAL, 0, 1)).build());

        builder = casting("metal_5", 40, 1_000_000, 5_500, 2, 0.005, 1);
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.awakenedCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.wyvernEnergyCore, 0, 1));
        builder.addInput(RESOURCES, item(Items.NETHER_STAR, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(TconEvoItems.METAL, 5, 1)).build());

        builder = casting("ingot_terra_alloy", 40, 1_000_000, 5_500, 2, 0.005, 1);
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotOrichalcos", 1),
            oreGroup("ingotTerrasteel", 1));
        recipes.add(builder.addOutput(RESOURCES, RegistryExtended.INGOT_TERRA_ALLOY.genericStack(1)).build());

        builder = casting("ingot_fallen_star_alloy", 40, 1_000_000, 6_000, 2, 0.005, 2);
        builder.addInput(RESOURCES, RegistryExtended.INGOT_TERRA_ALLOY.genericStack(1));
        builder.addInput(RESOURCES, RegistryExtended.INGOT_BLUE_ALLOY.genericStack(1));
        builder.addInput(RESOURCES, RegistryExtended.INGOT_PSI_ALLOY.genericStack(1));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 1, 2));
        builder.addInput(RESOURCES, item(AEItems.SKY_DUST, 0, 4));
        recipes.add(builder.addOutput(RESOURCES, RegistryExtended.INGOT_FALLEN_STAR_ALLOY.genericStack(1)).build());

        builder = casting("metal_10", 40, 1_000_000, 6_000, 2, 0.005, 2);
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.chaoticCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 1));
        builder.addInput(RESOURCES, item(Blocks.DRAGON_EGG, 0, 2));
        recipes.add(builder.addOutput(RESOURCES, item(TconEvoItems.METAL, 10, 1)).build());

        builder = casting("draconic_block", 40, 1_000_000, 5_500, 2, 0.005, 1);
        builder.addInput(RESOURCES, item(DEFeatures.draconiumBlock, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconicCore, 0, 6));
        builder.addInput(RESOURCES, fluid("liquid_energy", 2));
        recipes.add(builder.addOutput(RESOURCES, item(DEFeatures.draconicBlock, 0, 4)).build());
    }
}
