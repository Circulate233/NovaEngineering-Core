package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.data.DataComponents;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.structure.StructurePredicates;
import com.circulation.prototype_eng.api.structure.StructureQuery;
import com.circulation.prototype_eng.api.structure.json.StructurePredicateRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.IllumPoolState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.IllumPoolControllerTile;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.tile.network.TileCollectorCrystal;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.Objects;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class IllumPoolMachine {
    public static final ResourceLocation POOL_ID = id("illum_pool");
    public static final ResourceLocation INFUSION = id("illum_pool/infusion");
    public static final ResourceLocation CHARGING = id("illum_pool/charging");
    private static final MachineType TYPE = MachineType.builder(id("illum_pool"),
                                                           () -> "tile.novaeng_core.illum_pool.name", id("illum_pool/structure"))
                                                       .saveRevision("illum-pool-v1").requiresNetwork(false).executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .component(IllumPoolState.TYPE, IllumPoolState.CODEC)
                                                       .recreated(DataComponents.MACHINE)
                                                       .workSlot(new WorkSlotDefinition("novaeng.illum_pool.thread.name.illum", ObjectSets.singleton(INFUSION)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.illum_pool.thread.name.mana", ObjectSets.singleton(CHARGING)))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 2)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 256)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 256)
                                                       .recipePool(POOL_ID).processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .onEvent(MachineStructureUpdateEvent.class, IllumPoolState::structure)
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, IllumPoolState::sync).build();
    private static final StructureQuery<NBTTagCompound> CRYSTAL = new StructureQuery<>(id("illum_pool/crystal"),
        (world, pos) -> {
            if (!(world.getTileEntity(pos) instanceof TileCollectorCrystal crystal)) return null;
            var properties = crystal.getCrystalProperties();
            var tag = new NBTTagCompound();
            tag.setInteger("size", properties.getSize());
            tag.setInteger("purity", properties.getPurity());
            tag.setInteger("polishing", properties.getCollectiveCapability());
            return tag;
        }, NBTTagCompound::copy, Objects::equals);

    private IllumPoolMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
        GameRegistry.registerTileEntity(IllumPoolControllerTile.class, id("illum_pool_controller"));
        event.controllerFactory(TYPE.id(), IllumPoolControllerTile::block);
    }

    @SubscribeEvent
    public static void predicates(StructurePredicateRegistrationEvent event) {
        event.registry().register(id("illum_collector_crystal"), ObjectSets.emptySet(),
            (_, _) -> StructurePredicates.test(CRYSTAL, Objects::nonNull));
    }
}
