package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.container.guisync.GuiSync;
import com.circulation.prototype_eng.api.machine.MachineControllerHost;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonCloudReceiverMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ECOY7MatterGeneratorMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.StrongColdFissionReactorMachine;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntFunction;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

public final class ContainerMachineMode extends ContainerConfiguredMachine {
    public static final ObjectList<Setting> SETTINGS = ObjectList.of(
        new Setting(ECOY7MatterGeneratorMachine.ID, 0, ECOY7MatterGeneratorMachine.REMOVAL_MODE + 1,
            "novaeng.machine.gui.mode", mode -> switch (mode) {
            case 0 -> new TextComponentTranslation("novaeng.eco_y7.gui.mode.pulse");
            case ECOY7MatterGeneratorMachine.REMOVAL_MODE ->
                new TextComponentTranslation("novaeng.eco_y7.gui.mode.remove");
            default -> new TextComponentTranslation("novaeng.eco_y7.gui.mode.field", mode);
        }, machine -> ECOY7MatterGeneratorMachine.get(machine).mode(),
            (machine, value) -> ECOY7MatterGeneratorMachine.get(machine).selectMode(value)),
        new Setting(StrongColdFissionReactorMachine.ID, 0, StrongColdFissionReactorMachine.RATES.size(),
            "novaeng.reactor_ic2_2.gui.rate_setting",
            mode -> new TextComponentTranslation("novaeng.reactor_ic2_2.gui.rate_choice",
                StrongColdFissionReactorMachine.RATES.getInt(mode)),
            machine -> StrongColdFissionReactorMachine.get(machine).rateSetting(),
            (machine, value) -> StrongColdFissionReactorMachine.get(machine).selectRate(value)),
        new Setting(DysonCloudReceiverMachine.ID, 2, DysonLink.Mode.OPTIONS.size(), "novaeng.dyson.gui.output_mode",
            mode -> new TextComponentTranslation(switch (DysonLink.Mode.OPTIONS.get(mode)) {
                case NONE -> "novaeng.dyson.gui.output.none";
                case ENERGY -> "novaeng.dyson.gui.output.energy";
                case PHOTONS -> "novaeng.dyson.gui.output.photons";
            }), machine -> DysonLink.get(machine).mode().ordinal(),
            (machine, value) -> DysonLink.get(machine).selectMode(DysonLink.Mode.OPTIONS.get(value))));
    private static final String SELECT = "selectMode";
    private final Setting setting;
    @GuiSync(3)
    public int activeSelection = -1;

    private ContainerMachineMode(InventoryPlayer player, MachineControllerHost tile, Setting setting) {
        super(player, tile, 1, setting.controllerSlots, true);
        this.setting = setting;
        registerClientAction(SELECT, Integer.class, 16, value -> {
            if (value != null && value >= 0 && value < setting.choices)
                updateConfiguration(machine -> setting.write.accept(machine, value));
        });
    }

    public Setting setting() {
        return setting;
    }

    public void select(int value) {
        sendClientAction(SELECT, value);
    }

    @Override
    protected void captureSettings(@Nullable MachineInstance machine) {
        activeSelection = machine == null ? -1 : setting.read.applyAsInt(machine);
    }

    public record Setting(ResourceLocation id, int controllerSlots, int choices, String label,
                          IntFunction<ITextComponent> choice,
                          ToIntFunction<MachineInstance> read, ObjIntConsumer<MachineInstance> write) {
        public ContainerMachineMode open(InventoryPlayer player, MachineControllerHost tile) {
            return new ContainerMachineMode(player, tile, this);
        }
    }
}
