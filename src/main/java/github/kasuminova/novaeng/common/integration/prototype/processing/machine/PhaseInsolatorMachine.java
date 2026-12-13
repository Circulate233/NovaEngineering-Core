package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PhaseInsolatorMachine {
    public static final ResourceLocation POOL_ID = id("phaseinsolator/recipes");
    public static final String TITLE = "tile.novaeng_core.phaseinsolator.name";
    public static final ResourceLocation CULTIVATION = id("phaseinsolator/cultivation");
    public static final ResourceLocation CHARGING = id("phaseinsolator/charging");
    public static final ComponentType<MachineInstance, Fertilizer> FERTILIZER =
        new ComponentType<>(id("phaseinsolator/fertilizer"), _ -> new Fertilizer(), ObjectLists.emptyList());
    private static final MachineComponentCodec<Fertilizer> FERTILIZER_CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, Fertilizer fertilizer) {
            var data = new NBTTagCompound();
            data.setInteger("Amount", fertilizer.amount);
            return data;
        }

        @Override
        public Fertilizer restore(MachineInstance owner, Fertilizer fertilizer, NBTTagCompound data) {
            fertilizer.amount = data.getInteger("Amount");
            return fertilizer;
        }
    };

    private static final MachineType TYPE = buildType();

    private PhaseInsolatorMachine() {
    }

    private static MachineType buildType() {
        var builder = MachineType.builder(id("phaseinsolator"), () -> TITLE, id("phaseinsolator/structure"))
                                 .saveRevision("phaseinsolator-v1")
                                 .recipePool(POOL_ID)
                                 .requiresNetwork(false)
                                 .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 1_311)
                                 .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 10)
                                 .component(FERTILIZER, FERTILIZER_CODEC)
                                 .onEvent(MachineGuiInfoEvent.class, event -> event.addLine(new TextComponentTranslation("novaeng.processing.fertilizer.stored")
                                     .appendText(" " + event.machine().components().get(FERTILIZER).amount())))
                                 .workSlot(new WorkSlotDefinition("novaeng.phaseinsolator.thread.fertilizer", ObjectSets.singleton(CHARGING)))
                                 .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16));
        var cultivation = ObjectSets.singleton(CULTIVATION);
        for (int index = 0; index < 9; index++) {
            builder.workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_" + index, cultivation));
        }
        return builder.build();
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static final class Fertilizer {
        private int amount;

        public int amount() {
            return amount;
        }

        public void change(int delta) {
            amount += delta;
        }
    }
}
