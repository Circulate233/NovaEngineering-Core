package github.kasuminova.novaeng.common.util;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public final class AEStackDisplay {

    private AEStackDisplay() {
    }

    public static ItemStack toItemStack(@Nullable GenericStack stack) {
        if (stack != null && stack.what() instanceof AEItemKey item && stack.amount() <= Integer.MAX_VALUE) {
            return item.toStack((int) stack.amount());
        }
        return GenericStack.wrapInItemStack(stack);
    }
}
