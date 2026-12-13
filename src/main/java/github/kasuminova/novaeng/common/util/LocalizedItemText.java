package github.kasuminova.novaeng.common.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

/**
 * Translatable item presentation, resolved by the client that views the stack.
 */
public final class LocalizedItemText {
    public static final String LORE = "novaengLocalizedLore";

    private LocalizedItemText() {
    }

    public static NBTTagString line(String key, Object... arguments) {
        return new NBTTagString(ITextComponent.Serializer.componentToJson(new TextComponentTranslation(key, arguments)));
    }

    public static void name(NBTTagCompound display, String key) {
        display.removeTag("Name");
        display.setString("LocName", key);
    }

    public static void lore(NBTTagCompound display, String... keys) {
        var lines = new NBTTagList();
        for (var key : keys) lines.appendTag(line(key));
        display.removeTag("Lore");
        display.setTag(LORE, lines);
    }
}
