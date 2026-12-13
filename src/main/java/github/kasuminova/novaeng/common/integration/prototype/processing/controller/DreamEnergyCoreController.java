package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import com.circulation.circulation_networks.api.EnergyAmount;
import com.circulation.circulation_networks.api.EnergyAmounts;
import com.circulation.circulation_networks.utils.FormatNumberUtils;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MultithreadController;
import net.minecraft.nbt.NBTTagCompound;

import java.math.BigInteger;

public final class DreamEnergyCoreController extends MultithreadController {
    private final EnergyAmount energy = EnergyAmount.obtain(0);

    public DreamEnergyCoreController(MachineType type) {
        super(type);
    }

    public synchronized boolean hasEnergy(long amount) {
        return energy.compareTo(amount) >= 0;
    }

    public synchronized boolean hasEnergy(EnergyAmount amount) {
        return energy.compareTo(amount) >= 0;
    }

    public synchronized boolean tryExtract(EnergyAmount amount) {
        if (energy.compareTo(amount) < 0) return false;
        energy.subtract(amount);
        return true;
    }

    public synchronized EnergyAmount extract(EnergyAmount maximum) {
        var amount = EnergyAmount.obtain(maximum).min(energy);
        energy.subtract(amount);
        return amount;
    }

    public synchronized void receive(EnergyAmount amount) {
        energy.add(amount);
    }

    public synchronized void copyEnergy(EnergyAmount target) {
        target.copyFrom(energy);
    }

    public synchronized boolean hasEnergy() {
        return energy.isPositive();
    }

    public synchronized String formattedEnergy() {
        return FormatNumberUtils.formatNumber(energy);
    }

    public synchronized void saveEnergy(NBTTagCompound saved) {
        if (energy.fitsLong()) saved.setLong("Energy", energy.asLongExact());
        else saved.setByteArray("Energy", energy.asBigInteger().toByteArray());
    }

    public synchronized void restoreEnergy(NBTTagCompound saved) {
        if (saved.hasKey("Energy", 7)) energy.init(new BigInteger(saved.getByteArray("Energy")));
        else energy.init(saved.getLong("Energy"));
        energy.max(EnergyAmounts.ZERO);
    }
}
