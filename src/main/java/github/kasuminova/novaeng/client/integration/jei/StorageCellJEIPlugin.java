package github.kasuminova.novaeng.client.integration.jei;

import github.kasuminova.novaeng.common.integration.ae2.NonUniversalStorageCells;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

@JEIPlugin
@SuppressWarnings("unused") // Discovered by JEI through the annotation.
public final class StorageCellJEIPlugin implements IModPlugin {
    @Override
    public void register(final IModRegistry registry) {
        final var blacklist = registry.getJeiHelpers().getIngredientBlacklist();
        final var disabledItems = NonUniversalStorageCells.getDisabledItems();
        for (int index = 0, size = disabledItems.size(); index < size; index++) {
            final Item item = disabledItems.get(index);
            // The wildcard also hides charged portable cells and other NBT variants.
            blacklist.addIngredientToBlacklist(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
        }
    }
}
