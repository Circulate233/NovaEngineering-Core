package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOY6MatterGeneratorMachine {
    public static final ResourceLocation POOL_ID = id("eco_y6/recipes");
    public static final String TITLE = "tile.novaeng_core.eco_y6.name";

    private static final BlockPos ENERGY_HATCH = new BlockPos(0, 0, 12);
    private static final BlockPos ITEM_HATCH = new BlockPos(0, 1, 0);
    private static final ComponentType<MachineInstance, Hatches> HATCHES =
        new ComponentType<>(id("eco_y6/hatches"), _ -> new Hatches(), ObjectLists.emptyList());
    private static final MachineType TYPE = MachineType.builder(id("eco_y6"), () -> TITLE, id("eco_y6/structure"))
                                                       .saveRevision("eco-y6-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .recreated(HATCHES)
                                                       .onEvent(MachineStructureUpdateEvent.class, Hatches::update)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private ECOY6MatterGeneratorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static Hatches hatches(MachineInstance machine) {
        return machine.components().get(HATCHES);
    }

    public static final class Hatches {
        private double energyFactor = 1;
        private boolean preserveCrystal;

        private static void update(MachineStructureUpdateEvent event) {
            var state = hatches(event.machine());
            state.energyFactor = 1;
            state.preserveCrystal = false;
            if (!event.formed()) return;
            var energy = structureHatch(event.machine(), ENERGY_HATCH);
            if (energy.energyInput() != null && energy.provider() instanceof ReconfigurableHatch hatch) {
                state.energyFactor = switch (hatch.tier().level()) {
                    case 7 -> 0.93;
                    case 8 -> 0.82;
                    default -> 1;
                };
            }
            var item = structureHatch(event.machine(), ITEM_HATCH);
            state.preserveCrystal = item.resource() != null && item.provider() instanceof ReconfigurableHatch hatch
                && hatch.tier().level() == 7;
            if (state.preserveCrystal) state.energyFactor *= 1.15;
        }

        public double energyFactor() {
            return energyFactor;
        }

        public boolean preserveCrystal() {
            return preserveCrystal;
        }
    }
}
