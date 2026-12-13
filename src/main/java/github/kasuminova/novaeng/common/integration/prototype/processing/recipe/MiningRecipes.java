package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import blusunrize.immersiveengineering.api.DimensionChunkCoords;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IESaveData;
import cofh.thermalinnovation.init.TIItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessCodecs;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessNbt;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.Sync;
import github.kasuminova.novaeng.common.integration.immersiveengineering.MiningVeins;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.MiningCycle;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.MiningInventory;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningProfile;
import github.kasuminova.novaeng.common.performance.DrillOutputLookup;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import java.util.List;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommitOnOwner;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.orePresence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;

/**
 * Native recipe registrations shared by the six IE mineral-vein mining machines.
 */
public final class MiningRecipes {
    private MiningRecipes() {
    }

    public static void registerMining(RecipeRegistrationEvent event, MiningProfile profile) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        var codecs = new ObjectArrayList<RecipeProcessNbt>();
        int minimum = profile.range ? -1 : 0;
        int maximum = profile.range ? 1 : 0;
        for (int x = minimum; x <= maximum; x++) {
            for (int z = minimum; z <= maximum; z++) {
                for (int variant = 0; variant < 2; variant++) {
                    boolean advanced = variant != 0;
                    String cell = (x + 1) + "_" + (z + 1);
                    var energy = RecipeRequirements.ENERGY.requirement(id(profile.name + "/energy"),
                        new EnergyRequirement(0, profile.energy() * (advanced ? 2 : 1), 0, 0, false));
                    var builder = new RecipeBuilder(id(profile.name + "/" + cell + (advanced ? "/advanced" : "/normal")),
                        profile.duration(advanced))
                        .recipeGroups(ObjectSets.singleton(id(profile.name + "/" + cell)))
                        .maxConcurrentThreads(1)
                        .addRequirement(energy);
                    if (!advanced) {
                        builder.addRequirement(orePresence(profile.name + "/circuit", "programmingCircuit", 1));
                    } else if (profile.range) {
                        var ingredient = new RecipeBuilder(id(profile.name + "/powder"), 0);
                        ore(ingredient, id(profile.name + "/powder"), "itemPulsatingPowder", 1);
                        var resource = ingredient.resources(id(profile.name + "/powder"));
                        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id(profile.name + "/powder"),
                            new ResourceRequirement(resource.inputs(), resource.inputsPerTick(), resource.outputsPerTick(),
                                resource.outputs(), false, new ResourceChance(5, null), null,
                                resource.fuzzyInputs(), resource.dynamicInputs(), resource.inputAllocation())));
                    } else {
                        builder.addRequirement(presence(profile.name + "/drill", item(TIItems.itemDrill, 4, 1)));
                    }
                    if (profile.manaInput) builder.addInput(id(profile.name + "/mana"), mana(1_000));
                    int limit = advanced ? (profile.range ? 8 : 4) : 1;
                    builder.parallelismSelection(process -> process.attributes().setResolvedBase(PROCESS_PARALLELISM,
                        Math.min(limit, RecipeParallelism.effective(process))));
                    int target = profile.range ? (x + 1) * 3 + z + 1 : 0;
                    builder.onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, start -> start(start, profile, advanced, target, energy));
                    builder.onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, MiningRecipes::finish);
                    builder.onResults(CallbackThread.ASYNC, (process, _, outputs) -> outputs(process, profile, advanced, outputs));
                    var recipe = builder.build();
                    recipes.add(recipe);
                    compute(event, recipe, profile.range ? 3 : 1.5);
                    codecs.add(RecipeProcessNbt.builder(recipe, "mining-pe-v1")
                                               .component(MiningCycle.TYPE, MiningCycle.CODEC).build());
                }
            }
        }
        event.registry().register(new DefaultRecipePool(id(profile.name + "/recipes"),
            "tile.novaeng_core." + profile.name + ".name", recipes));
        event.registry().registerProcessCodecs(new RecipeProcessCodecs(codecs));
    }

    private static ProcessResult start(RecipeStartEvent event, MiningProfile profile, boolean advanced, int target,
                                       RecipeRequirement<EnergyRequirement> energy) {
        var machine = event.machine();
        var inventory = MiningInventory.get(machine);
        var snapshot = Sync.callSync(() -> {
            var permit = machine.networkDevice().workPermit();
            return permit == null ? null : permit.dataCenterResearch();
        });
        var research = snapshot == null ? Object2IntMaps.<ResourceLocation>emptyMap() : snapshot.storedResearch();
        if (inventory.missingResearch(research))
            return new ProcessResult.Blocked("novaeng.machine.failed.work");
        var pos = inventory.target(target);
        if (pos == null) return new ProcessResult.Blocked("novaeng.drill.failed.pos");
        var process = event.process();
        var state = process.components();
        var existing = state.get(MiningCycle.TYPE);
        var cycle = existing == null ? state.create(MiningCycle.TYPE, process) : existing;
        var result = Sync.callSync(() -> captureVein(cycle, pos));
        if (result != ProcessResult.SUCCESS) return result;
        var previous = cycle.data;
        byte progress = inventory.researchProgress(research);
        int components = inventory.componentCount();
        double factor = inventory.energyMultiplier(research);
        int damage = !advanced ? 8_000 : profile.range ? 6_000 : 9_000;
        double probability = damage - DrillOutputLookup.researchDamage(progress);
        int cost = (int) (event.parallelism() * DrillOutputLookup.componentMultiplier(components));
        var random = event.process().random("mining_depletion");
        int depletion = 0;
        for (int index = 0; index < (profile.range ? 3 : 4); index++) {
            if (probability > random.nextInt(10_000)) depletion += cost;
        }
        cycle.data = new MiningCycle.Capture(pos, progress, components, inventory.rawOre(), factor, depletion);
        energyRate(event, energy, "mining_upgrades", Math.round(energy.payload().inputPerTick() * factor), -1);
        event.addTransaction(new RequirementTransaction() {
            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
            }

            @Override
            public void rollback() {
                cycle.data = previous;
                cycle.ores = null;
            }
        });
        return ProcessResult.SUCCESS;
    }

    private static ProcessResult captureVein(MiningCycle cycle, DimensionChunkCoords pos) {
        var mineral = MiningVeins.resolve(pos);
        if (mineral == null) return new ProcessResult.Blocked("novaeng.drill.failed.mineral");
        var mix = mineral.mineralOverride == null ? mineral.mineral : mineral.mineralOverride;
        if (mix == null) return new ProcessResult.Blocked("novaeng.drill.failed.mineral.empty");
        if (mineral.depletion >= Config.IEConfig.Machines.excavator_depletion * 3 - 100)
            return new ProcessResult.Blocked("novaeng.drill.failed.mineral.depletion");
        cycle.ores = MiningVeins.outputs(mix);
        return ProcessResult.SUCCESS;
    }

    private static void outputs(RecipeProcess process, MiningProfile profile, boolean advanced, List<GenericStack> outputs) {
        var component = process.components().get(MiningCycle.TYPE);
        var cycle = component.data;
        var ores = component.ores;
        component.ores = null;
        var random = process.random("mining_outputs");
        int components = cycle.components();
        int parallelism = RecipeParallelism.effective(process);
        long crystalAmount = components == 0 ? 1 : 2L * components * components * components;
        long multiplier = parallelism * crystalAmount;
        boolean rawOre = cycle.rawOre();
        outputs.clear();
        for (int index = 0; index < (profile.range ? 3 : 4); index++) {
            var ore = ores.roll(random, rawOre, multiplier);
            if (ore != null) outputs.add(ore);
        }
        double chance = profile.range ? (advanced ? 0.04 : 0.035) : 0.1;
        int research = cycle.research();
        for (int index = 0; index < parallelism; index++) {
            if (random.nextDouble() >= chance) continue;
            var crystal = research <= 0 ? Item.getItemFromBlock(Blocks.STONE)
                : DrillOutputLookup.crystal(random.nextInt(DrillOutputLookup.crystalCount(research)));
            outputs.add(new GenericStack(AEItemKey.of(crystal), crystalAmount));
        }
    }

    private static ProcessResult finish(RecipeFinishEvent event) {
        var capture = event.process().components().get(MiningCycle.TYPE).data;
        if (capture.depletion() == 0) return ProcessResult.SUCCESS;
        var mineral = Sync.callSync(() -> MiningVeins.resolve(capture.pos()));
        if (mineral == null) return new ProcessResult.Blocked("novaeng.drill.failed.mineral");
        afterCommitOnOwner(event, () -> {
            mineral.depletion = (int) Math.min(Integer.MAX_VALUE, (long) mineral.depletion + capture.depletion());
            IESaveData.setDirty(capture.pos().dimension);
        });
        return ProcessResult.SUCCESS;
    }
}
