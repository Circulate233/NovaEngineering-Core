package github.kasuminova.novaeng.common.util;

import ae2.api.stacks.AEFluidKey;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.List;

public final class MachineCoolants {

    public static final MachineCoolants INSTANCE = new MachineCoolants();

    private final ObjectArrayList<Coolant> coolants = new ObjectArrayList<>(6);

    private MachineCoolants() {
    }

    public void init() {
        coolants.clear();
        Fluid water = FluidRegistry.WATER;
        Fluid steam = FluidRegistry.getFluid("steam");
        if (steam != null) {
            coolants.add(new Coolant(new FluidStack(water, 1), new FluidStack(steam, 1), 15));
        }

        Fluid ice = FluidRegistry.getFluid("ice");
        if (ice != null) {
            coolants.add(new Coolant(new FluidStack(ice, 1), new FluidStack(water, 1), 30));
        }

        Fluid ic2Coolant = FluidRegistry.getFluid("ic2coolant");
        Fluid ic2HotCoolant = FluidRegistry.getFluid("ic2hot_coolant");
        if (ic2Coolant != null && ic2HotCoolant != null) {
            coolants.add(new Coolant(new FluidStack(ic2Coolant, 1), new FluidStack(ic2HotCoolant, 1), 90));
        }

        Fluid liquidHelium = FluidRegistry.getFluid("liquid_helium");
        Fluid helium = FluidRegistry.getFluid("helium");
        if (liquidHelium != null && helium != null) {
            coolants.add(new Coolant(new FluidStack(liquidHelium, 1), new FluidStack(helium, 320), 170));
        }

        Fluid liquidNitrogen = FluidRegistry.getFluid("liquid_nitrogen");
        Fluid nitrogen = FluidRegistry.getFluid("nitrogen");
        if (liquidNitrogen != null && nitrogen != null) {
            coolants.add(new Coolant(new FluidStack(liquidNitrogen, 1), new FluidStack(nitrogen, 320), 190));
        }

        Fluid cryotheum = FluidRegistry.getFluid("cryotheum");
        if (cryotheum != null) {
            coolants.add(new Coolant(new FluidStack(cryotheum, 1), null, 240));
        }
    }

    public List<Coolant> getCoolants() {
        return coolants;
    }

    public record Coolant(FluidStack input, @Nullable FluidStack output, int coolantUnit,
                          AEFluidKey inputKey, @Nullable AEFluidKey outputKey) {
        private Coolant(FluidStack input, @Nullable FluidStack output, int coolantUnit) {
            this(input, output, coolantUnit, AEFluidKey.of(input), output == null ? null : AEFluidKey.of(output));
        }
    }
}
