package github.kasuminova.novaeng.common.item;

import github.kasuminova.novaeng.common.core.CreativeTabNovaEng;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemBasic extends Item {

    private final boolean glint;
    private final boolean beaconPayment;

    public ItemBasic() {
        this(1);
    }

    public ItemBasic(final int maxStack) {
        this(maxStack, false);
    }

    public ItemBasic(final int maxStack, final boolean glint) {
        this(maxStack, glint, false);
    }

    public ItemBasic(final int maxStack, final boolean glint, final boolean beaconPayment) {
        this.glint = glint;
        this.beaconPayment = beaconPayment;
        this.setMaxStackSize(maxStack);
        this.setCreativeTab(CreativeTabNovaEng.INSTANCE);

    }

    @Override
    public boolean hasEffect(final ItemStack stack) {
        return this.glint;
    }

    @Override
    public boolean isBeaconPayment(final ItemStack stack) {
        return this.beaconPayment;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(final ItemStack stack, @Nullable final World world, final List<String> lines, final ITooltipFlag flag) {
        for (int i = 0; I18n.hasKey(this.getTranslationKey() + ".tooltip." + i); i++) {
            lines.add(I18n.format(this.getTranslationKey() + ".tooltip." + i));
        }
    }

}
