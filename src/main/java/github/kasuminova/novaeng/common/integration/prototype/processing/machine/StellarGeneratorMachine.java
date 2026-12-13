package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureBlock;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StellarGeneratorMachine {
    public static final ResourceLocation POOL_ID = id("stellargenerator/recipes");
    public static final String TITLE = "tile.novaeng_core.stellargenerator.name";

    private static final ResourceLocation ALLOY_BLOCK = new ResourceLocation("tconevo", "metal_block");
    private static final BlockPos ALLOY_POSITION = new BlockPos(0, 7, 4);
    private static final MachineType TYPE = MachineType.builder(id("stellargenerator"), () -> TITLE, id("stellargenerator/structure"))
                                                       .saveRevision("stellargenerator-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .recreated(StructureTier.TYPE)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureTier.capture(StellarGeneratorMachine::structureTier))
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 8_000)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private StellarGeneratorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    private static int structureTier(MachineInstance machine) {
        var state = structureBlock(machine, ALLOY_POSITION);
        return state != null && ALLOY_BLOCK.equals(state.getBlock().getRegistryName())
            && state.getBlock().getMetaFromState(state) == 2 ? 1 : 0;
    }
}
