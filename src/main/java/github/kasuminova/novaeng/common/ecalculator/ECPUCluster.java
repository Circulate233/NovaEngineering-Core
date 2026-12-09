package github.kasuminova.novaeng.common.ecalculator;

import ae2.api.networking.IGrid;
import ae2.api.networking.IGridNode;
import ae2.api.networking.crafting.CraftingCpuGroup;
import ae2.api.networking.crafting.CraftingJobOptions;
import ae2.api.networking.crafting.ICraftingPlan;
import ae2.api.networking.crafting.ICraftingRequester;
import ae2.api.networking.crafting.ICraftingSubmitResult;
import ae2.api.networking.security.IActionHost;
import ae2.api.networking.security.IActionSource;
import ae2.crafting.execution.CraftingSubmitResult;
import ae2.me.cluster.implementations.CraftingCPUCluster;
import ae2.me.helpers.MachineSource;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorThreadCore;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public final class ECPUCluster extends CraftingCPUCluster implements IActionHost {
    private ECalculatorController pool;
    private ECalculatorThreadCore thread;
    private long extraBytes;

    @Override
    protected ECPUCraftingLogic createCraftingLogic() {
        return new ECPUCraftingLogic(this);
    }

    public ECPUCraftingLogic getECOLogic() {
        return (ECPUCraftingLogic) craftingLogic;
    }

    public ECPUCluster(ECalculatorController controller) {
        super(controller.getPos(), controller.getPos());
        pool = controller;
        machineSrc = new MachineSource(this);
    }

    public ECPUCluster(ECalculatorThreadCore core) {
        super(core.getPos(), core.getPos());
        thread = core;
        machineSrc = new MachineSource(this);
    }

    public void attach(ECalculatorThreadCore core, long bytes, long overhead) {
        thread = core;
        pool = null;
        storage = bytes + overhead;
        extraBytes = overhead;
    }

    public void setCapacity(long bytes, int processors) {
        storage = bytes;
        accelerator = processors;
    }

    public long getExtraBytes() {
        return extraBytes;
    }

    @Override
    public ICraftingSubmitResult submitJob(IGrid grid, ICraftingPlan plan, IActionSource source, ICraftingRequester requester) {
        return submitJob(grid, plan, source, requester, CraftingJobOptions.DEFAULT);
    }

    @Override
    public ICraftingSubmitResult submitJob(IGrid grid, ICraftingPlan plan, IActionSource source,
                                           ICraftingRequester requester, CraftingJobOptions options) {
        var controller = pool;
        if (controller == null || destroyed) return CraftingSubmitResult.CPU_BUSY;
        var target = controller.selectThread();
        if (target == null) return CraftingSubmitResult.CPU_BUSY;
        long extra = target.hasNormalThread() ? 0 : plan.bytes() / 10;
        if (plan.bytes() > controller.getAvailableBytes() - extra) return CraftingSubmitResult.CPU_TOO_SMALL;
        var result = super.submitJob(grid, plan, source, requester, options);
        if (result.successful()) controller.assignJob(this, target, plan.bytes(), extra);
        return result;
    }

    private ECalculatorController controller() {
        return thread == null ? pool : thread.getController();
    }

    @Override
    public IGridNode getActionableNode() {
        return getNode();
    }

    @Override
    public IGridNode getNode() {
        var controller = controller();
        return destroyed || controller == null || controller.getChannel() == null
            ? null : controller.getChannel().getGridNode();
    }

    @Override
    public BlockPos getCorePos() {
        return thread == null ? pool.getPos() : thread.getPos();
    }

    @Override
    public World getLevel() {
        return thread == null ? pool.getWorld() : thread.getWorld();
    }

    @Override
    public void markDirty() {
        if (thread != null) thread.markNoUpdateSync();
        else pool.markNoUpdateSync();
    }

    @Override
    @Nullable
    public CraftingCpuGroup getCpuListGroup() {
        var controller = controller();
        if (controller == null) return null;
        var id = new ResourceLocation(Tags.MOD_ID, "ec/" + getLevel().provider.getDimension() + "/" + controller.getPos().toLong());
        return new CraftingCpuGroup(id, thread == null ? 0 : 1 + controller.getThreadCores().indexOf(thread));
    }
}
