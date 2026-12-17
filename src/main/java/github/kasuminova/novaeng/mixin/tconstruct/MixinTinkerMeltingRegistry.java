package github.kasuminova.novaeng.mixin.tconstruct;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import github.kasuminova.novaeng.common.performance.RevisionedList;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.library.utils.ListUtil;

import java.util.List;

@Mixin(value = TinkerRegistry.class, remap = false)
public abstract class MixinTinkerMeltingRegistry {
    @Shadow
    private static List<MeltingRecipe> meltingRegistry;

    @Redirect(method = "<clinit>", at = @At(value = "FIELD",
        target = "Lslimeknights/tconstruct/library/TinkerRegistry;meltingRegistry:Ljava/util/List;",
        opcode = Opcodes.PUTSTATIC), require = 1)
    private static void nova$trackMeltingChanges(final List<MeltingRecipe> original) {
        meltingRegistry = new RevisionedList<>(original);
    }

    // Both exact Mantle matchers only iterate the singleton. Keep their actual
    // matching logic (including duplicate ore entries, stack copies and counts).
    @WrapOperation(method = "getMelting", at = @At(value = "INVOKE",
        target = "Lslimeknights/tconstruct/library/smeltery/MeltingRecipe;matches(Lnet/minecraft/item/ItemStack;)Z"),
        require = 0)
    private static boolean nova$matchSingle(final MeltingRecipe recipe, final ItemStack stack,
                                            final Operation<Boolean> original,
                                            @Share("novaInput") final LocalRef<NonNullList<ItemStack>> input) {
        if (recipe == null || recipe.getClass() != MeltingRecipe.class || recipe.input == null || stack == null
            || (recipe.input.getClass() != RecipeMatch.Item.class && recipe.input.getClass() != RecipeMatch.Oredict.class)) {
            return original.call(recipe, stack);
        }
        if (input.get() == null || input.get().getFirst() != stack) input.set(ListUtil.getListFrom(stack));
        return recipe.input.matches(input.get()).isPresent();
    }
}
