package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import ae2.api.stacks.KeyCounter;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.persistence.ResourceKeyNbt;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeOutputEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.persistence.ProcessComponentCodec;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessCodecs;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessNbt;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.MachineRecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeStage;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementThreading;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.Sync;
import com.circulation.prototype_eng.recipe.requirement.NetworkRecipeWorkSystem;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.BiogenicSimulationState;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.BiogenicSimulationState.Model;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BiogenicSimulationComputerMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mustapelto.deepmoblearning.common.DMLRegistry;
import mustapelto.deepmoblearning.common.util.DataModelHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Objects;

import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BiogenicSimulationComputerRecipes {
    private static final String TITLE = "tile.novaeng_core.biogenic_simulation_computer.name";
    private static final String TEXT = "novaeng.biogenic_simulation_computer.";
    private static final ResourceLocation ENERGY = id("biogenic_simulation_computer/energy");
    private static final ResourceLocation COMPUTATION = id("biogenic_simulation_computer/network");
    public static final ComponentType<MachineInstance, MachineRecipeRequirements> NETWORK =
        new ComponentType<>(COMPUTATION, _ -> _ -> NETWORK_REQUIREMENTS, ObjectLists.emptyList(),
            ObjectSets.singleton(MachineNetworkDevice.DEFAULT));
    private static final int SIMULATION_TICKS = 60;
    private static final int INITIAL_TICKS = 3_600;
    private static final long SIMULATION_ENERGY = 1_000_000L;
    private static final long INITIAL_ENERGY = 20_000_000L;
    private static final int COMPUTATION_PER_MODEL = 100;
    private static final ComponentType<RecipeProcess, Batch> BATCH =
        new ComponentType<>(id("biogenic_simulation_computer/batch"), _ -> new Batch(), ObjectLists.emptyList());
    private static final ProcessComponentCodec<Batch> BATCH_CODEC = new ProcessComponentCodec<>() {
        @Override
        public NBTTagCompound encode(RecipeProcess process, Batch batch) {
            var models = new NBTTagList();
            for (var model : batch.models) {
                var entry = new NBTTagCompound();
                entry.setInteger("Slot", model.slot());
                entry.setTag("Model", ResourceKeyNbt.INSTANCE.encode(model.key()));
                models.appendTag(entry);
            }
            var saved = new NBTTagCompound();
            saved.setTag("Models", models);
            saved.setInteger("Initial", batch.initial);
            return saved;
        }

        @Override
        public void restore(RecipeProcess process, Batch batch, NBTTagCompound saved) {
            var entries = saved.getTagList("Models", Constants.NBT.TAG_COMPOUND);
            var models = new ObjectArrayList<Model>(entries.tagCount());
            for (int index = 0; index < entries.tagCount(); index++) {
                var entry = entries.getCompoundTagAt(index);
                var key = (AEItemKey) ResourceKeyNbt.INSTANCE.decode(entry.getCompoundTag("Model"));
                models.add(new Model(entry.getInteger("Slot"), key));
            }
            batch.configure(models, saved.getInteger("Initial"));
        }
    };
    private static final RecipeRequirementType<EnergyRequirement> BATCH_ENERGY = new RecipeRequirementType<>(ENERGY,
        new RecipeRequirementSystem<>() {
            @Override
            public RequirementTransaction tick(RecipeProcess process, RecipeRequirement<EnergyRequirement> requirement) {
                var batch = process.components().get(BATCH);
                // Established models incur their usual 60 ticks of FE, even in an initial batch.
                var payment = process.state().progress() < SIMULATION_TICKS ? batch.openingEnergy : batch.initialEnergy;
                return RecipeRequirements.ENERGY.system().tick(process, payment);
            }
        });
    private static final RecipeRequirementType<NetworkRecipeWork.Binding> BATCH_COMPUTATION =
        new RecipeRequirementType<>(COMPUTATION, new RecipeRequirementSystem<>() {
            private final NetworkRecipeWorkSystem work = new NetworkRecipeWorkSystem();

            @Override
            public RequirementThreading threading(NetworkRecipeWork.Binding payload, RecipeStage stage) {
                return work.threading(payload, stage);
            }

            @Override
            public RequirementTransaction start(RecipeProcess process, RecipeRequirement<NetworkRecipeWork.Binding> requirement) {
                return work.start(process, process.components().get(BATCH).openingComputation);
            }

            @Override
            public RequirementTransaction tick(RecipeProcess process, RecipeRequirement<NetworkRecipeWork.Binding> requirement) {
                var batch = process.components().get(BATCH);
                var demand = process.state().progress() < SIMULATION_TICKS ? batch.openingComputation : batch.initialComputation;
                return work.tick(process, demand);
            }

            @Override
            public RequirementTransaction end(RecipeProcess process, RecipeRequirement<NetworkRecipeWork.Binding> requirement) {
                return work.end(process, process.components().get(BATCH).openingComputation);
            }
        });
    private static final RecipeRequirement<NetworkRecipeWork.Binding> COMPUTATION_REQUIREMENT =
        BATCH_COMPUTATION.requirement(COMPUTATION, binding(NetworkWorkRequirements.EMPTY));
    private static final ObjectList<RecipeRequirement<?>> NETWORK_REQUIREMENTS = ObjectList.of(COMPUTATION_REQUIREMENT);

    private BiogenicSimulationComputerRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var clay = Objects.requireNonNull(AEItemKey.of(DMLRegistry.ITEM_POLYMER_CLAY));
        var material = RecipeRequirements.RESOURCES.requirement(id("biogenic_simulation_computer/clay"),
            new ResourceRequirement(ObjectList.of(new GenericStack(clay, 1)), ObjectLists.emptyList()));
        var simulations = ObjectList.of(simulation(material, false), simulation(material, true));
        event.registry().register(new DefaultRecipePool(BiogenicSimulationComputerMachine.POOL_ID, TITLE, simulations));
        var codecs = new ObjectArrayList<RecipeProcessNbt>(simulations.size());
        for (var recipe : simulations) {
            codecs.add(RecipeProcessNbt.builder(recipe, "biogenic-simulation-batch-v1").component(BATCH, BATCH_CODEC).build());
        }
        event.registry().registerProcessCodecs(new RecipeProcessCodecs(codecs));
    }

    private static MachineRecipe simulation(RecipeRequirement<ResourceRequirement> clay, boolean initial) {
        String name = initial ? "initial_simulation" : "simulation";
        long energyPerModel = initial ? INITIAL_ENERGY : SIMULATION_ENERGY;
        var recipe = new RecipeBuilder(id("biogenic_simulation_computer/" + name), initial ? INITIAL_TICKS : SIMULATION_TICKS)
            .addRequirement(clay)
            .addRequirement(BATCH_ENERGY.requirement(ENERGY, new EnergyRequirement(0, energyPerModel, 0, 0, false)))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> prepare(event, clay, initial))
            .onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, BiogenicSimulationComputerRecipes::outputs)
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, BiogenicSimulationComputerRecipes::finish);
        return RecipeInformation.add(recipe, line(TEXT + "jei.models"),
            line(TEXT + (initial ? "jei.initial" : "jei.simulate"), energyPerModel),
            line(TEXT + "jei.output"), line(TEXT + "jei.computation", COMPUTATION_PER_MODEL)).build();
    }

    private static ProcessResult prepare(RecipeCheckEvent event, RecipeRequirement<ResourceRequirement> clay, boolean initial) {
        if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
        var models = BiogenicSimulationState.get(event.machine()).models();
        if (models.isEmpty()) return new ProcessResult.Blocked(TEXT + "missing_models");
        int initialModels = 0;
        for (var model : models) {
            if (model.initial()) initialModels++;
        }
        if (initial != (initialModels > 0))
            return new ProcessResult.Blocked(TEXT + (initial ? "no_initial_models" : "needs_initial_simulation"));

        var process = event.process();
        var material = new GenericStack(clay.payload().inputs().getFirst().what(), models.size());
        var overlay = RecipeOverlays.getOrCreate(process).put(clay, "model_count", RecipeOverlayTypes.RESOURCE_IO,
            new ResourceRequirementPatch(ObjectList.of(material), null, null, null, -1));
        event.addTransaction(new RequirementTransaction() {
            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
            }

            @Override
            public void complete() {
                overlay.complete();
            }

            @Override
            public void rollback() {
                overlay.rollback();
                process.components().remove(BATCH);
            }
        });
        process.components().create(BATCH, process).configure(models, initialModels);
        return ProcessResult.SUCCESS;
    }

    private static void outputs(RecipeOutputEvent event) {
        var process = event.process();
        int parallelism = RecipeParallelism.effective(process);
        var random = process.random("biogenic_simulation_computer/pristine");
        var totals = new KeyCounter();
        for (var model : process.components().get(BATCH).models) {
            var stack = model.key().getReadOnlyStack();
            var metadata = DataModelHelper.getDataModelMetadata(stack).orElseThrow();
            addOutput(totals, metadata.getLivingMatter(), parallelism);

            int chance = DataModelHelper.getPristineChance(stack);
            if (chance <= 0) continue;
            int successes = 0;
            for (int run = 0; run < parallelism; run++) {
                if (random.nextInt(100) < chance) successes++;
            }
            if (successes != 0) addOutput(totals, metadata.getPristineMatter(), successes);
        }
        for (var entry : totals) event.outputs().add(new GenericStack(entry.getKey(), entry.getLongValue()));
    }

    private static void addOutput(KeyCounter output, ItemStack stack, int runs) {
        if (!stack.isEmpty()) output.add(Objects.requireNonNull(AEItemKey.of(stack)), (long) stack.getCount() * runs);
    }

    private static ProcessResult finish(RecipeFinishEvent event) {
        var models = event.process().components().get(BATCH).models;
        var changes = new ObjectArrayList<ModelUpdate>(models.size());
        int parallelism = event.parallelism();
        for (var original : models) {
            var model = original.key().toStack();
            BiogenicSimulationState.advance(model, parallelism);
            changes.add(new ModelUpdate(original, AEItemKey.of(model)));
        }
        event.addTransaction(new RequirementTransaction() {
            private boolean applied;

            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
                Sync.runSync(this::apply);
            }

            private void apply() {
                var inventory = event.machine().controllerInventory();
                for (var change : changes) {
                    var original = change.original;
                    var current = inventory.getStack(original.slot());
                    if (current == null || !current.what().equals(original.key())) continue;
                    change.before = current;
                    applied = true;
                    inventory.setStack(original.slot(), new GenericStack(change.updated, current.amount()));
                }
            }

            @Override
            public void rollback() {
                if (applied) Sync.runSync(this::undo);
            }

            private void undo() {
                var inventory = event.machine().controllerInventory();
                for (int i = changes.size() - 1; i >= 0; i--) {
                    var change = changes.get(i);
                    if (change.before != null) inventory.setStack(change.original.slot(), change.before);
                }
            }
        });
        return ProcessResult.SUCCESS;
    }

    private static NetworkRecipeWork.Binding binding(NetworkWorkRequirements requirements) {
        return new NetworkRecipeWork.Binding(COMPUTATION, MachineNetworkDevice.DEFAULT, requirements);
    }

    private static final class ModelUpdate {
        private final Model original;
        private final AEItemKey updated;
        private GenericStack before;

        private ModelUpdate(Model original, AEItemKey updated) {
            this.original = original;
            this.updated = updated;
        }
    }

    private static final class Batch {
        private ObjectList<Model> models;
        private int initial;
        private RecipeRequirement<EnergyRequirement> openingEnergy;
        private RecipeRequirement<EnergyRequirement> initialEnergy;
        private RecipeRequirement<NetworkRecipeWork.Binding> openingComputation;
        private RecipeRequirement<NetworkRecipeWork.Binding> initialComputation;

        private static RecipeRequirement<EnergyRequirement> energy(long rate) {
            return RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, rate, 0, 0, false));
        }

        private static RecipeRequirement<NetworkRecipeWork.Binding> computation(int models) {
            return COMPUTATION_REQUIREMENT.withPayload(binding(
                NetworkWorkRequirements.builder().resource(COMPUTE, (double) COMPUTATION_PER_MODEL * models).build()));
        }

        private void configure(ObjectList<Model> models, int initial) {
            this.models = models;
            this.initial = initial;
            long initialRate = INITIAL_ENERGY * initial;
            long regularRate = SIMULATION_ENERGY * (models.size() - initial);
            openingEnergy = energy(initialRate + regularRate);
            initialEnergy = energy(initialRate);
            openingComputation = computation(models.size());
            initialComputation = initial > 0 && initial < models.size() ? computation(initial) : openingComputation;
        }
    }
}
