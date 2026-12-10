package github.kasuminova.novaeng.mixin.mmce;

import github.kasuminova.novaeng.common.block.BlockGeocentricDrillController;
import github.kasuminova.novaeng.common.block.BlockHyperNetTerminal;
import github.kasuminova.novaeng.common.machine.GeocentricDrill;
import hellfirepvp.modularmachinery.common.block.BlockController;
import hellfirepvp.modularmachinery.common.machine.DynamicMachine;
import hellfirepvp.modularmachinery.common.machine.MachineRegistry;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(MachineRegistry.class)
public class MixinMachineRegistry {

    @Redirect(
        method = "getWaitForLoadMachines",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
            remap = false
        ),
        remap = false
    )
    @SuppressWarnings("SameReturnValue")
    private static boolean filterSpecialMachine(final List<Object> instance, final Object e) {
        DynamicMachine machine = (DynamicMachine) e;
        ResourceLocation registryName = machine.getRegistryName();
        if (registryName.getPath().equals("hypernet_terminal")) {
            BlockController.MACHINE_CONTROLLERS.put(machine, BlockHyperNetTerminal.INSTANCE);
            return true;
        }
        if (registryName.getPath().equals(GeocentricDrill.REGISTRY_NAME.getPath())) {
            BlockController.MACHINE_CONTROLLERS.put(machine, BlockGeocentricDrillController.INSTANCE);
            return true;
        }
        instance.add(e);
        return true;
    }

}
