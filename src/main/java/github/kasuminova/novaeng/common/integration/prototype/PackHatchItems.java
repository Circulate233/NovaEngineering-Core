package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.api.storage.HatchTier;
import com.circulation.prototype_eng.block.EnergyHatchBlock;
import com.circulation.prototype_eng.block.HatchBlocks;
import com.circulation.prototype_eng.block.MEAssemblyBlocks;
import com.circulation.prototype_eng.block.ResourceHatchBlock;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * References to PE's already registered hatch items.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PackHatchItems {
    public static Item LIFE_ESSENCE;
    public static Item DEMON_WILL_INPUT;
    public static Item DEMON_WILL_OUTPUT;
    public static Item ME_INPUT;
    public static Item ME_OUTPUT;
    public static Item ME_INTERFACE;

    private PackHatchItems() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void bindItems(RegistryEvent.Register<Item> event) {
        for (var block : HatchBlocks.all()) {
            var item = Item.getItemFromBlock(block);
            if (block instanceof ResourceHatchBlock resource) {
                Family.RESOURCE.bind(resource.mode(), resource.tier().level(), item);
            } else if (block instanceof EnergyHatchBlock energy) {
                Family.ENERGY.bind(energy.mode(), energy.tier().level(), item);
            } else {
                // Mana and Blood Magic blocks do not expose their mode through PE's API.
                var path = block.getRegistryName().getPath();
                if (path.startsWith("mana_")) {
                    int tier = Integer.parseInt(path.substring(path.lastIndexOf('_') + 1));
                    var mode = path.startsWith("mana_input_") ? HatchMode.INPUT
                        : path.startsWith("mana_output_") ? HatchMode.OUTPUT : HatchMode.MIXED;
                    Family.MANA.bind(mode, tier, item);
                } else switch (path) {
                    case "life_essence_hatch" -> LIFE_ESSENCE = item;
                    case "demon_will_input_hatch" -> DEMON_WILL_INPUT = item;
                    case "demon_will_output_hatch" -> DEMON_WILL_OUTPUT = item;
                    default -> {
                    }
                }
            }
        }
        for (var block : MEAssemblyBlocks.resources()) {
            var item = Item.getItemFromBlock(block);
            switch (block.mode()) {
                case INPUT -> ME_INPUT = item;
                case OUTPUT -> ME_OUTPUT = item;
                case MIXED -> ME_INTERFACE = item;
            }
        }
    }

    public enum Family {
        RESOURCE(HatchTier.VALUES.length), ENERGY(HatchTier.VALUES.length), MANA(4);

        private final Item[][] items;

        Family(int tiers) {
            items = new Item[HatchMode.VALUES.length][tiers];
        }

        public Item item(HatchMode mode, int tier) {
            return items[mode.ordinal()][tier - 1];
        }

        private void bind(HatchMode mode, int tier, Item item) {
            items[mode.ordinal()][tier - 1] = item;
        }
    }
}
