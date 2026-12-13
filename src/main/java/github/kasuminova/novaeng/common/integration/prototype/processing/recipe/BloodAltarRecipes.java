package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.api.impl.BloodMagicAPI;
import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import WayofTime.bloodmagic.tile.TileAltar;
import ae2.api.stacks.AEItemKey;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.component.ComponentSystem;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.importing.bloodmagic.AltarRecipePool;
import com.circulation.prototype_eng.api.recipe.persistence.ProcessComponentCodec;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessCodecs;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessNbt;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.BloodMagicRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.Sync;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.BloodAltarController;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BloodAltarMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BloodAltarRecipes {
    private static final String TITLE = "tile.novaeng_core.mm_altar.name";
    private static final ResourceLocation RESOURCES = id("mm_altar/resources");
    private static final int EXPORT_AMOUNT = 10_000;
    private static final RecipeRequirementType<BloodWork> BLOOD = new RecipeRequirementType<>(id("mm_altar/blood"), new BloodSystem());
    private static final RecipeRequirementType<List<String>> INFO = new RecipeRequirementType<>(id("mm_altar/information"), new RecipeRequirementSystem<>() {
    });
    private static final ComponentType<RecipeProcess, BloodTick> WORK = new ComponentType<>(id("mm_altar/blood_work"),
        process -> {
            for (var requirement : process.recipe().orderedRequirements()) {
                if (requirement.type() == BLOOD) return new BloodTick((BloodWork) requirement.payload());
            }
            throw new IllegalArgumentException("Altar process has no blood requirement");
        }, ObjectLists.singleton(new ComponentSystem<>() {
        @Override
        public ResourceLocation id() {
            return ProcessingSupport.id("mm_altar/blood_speed");
        }

        @Override
        public void onPreTick(RecipeProcess process, BloodTick tick) {
            if (process.state().progress() >= tick.work.total) return;
            Sync.runSync(() -> tick.capture((BloodAltarController) process.owner()));
            tick.setSpeed(process);
        }
    }));
    private static final ProcessComponentCodec<BloodTick> WORK_CODEC = new ProcessComponentCodec<>() {
        @Override
        public NBTTagCompound encode(RecipeProcess process, BloodTick component) {
            return new NBTTagCompound();
        }

        @Override
        public void restore(RecipeProcess process, BloodTick component, NBTTagCompound data) {
        }
    };

    private BloodAltarRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var altar = BloodMagicAPI.INSTANCE.getRecipeRegistrar();
        altar.removeBloodAltar(new ItemStack(Items.BUCKET));
        var meteorite = ((AEItemKey) RegistryPackItems.YUNSHI.genericStack(1).what()).toStack();
        var catalyst = ((AEItemKey) RegistryPackItems.CXYUNSHI.genericStack(1).what()).toStack();
        altar.addBloodAltar(Ingredient.fromStacks(meteorite), catalyst, 3, 1_000_000, 2_000, 0);
        var bucket = AEItemKey.of(Items.BUCKET);
        var imported = new AltarRecipePool(id("mm_altar/blood_magic"), TITLE,
            (recipe, _, tier, total, rate, _) -> adaptAltarRecipe(recipe, bucket, rate, total, tier));
        var local = new DefaultRecipePool(id("mm_altar/local"), TITLE, localRecipes());
        var pool = new CompositeRecipePool(BloodAltarMachine.POOL_ID, TITLE, ObjectList.of(imported, local));
        event.registry().register(pool);
        var recipes = pool.recipes();
        var codecs = new ObjectArrayList<RecipeProcessNbt>(recipes.size());
        for (var recipe : recipes) {
            codecs.add(RecipeProcessNbt.builder(recipe, "blood-altar-v1").component(WORK, WORK_CODEC).build());
        }
        event.registry().registerProcessCodecs(new RecipeProcessCodecs(codecs));
    }

    private static boolean adaptAltarRecipe(RecipeBuilder recipe, AEItemKey bucket, int rate, int total, int tier) {
        for (var requirement : recipe.requirements()) {
            if (requirement.payload() instanceof ResourceRequirement resources) {
                for (var input : resources.dynamicInputs()) {
                    if (input.matcher().matches(bucket, input.pattern())) return false;
                }
            }
        }
        // The controller spends LP from its bound altar as the recipe advances.
        recipe.requirements().removeIf(requirement -> requirement.type() == BloodMagicRequirements.LIFE_ESSENCE);
        bloodRecipe(recipe, rate, total, tier, false);
        return true;
    }

    private static List<MachineRecipe> localRecipes() {
        var recipes = new ObjectArrayList<MachineRecipe>(4);
        recipes.add(bloodRecipe(new RecipeBuilder(id("mm_altar/decorative_brick"), 1), 50, 1000, 3, false)
            .addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0, 1))
            .addOutput(RESOURCES, item(RegistrarBloodMagicItems.BLOOD_SHARD, 0, 4)).build());
        recipes.add(bloodRecipe(new RecipeBuilder(id("mm_altar/mm_altar_level_infinity_orb"), 1), Integer.MAX_VALUE, 100, 7, true)
            .addInput(RESOURCES, item(RegistryPackBlocks.UNIVERSALFORCEFIELDCONTROLBLOCK, 0, 4))
            .addOutput(RESOURCES, RegistryPackItems.LEVEL_INFINITY_ORB.genericStack(1)).build());

        recipes.add(new RecipeBuilder(id("mm_altar/czshr"), 10)
            .recipeGroups(ObjectSets.singleton(BloodAltarMachine.FILLING))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .addRequirement(INFO.requirement(id("mm_altar/czshr/info"), ObjectLists.singleton("novaeng.mm_altar.recipe.8")))
            .addRequirement(presence("mm_altar/dagger", item(RegistrarBloodMagicItems.SACRIFICIAL_DAGGER, 1, 1)))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> change(event, Integer.MAX_VALUE)).build());
        recipes.add(new RecipeBuilder(id("mm_altar/lhwl"), 10)
            .recipeGroups(ObjectSets.singleton(BloodAltarMachine.EXPORTING))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .addRequirement(INFO.requirement(id("mm_altar/lhwl/info"), ObjectList.of("novaeng.mm_altar.recipe.6", "novaeng.mm_altar.recipe.7")))
            .addRequirement(RecipeRequirements.CONDITION.requirement(id("mm_altar/lhwl/blood_buffer"),
                (process, _) -> ((BloodAltarController) process.owner()).blood() >= EXPORT_AMOUNT
                    ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.mm_altar.failed.0")))
            .addRequirement(BloodMagicRequirements.lifeEssence(id("mm_altar/lhwl/life_essence"), 0, 0, 0, EXPORT_AMOUNT))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> change(event, -EXPORT_AMOUNT)).build());
        return recipes;
    }

    private static RecipeBuilder bloodRecipe(RecipeBuilder recipe, int rate, int total, int tier, boolean infinity) {
        recipe.requirements().addFirst(BLOOD.requirement(id("mm_altar/blood_cost"), new BloodWork(rate, total, tier, infinity)));
        return recipe.durationTicks(Math.max(1, total))
                     .recipeGroups(ObjectSets.singleton(BloodAltarMachine.CRAFTING))
                     .parallelismSelection(process -> {
                         var controller = (BloodAltarController) process.owner();
                         int maximum = infinity ? 1 : (int) Math.min(1 << (2 * controller.upgrades()), (double) controller.capacity() / Math.max(1, rate));
                         double suggested = process.attributes().value(StandardMachineAttributes.PROCESS_PARALLELISM, 1);
                         process.attributes().setResolvedBase(StandardMachineAttributes.PROCESS_PARALLELISM, Math.clamp(suggested, 1, Math.max(1, maximum)));
                     });
    }

    private static ProcessResult change(RecipeFinishEvent event, int amount) {
        var controller = (BloodAltarController) event.machine();
        var tile = Sync.callSync(() -> {
            var altar = controller.altar();
            return altar != null && altar.getCurrentBlood() >= -amount ? altar : null;
        });
        if (tile == null)
            return new ProcessResult.Blocked(amount < 0 ? "novaeng.mm_altar.failed.0" : "novaeng.mm_altar.failed.level");
        event.addTransaction(bloodChange(tile, amount));
        return ProcessResult.SUCCESS;
    }

    private static RequirementTransaction bloodChange(TileAltar tile, int delta) {
        return new RequirementTransaction() {
            private int applied;

            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
                Sync.runSync(this::apply);
            }

            private void apply() {
                int before = tile.getCurrentBlood();
                int after = Math.clamp((long) before + delta, 0, tile.getCapacity());
                applied = after - before;
                BloodAltarController.setBlood(tile, after);
            }

            @Override
            public void rollback() {
                // A linked extraction altar can have supplied blood since this transaction committed.
                if (applied != 0) Sync.runSync(() -> BloodAltarController.setBlood(tile,
                    Math.clamp((long) tile.getCurrentBlood() - applied, 0, tile.getCapacity())));
            }
        };
    }

    // One owner sample drives both speed and payment for this process tick.
    private static final class BloodTick {
        private final BloodWork work;
        private TileAltar tile;
        private int available;
        private double multiplier;
        private int cost;

        private BloodTick(BloodWork work) {
            this.work = work;
        }

        private void capture(BloodAltarController controller) {
            tile = controller.altar();
            available = tile == null ? 0 : tile.getCurrentBlood();
            multiplier = tile == null ? 1 : 1 + tile.getConsumptionMultiplier();
        }

        private void setSpeed(RecipeProcess process) {
            int parallels = RecipeParallelism.effective(process);
            long remaining = (long) Math.ceil((work.total - process.state().progress()) * parallels);
            cost = work.infinity ? Integer.MAX_VALUE :
                (int) Math.min(available, Math.min(remaining, (long) (multiplier * work.rate * parallels)));
            double speed = work.infinity || work.total == 0 ? 1 : (double) cost / parallels;
            process.attributes().setResolvedBase(StandardMachineAttributes.PROCESS_SPEED, speed);
        }
    }

    private record BloodWork(int rate, int total, int tier, boolean infinity) {
    }

    private static final class BloodSystem implements RecipeRequirementSystem<BloodWork> {
        private static RequirementTransaction blocked(String key) {
            return new RequirementTransaction() {
                @Override
                public ProcessResult result() {
                    return new ProcessResult.Blocked(key);
                }

                @Override
                public void commit() {
                }

                @Override
                public void rollback() {
                }
            };
        }

        @Override
        public RequirementTransaction start(RecipeProcess process, RecipeRequirement<BloodWork> requirement) {
            var controller = (BloodAltarController) process.owner();
            var work = requirement.payload();
            var existing = process.components().get(WORK);
            var tick = !process.probing() && existing == null ? process.components().create(WORK, process) : existing;
            var result = Sync.callSync(() -> {
                if (controller.level() < work.tier) return blocked("novaeng.mm_altar.failed.level");
                if (tick != null) tick.capture(controller);
                int available = tick == null ? controller.blood() : tick.available;
                if (work.total > 0 && available < work.rate) return blocked("novaeng.mm_altar.failed.blood");
                return RequirementTransaction.SUCCESS;
            });
            if (result != RequirementTransaction.SUCCESS) return result;
            if (tick != null) tick.setSpeed(process);
            return RequirementTransaction.SUCCESS;
        }

        @Override
        public RequirementTransaction tick(RecipeProcess process, RecipeRequirement<BloodWork> requirement) {
            var work = requirement.payload();
            if (work.total == 0) return RequirementTransaction.SUCCESS;
            var tick = process.components().get(WORK);
            if (work.infinity) {
                if (tick.available != Integer.MAX_VALUE) return blocked("novaeng.mm_altar.failed.blood");
            } else if (tick.available <= (long) work.rate * RecipeParallelism.effective(process)) {
                return blocked("novaeng.mm_altar.progress.1");
            }
            return bloodChange(tick.tile, -tick.cost);
        }
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Displays {
        private Displays() {
        }

        @SubscribeEvent
        public static void register(RecipePoolJeiRegistrationEvent event) {
            event.displays().register(BLOOD, (_, requirement, display) -> {
                var cost = requirement.payload();
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.mm_altar.recipe.0", cost.rate));
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.mm_altar.recipe.1",
                    cost.infinity ? 214748364700L : cost.total));
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.mm_altar.recipe.2", cost.tier));
                if (cost.infinity) {
                    display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.mm_altar.recipe.5"));
                } else {
                    display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.mm_altar.recipe.3"));
                    display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.mm_altar.recipe.4"));
                }
            });
            event.displays().register(INFO, (_, requirement, display) -> {
                for (String key : requirement.payload()) display.information(JeiRecipeDisplay.Text.of(() -> key));
            });
        }
    }
}
