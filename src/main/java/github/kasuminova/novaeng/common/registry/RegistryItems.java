package github.kasuminova.novaeng.common.registry;

import ae2.core.definitions.ItemDefinition;
import github.kasuminova.novaeng.NovaEngineeringCore;
import github.kasuminova.novaeng.client.renderer.EStorageEnergyCellItemRenderer;
import github.kasuminova.novaeng.common.item.ItemRawOre;
import github.kasuminova.novaeng.common.item.estorage.ItemBlockEStorageEnergyCell;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@SuppressWarnings({"MethodMayBeStatic", "UnusedReturnValue"})
public class RegistryItems {
    public static final List<Item> ITEMS_TO_REGISTER = new ObjectArrayList<>();
    public static final List<Item> ITEM_MODELS_TO_REGISTER = new ObjectArrayList<>();
    public static final Map<String, Item> ITEM_CUSTOM_MODELS_TO_REGISTER = new Object2ObjectLinkedOpenHashMap<>();
    private static final List<ItemDefinition<?>> DEFINITIONS = new ObjectArrayList<>();

    public static <T extends Item> ItemDefinition<T> define(String path, T item) {
        var definition = new ItemDefinition<>(new ResourceLocation(Tags.MOD_ID, path), item, null);
        DEFINITIONS.add(definition);
        return definition;
    }

    public static void registerItems() {
        ITEMS_TO_REGISTER.forEach(RegistryItems::registerItem);
        ITEMS_TO_REGISTER.clear();
    }

    public static void registerItemModels() {
        if (FMLCommonHandler.instance().getSide().isServer()) {
            ITEM_MODELS_TO_REGISTER.clear();
            ITEM_CUSTOM_MODELS_TO_REGISTER.clear();
            return;
        }
        ITEM_MODELS_TO_REGISTER.forEach(RegistryItems::registerItemModel);
        ITEM_MODELS_TO_REGISTER.clear();
        ITEM_CUSTOM_MODELS_TO_REGISTER.forEach((path, item) -> registerItemModel(item, path));
        ITEM_CUSTOM_MODELS_TO_REGISTER.clear();
        setMeshDef();
    }

    @SideOnly(Side.CLIENT)
    private static void setMeshDef() {
        ModelLoader.setCustomMeshDefinition(ItemBlockEStorageEnergyCell.L4, new EStorageEnergyCellItemRenderer(ItemBlockEStorageEnergyCell.L4, "l4"));
        ModelLoader.setCustomMeshDefinition(ItemBlockEStorageEnergyCell.L6, new EStorageEnergyCellItemRenderer(ItemBlockEStorageEnergyCell.L6, "l6"));
        ModelLoader.setCustomMeshDefinition(ItemBlockEStorageEnergyCell.L9, new EStorageEnergyCellItemRenderer(ItemBlockEStorageEnergyCell.L9, "l9"));
    }

    public static <T extends Item> T registerItem(T item) {
        ITEM_MODELS_TO_REGISTER.add(item);
        GenericRegistryPrimer.INSTANCE.register(item);
        return item;
    }

    public static <T extends Item> T registerItem(T item, String modelPath) {
        ITEM_CUSTOM_MODELS_TO_REGISTER.put(modelPath, item);
        GenericRegistryPrimer.INSTANCE.register(item);
        return item;
    }

    public static void registerItemModel(final Item item) {
        NonNullList<ItemStack> list = NonNullList.create();
        ResourceLocation registryName = Objects.requireNonNull(item.getRegistryName());

        item.getSubItems(Objects.requireNonNull(item.getCreativeTab()), list);
        if (list.isEmpty()) {
            ModelLoader.setCustomModelResourceLocation(
                item, 0, new ModelResourceLocation(registryName, "inventory"));
        } else {
            list.forEach(stack -> ModelLoader.setCustomModelResourceLocation(
                item, stack.getItemDamage(), new ModelResourceLocation(registryName, "inventory")));
        }

        NovaEngineeringCore.log.debug("REGISTERED ITEM MODEL: {}", registryName);
    }

    public static void registerItemModel(final Item item, final String modelPath) {
        NonNullList<ItemStack> list = NonNullList.create();
        ResourceLocation registryName = Objects.requireNonNull(item.getRegistryName());
        ResourceLocation modelLocation = new ResourceLocation(registryName.getNamespace(), modelPath);

        item.getSubItems(Objects.requireNonNull(item.getCreativeTab()), list);
        if (list.isEmpty()) {
            ModelLoader.setCustomModelResourceLocation(
                item, 0, new ModelResourceLocation(modelLocation, "inventory"));
        } else {
            list.forEach(stack -> ModelLoader.setCustomModelResourceLocation(
                item, stack.getItemDamage(), new ModelResourceLocation(modelLocation, "inventory")));
        }

        NovaEngineeringCore.log.debug("REGISTERED ITEM MODEL: {}", modelLocation);
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        GenericRegistryPrimer.INSTANCE.wipe(event.getGenericType());

        RegistryCoreItems.init();
        RegistryNetworkItems.init();
        RegistryPackItems.init();
        RegistryExtended.registerItems();
        for (var definition : DEFINITIONS) registerItem(definition.item());

        registerItems();

        GenericRegistryPrimer.INSTANCE.fillRegistry(event.getRegistry().getRegistrySuperType(), event.getRegistry());
        RegistryExtended.registerOreDict();
        for (var i = 0; i < ItemRawOre.regOres.size(); i++) {
            ItemRawOre.regOres.get(i).run();
        }
        ItemRawOre.regOres = null;
    }
}
