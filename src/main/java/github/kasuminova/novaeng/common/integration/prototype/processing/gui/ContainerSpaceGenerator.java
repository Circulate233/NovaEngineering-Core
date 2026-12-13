package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.container.guisync.GuiSync;
import com.circulation.prototype_eng.api.machine.MachineControllerHost;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.SpaceGeneratorState;
import net.minecraft.entity.player.InventoryPlayer;
import org.jetbrains.annotations.Nullable;

public final class ContainerSpaceGenerator extends ContainerConfiguredMachine {
    private static final String ENERGY_SPEED = "energySpeed";
    private static final String FLUID_SPEED = "fluidSpeed";
    @GuiSync(3)
    public double energySpeed;
    @GuiSync(4)
    public int fluidSpeed;

    public ContainerSpaceGenerator(InventoryPlayer player, MachineControllerHost tile) {
        super(player, tile, 2, 0, false);
        registerClientAction(ENERGY_SPEED, Double.class, 24, value -> {
            if (value != null && Double.isFinite(value))
                updateConfiguration(machine -> SpaceGeneratorState.get(machine).setEnergySpeed(value));
        });
        registerClientAction(FLUID_SPEED, Integer.class, 16, value -> {
            if (value != null) updateConfiguration(machine -> SpaceGeneratorState.get(machine).setFluidSpeed(value));
        });
    }

    public void selectEnergySpeed(double value) {
        sendClientAction(ENERGY_SPEED, value);
    }

    public void selectFluidSpeed(int value) {
        sendClientAction(FLUID_SPEED, value);
    }

    @Override
    protected void captureSettings(@Nullable MachineInstance machine) {
        var state = machine == null ? null : SpaceGeneratorState.get(machine);
        energySpeed = state == null ? 0 : state.energySpeed();
        fluidSpeed = state == null ? 0 : state.fluidSpeed();
    }
}
