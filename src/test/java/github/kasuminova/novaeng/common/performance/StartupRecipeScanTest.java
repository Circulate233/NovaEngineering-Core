package github.kasuminova.novaeng.common.performance;

import com.gripe.megacells.misc.CompressionService;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import github.kasuminova.novaeng.mixin.megacells.MixinCompressionService;
import github.kasuminova.novaeng.mixin.tconstruct.MixinTinkerMeltingRegistry;
import github.kasuminova.novaeng.testutil.ForgeReflectionEnvironment;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupRecipeScanTest {
    @BeforeAll
    static void initialize() {
        ForgeReflectionEnvironment.initialize();
        Bootstrap.register();
    }

    @Test
    void singleInputMatchesMantleAndNeverEscapesToCustomRecipes() throws Exception {
        final var match = MixinTinkerMeltingRegistry.class.getDeclaredMethod("nova$matchSingle",
            MeltingRecipe.class, ItemStack.class, Operation.class, LocalRef.class);
        match.setAccessible(true);
        final ItemStack wildcard = new ItemStack(Items.IRON_INGOT, 1, OreDictionary.WILDCARD_VALUE);
        final var ores = new ArrayList<>(List.of(wildcard, wildcard));
        final var item = new RecipeMatch.Item(wildcard, 2);
        final var ore = new RecipeMatch.Oredict(ores, 3);
        final List<NonNullList<ItemStack>> escaped = new ArrayList<>();
        final var custom = new RecipeMatch.Item(wildcard, 1) {
            @Override
            public Optional<Match> matches(final NonNullList<ItemStack> stacks) {
                escaped.add(stacks);
                stacks.clear();
                return Optional.empty();
            }
        };
        final var recipes = List.of(new MeltingRecipe(item, FluidRegistry.WATER, 500),
            new MeltingRecipe(custom, FluidRegistry.WATER, 500),
            new MeltingRecipe(ore, FluidRegistry.WATER, 500),
            new MeltingRecipe(item, FluidRegistry.WATER, 500) {
                @Override
                public boolean matches(final ItemStack stack) {
                    return stack.hasTagCompound();
                }
            });
        final List<MeltingRecipe> fallback = new ArrayList<>();
        final Operation<Boolean> original = args -> {
            final MeltingRecipe recipe = (MeltingRecipe) args[0];
            fallback.add(recipe);
            return recipe.matches((ItemStack) args[1]);
        };
        for (final var stack : List.of(new ItemStack(Items.IRON_INGOT, 2, 7), new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.IRON_INGOT), ItemStack.EMPTY)) {
            if (!stack.isEmpty()) stack.setTagCompound(new NBTTagCompound());
            final var ref = new Input();
            fallback.clear();
            for (final var recipe : recipes) {
                assertEquals(recipe.matches(stack), match.invoke(null, recipe, stack, original, ref));
                assertSame(stack, ref.get().getFirst());
            }
            assertEquals(1, ref.writes);
            assertEquals(List.of(recipes.get(1), recipes.get(3)), fallback);
            assertNotSame(escaped.getLast(), ref.get());
            assertNotSame(escaped.getLast(), escaped.get(escaped.size() - 2));
        }
    }

    @Test
    void compressionQueriesMatchInstalledServiceIncludingDynamicCallbacksAndExceptions() throws Exception {
        final List<Integer> calls = new ArrayList<>();
        final NonNullList<Ingredient> ingredients = NonNullList.create();
        final IRecipe recipe = (IRecipe) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{IRecipe.class},
            (proxy, method, args) -> {
                if (!method.getName().equals("getIngredients")) throw new AssertionError(method);
                calls.add(-1);
                return ingredients;
            });
        for (int size = 0; size <= 10; size++) {
            for (final boolean first : List.of(true, false)) {
                final var baseline = CompressionService.class.getDeclaredMethod(first ? "firstIngredient" : "ingredientCount",
                    IRecipe.class);
                final var optimized = MixinCompressionService.class.getDeclaredMethod(first ? "nova$first" : "nova$count",
                    IRecipe.class, CallbackInfoReturnable.class);
                baseline.setAccessible(true);
                optimized.setAccessible(true);
                calls.clear();
                Object expected;
                try {
                    expected = baseline.invoke(null, recipe);
                } catch (InvocationTargetException failure) {
                    expected = failure.getCause().getClass();
                }
                final var trace = List.copyOf(calls);
                calls.clear();
                final var result = new CallbackInfoReturnable<>("test", true);
                Object actual;
                try {
                    optimized.invoke(null, recipe, result);
                    assertTrue(result.isCancelled());
                    actual = result.getReturnValue();
                } catch (InvocationTargetException failure) {
                    actual = failure.getCause().getClass();
                }
                assertEquals(expected, actual);
                assertEquals(trace, calls);
            }
            final int id = size;
            ingredients.add(size == 0 ? Ingredient.EMPTY : new Ingredient(0) {
                @Override
                public ItemStack[] getMatchingStacks() {
                    calls.add(id);
                    if (id == 9) throw new IllegalStateException();
                    return new ItemStack[(calls.size() + id / 2) % 2];
                }
            });
        }
    }

    private static final class Input implements LocalRef<NonNullList<ItemStack>> {
        int writes;
        NonNullList<ItemStack> list;

        public NonNullList<ItemStack> get() {
            return list;
        }

        public void set(final NonNullList<ItemStack> list) {
            writes++;
            this.list = list;
        }
    }
}
