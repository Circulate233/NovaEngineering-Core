package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DraconicEquipment;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_PROCESS_PARALLELISM;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_SPEED;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PrecisionAssemblerMachine {
    public static final String TITLE = "tile.novaeng_core.precision_assembler.name";
    public static final ResourceLocation POOL_ID = id("precision_assembler/recipes");
    private static final ComponentType<MachineInstance, State> STATE =
        new ComponentType<>(id("precision_assembler/upgrades"), _ -> new State(), ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("precision_assembler/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = create();

    private PrecisionAssemblerMachine() {
    }

    private static MachineType create() {
        var builder = MachineType.builder(id("precision_assembler"), () -> TITLE, id("precision_assembler/structure"))
                                 .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                 .saveRevision("precision-assembler-v1").recipePool(POOL_ID).requiresNetwork(true)
                                 .attribute(MAX_CONCURRENT_PROCESSES, 6).attribute(PROCESS_PARALLELISM, 4).attribute(MAX_PROCESS_PARALLELISM, 256)
                                 .controllerInventorySlots(2).recreated(STATE).recreated(NETWORK)
                                 .onEvent(ControllerInventoryEvent.class, event -> {
                                     var state = event.machine().components().get(STATE);
                                     state.equipment.update(event);
                                     updateModifiers(event.machine(), state);
                                 })
                                 .onEvent(MachineLifecycleEvent.Loaded.class, event -> {
                                     var state = event.machine().components().get(STATE);
                                     state.equipment.load(event);
                                     updateModifiers(event.machine(), state);
                                 })
                                 .onEvent(MachineStructureUpdateEvent.class, PrecisionAssemblerMachine::structure)
                                 .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, PrecisionAssemblerMachine::adjustEnergy)
                                 .onEvent(MachineGuiInfoEvent.class, PrecisionAssemblerMachine::gui)
                                 .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16));
        for (int slot = 0; slot < 6; slot++)
            builder.workSlot(new WorkSlotDefinition("novaeng.machine.thread.assembly_" + slot));
        return builder.build();
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    private static void structure(MachineStructureUpdateEvent event) {
        var machine = event.machine();
        var state = machine.components().get(STATE);
        state.powerHatch = 0;
        if (event.formed() && machine.lifecycle().host() instanceof MachineStructureHost host
            && host.structureConfiguration() != null) {
            var transform = StructureTransform.of(host.structureConfiguration().orientation());
            var position = transform.applyAt(host.identity().controllerPos(), new BlockPos(0, 4, 0));
            var block = host.world().getBlockState(position).getBlock().getRegistryName();
            if (block != null && "prototype_eng".equals(block.getNamespace())) {
                state.powerHatch = switch (block.getPath()) {
                    case "energy_input_hatch_6", "energy_mixed_hatch_6" -> 6;
                    case "energy_input_hatch_7", "energy_mixed_hatch_7" -> 7;
                    default -> 0;
                };
            }
        }
        updateModifiers(machine, state);
    }

    private static void updateModifiers(MachineInstance machine, State state) {
        int level = state.equipment.level();
        double duration = switch (level) {
            case 1 -> 0.95;
            case 2 -> 0.90;
            default -> 1;
        };
        if (state.powerHatch == 7) duration *= 0.6;
        machine.attributes().setBase(PROCESS_SPEED, 1 / duration);
        state.energyMultiplier = switch (level) {
            case 1 -> 1.5;
            case 2 -> 2;
            default -> 1;
        };
        if (state.powerHatch == 6) state.energyMultiplier *= 0.9;
        else if (state.powerHatch == 7) state.energyMultiplier *= 1.6;
    }

    @SuppressWarnings("unchecked")
    private static void adjustEnergy(RecipeTickEvent event) {
        if (event.phase() != RecipeEvent.Phase.PRE) return;
        var requirements = event.process().recipe().requirements().get(RecipeRequirements.ENERGY);
        if (requirements == null) return;
        double multiplier = event.machine().components().get(STATE).energyMultiplier;
        for (int index = 0; index < requirements.size(); index++) {
            var energy = (RecipeRequirement<EnergyRequirement>) requirements.get(index);
            energyRate(event, energy, "precision_assembler", Math.round(multiplier * energy.payload().inputPerTick()), -1);
        }
    }

    private static void gui(MachineGuiInfoEvent event) {
        int level = event.machine().components().get(STATE).equipment.level();
        if (level > 0)
            event.addLine(new TextComponentTranslation(level == 2 ? "jei.ctrl.ex.chaos" : "jei.ctrl.ex.dragon"));
    }

    public static void requireUpgrade(RecipeBuilder builder, int level) {
        builder.onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event ->
            event.phase() == RecipeEvent.Phase.PRE && event.machine().components().get(STATE).equipment.level() < level
                ? new ProcessResult.Blocked("novaeng.failed.equipment") : ProcessResult.SUCCESS);
        RecipeInformation.add(builder,
            RecipeInformation
                .line(level == 2 ? "novaeng.precision_assembler.jei.chaos" : "novaeng.precision_assembler.jei.dragon"));
    }

    private static final class State {
        private final DraconicEquipment equipment = new DraconicEquipment();
        private double energyMultiplier = 1;
        private int powerHatch;
    }
}
