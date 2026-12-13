package github.kasuminova.novaeng.client.handler;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.core.definitions.AEBlocks;
import com.meteor.extrabotany.common.item.ModItems;
import com.sosnitzka.taiga.Items;
import com.xinyihl.ymadditions.common.registry.Registry;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.recipes.RawMineralRecipes;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.common.util.LocalizedItemText;
import github.kasuminova.novaeng.novaeng_core.Tags;
import glodblock.com.github.items.Scanner;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import morph.avaritia.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import team.chisel.common.init.ChiselItems;
import xyz.phanta.tconevo.init.TconEvoItems;

import java.util.Collections;
import java.util.List;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class PackItemTooltips {
    private PackItemTooltips() {
    }

    @SubscribeEvent
    public static void append(ItemTooltipEvent event) {
        var id = event.getItemStack().getItem().getRegistryName();
        if (id == null) return;
        var prefix = Tags.MOD_ID.equals(id.getNamespace())
            ? "tooltip.novaeng_core.pack." + id.getPath() + '.'
            : "tooltip.novaeng_core.pack_external." + id.getNamespace() + '.' + id.getPath() + '.'
            + event.getItemStack().getMetadata() + '.';
        if (I18n.hasKey(prefix + "clear") && event.getToolTip().size() > 1) {
            event.getToolTip().subList(1, event.getToolTip().size()).clear();
        }
        for (int line = 0; I18n.hasKey(prefix + line); line++) {
            event.getToolTip().add(I18n.format(prefix + line));
        }
        var display = event.getItemStack().getSubCompound("display");
        if (display != null) {
            var lines = display.getTagList(LocalizedItemText.LORE, 8);
            for (int i = 0; i < lines.tagCount(); i++) {
                var text = ITextComponent.Serializer.jsonToComponent(lines.getStringTagAt(i));
                if (text != null) event.getToolTip().add(text.getFormattedText());
            }
        }
        if (RawMineralRecipes.canGrind(event.getItemStack().getItem())) {
            event.getToolTip().add(I18n.format("tooltip.novaeng_core.raw_gem.astral_grindstone"));
        }
        var stack = event.getItemStack();
        var tooltip = event.getToolTip();
        var tag = stack.getTagCompound();
        var item = stack.getItem();
        if (item == ItemsAS.shiftingStar) {
            if (tag != null && tag.hasKey("astralsorcery", 10) && tag.getCompoundTag("astralsorcery").isEmpty()) {
                numbered(tooltip, "new.astralsorcery.shiftingstar.tooltips", 1, 3);
            }
        } else if (item instanceof Scanner) {
            numbered(tooltip, "new.orevisualdetector.tooltips", 0, 1);
            int mode = tag != null && tag.hasKey("mode") ? tag.getByte("mode") : 1;
            if (mode >= 0 && mode <= 3) {
                tooltip.add(I18n.format("new.orevisualdetector.advanced.tooltipsbasic")
                    + I18n.format("new.orevisualdetector.advanced.tooltips" + mode));
            }
            tooltip.add(I18n.format("new.orevisualdetector.tooltips2"));
        } else if (item == vazkii.botania.common.item.ModItems.lexicon) {
            tooltip.add(I18n.format("new.botania.lexicon.tooltips"));
        } else if (item == ChiselItems.chisel_iron || item == ChiselItems.chisel_diamond || item == ChiselItems.chisel_hitech) {
            numbered(tooltip, "new.chisel.tooltips", 1, 2);
        } else if (item == Items.obsidioriteIngot) {
            tooltip.add(I18n.format("new.taiga.ingot.tooltips1"));
        } else if (item == WizardryItems.grand_crystal) {
            numbered(tooltip, "new.ebwizardry.crystal.tooltips", 1, 2);
        } else if (item == ItemsAS.fragmentCapsule) {
            tooltip.add(I18n.format("new.astralsorcery.capsule.tooltips1"));
        } else if (item == RegistryPackItems.MINERAL_PROBE.item()) {
            numbered(tooltip, "new.pack_materials.tky.tooltips", 1, 2);
        } else if (item == RegistrarBloodMagicItems.MONSTER_SOUL) {
            tooltip.add(I18n.format(stack.getMetadata() == 0
                ? "new.bloodmagic.crystal.tooltips1" : "new.bloodmagic.demon_crystal.tooltips1"));
        } else if (item == Item.getItemFromBlock(Blocks.STONE)) {
            if (tag != null && tag.getByte("error") == 1) numbered(tooltip, "new.ie.excavator.error", 0, 1);
        } else if (item == ModItems.lens) {
            if (stack.getMetadata() == 6) named(tooltip, "new.botania.lens6.tooltips1", ModItems.rewardbags, 0);
        } else if (item == ModItems.silenteternity) {
            named(tooltip, "new.botania.silenteternity.tooltips1", ModItems.rewardbags, 0);
        } else if (item == ModItems.material) {
            if (stack.getMetadata() == 3) named(tooltip, "new.botania.material3.tooltips1", ModItems.treasure, 0);
        } else if (item == ModItems.rewardbags) {
            tooltip.add(I18n.format("new.botania.specialbag.tooltips1"));
        } else if (item == RegistrarBloodMagicItems.BLOOD_SHARD) {
            named(tooltip, "new.bloodmagic.blood_shard.tooltips1", RegistrarBloodMagicItems.BOUND_SWORD, 0);
            named(tooltip, "new.bloodmagic.blood_shard.tooltips2", TconEvoItems.METAL, 25);
        } else if (item == RegistrarBloodMagicItems.BOUND_SWORD) {
            tooltip.add(I18n.format("new.bloodmagic.bound_sword.tooltips1"));
        } else if (id.toString().equals("mekanismmultiblockmachine:largewindgenerator")) {
            tooltip.add(I18n.format("new.mekanism.multiblockgenerator.tooltips1"));
        } else if (item == Registry.itemNetworkHub) {
            numbered(tooltip, "new.network_hub.tooltip.", 0, 1);
            named(tooltip, "new.network_hub.tooltip.2", AEBlocks.CREATIVE_ENERGY_CELL.asItem(), 0);
        } else if (item == Item.getItemFromBlock(com.meteor.extrabotany.common.block.ModBlocks.manaliquefying)) {
            lines(tooltip, GuiScreen.isShiftKeyDown()
                ? "new.block.manaliquefaction.tooltips.shift" : "new.block.manaliquefaction.tooltips");
        } else if (item == Item.getItemFromBlock(BlocksAS.blockAltar)) {
            collector(tooltip, ModBlocks.compressedCraftingTable, 0, 100);
        } else if (item == ItemsAS.wand) {
            collector(tooltip, BlocksAS.blockMarble, 6, 50);
        } else if (item == RegistryPackItems.RAINBOW_CORE.item()) {
            tooltip.add(I18n.format("new.item.core.rainbow"));
        } else if (item == RegistryPackItems.MANA_CORE.item()) {
            tooltip.add(I18n.format("new.item.core.mana"));
        } else if (item == RegistryPackItems.ELEMENT_CORE.item()) {
            tooltip.add(I18n.format("new.item.core.element"));
        } else if (item == RegistryPackItems.SOUL_CORE.item()) {
            tooltip.add(I18n.format("new.item.core.soul"));
        } else if (item == RegistryPackItems.ECLIPSE_CORE.item()) {
            tooltip.add(I18n.format("new.item.core.eclipse"));
        } else if (item == RegistryPackItems.FORGOTTEN_CORE.item()) {
            numbered(tooltip, "new.item.core.forgotten.", 0, 1);
        } else if (item == RegistryPackItems.LIFE_REGENERATION_CORE.item()) {
            tooltip.add(I18n.format("new.item.core.life_regeneration"));
        } else if (Tags.MOD_ID.equals(id.getNamespace())) {
            coreItem(tooltip, id.getPath());
        }
    }

    private static void coreItem(List<String> tooltip, String path) {
        if (path.endsWith("_star_map")) {
            var key = "new.item.map." + path.substring(0, path.length() - "_map".length()) + ".tooltips";
            if (I18n.hasKey(key)) lines(tooltip, key);
            return;
        }
        int tier = path.lastIndexOf("_subsystem_l");
        if (tier < 0 || !path.startsWith("extendable_")) return;
        var difficulty = switch (path.substring(tier + "_subsystem_l".length())) {
            case "4" -> "§b§l§n5§b.9";
            case "6" -> "§5§l§n7§5.9";
            case "9" -> "§6§l§n9§6.6";
            default -> null;
        };
        if (difficulty != null) tooltip.add(I18n.format("new.difficulty.tooltip") + difficulty);
    }

    private static void numbered(List<String> tooltip, String prefix, int first, int last) {
        for (int line = first; line <= last; line++) tooltip.add(I18n.format(prefix + line));
    }

    private static void named(List<String> tooltip, String key, Item item, int meta) {
        tooltip.add(I18n.format(key, new ItemStack(item, 1, meta).getDisplayName()));
    }

    private static void collector(List<String> tooltip, Block block, int meta, int crystalSize) {
        lines(tooltip, "new.as.tooltips", new ItemStack(block, 1, meta).getDisplayName(), crystalSize);
    }

    private static void lines(List<String> tooltip, String key, Object... parameters) {
        Collections.addAll(tooltip, I18n.format(key, parameters).split("&n"));
    }
}
