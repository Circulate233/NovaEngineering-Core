package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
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
public final class TidalGeneratorMachine {
    public static final ResourceLocation POOL_ID = id("tidal_generator/recipes");
    public static final String TITLE = "tile.novaeng_core.tidal_generator.name";

    private static final ResourceLocation ALLOY_BLOCK = new ResourceLocation("tconevo", "metal_block");
    private static final ResourceLocation RESOURCE_BLOCK = new ResourceLocation("avaritia", "block_resource");
    private static final BlockPos UPGRADE_POSITION = new BlockPos(0, -1, 0);
    private static final MachineType TYPE = MachineType.builder(id("tidal_generator"), () -> TITLE, id("tidal_generator/structure"))
                                                       .saveRevision("tidal-generator-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .recreated(StructureTier.TYPE)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureTier.capture(TidalGeneratorMachine::structureTier))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private TidalGeneratorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    private static int structureTier(MachineInstance machine) {
        var state = structureBlock(machine, UPGRADE_POSITION);
        if (state == null) return 0;
        var block = state.getBlock();
        int metadata = block.getMetaFromState(state);
        if (ALLOY_BLOCK.equals(block.getRegistryName()) && metadata == 2) return 1;
        if (RESOURCE_BLOCK.equals(block.getRegistryName()) && metadata == 1) return 2;
        return 0;
    }
}
