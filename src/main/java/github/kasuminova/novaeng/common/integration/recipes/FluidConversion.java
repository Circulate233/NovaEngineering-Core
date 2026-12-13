package github.kasuminova.novaeng.common.integration.recipes;

import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import singulariteam.eternalsingularity.item.EternalSingularityItem;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class FluidConversion {
    private static final Reference2ObjectOpenHashMap<World, ReferenceOpenHashSet<EntityItem>> ACTIVE = new Reference2ObjectOpenHashMap<>();
    private static Recipe recipe;

    private FluidConversion() {
    }

    public static void register() {
        var catalyst = EternalSingularityItem.instance;
        var input = FluidRegistry.getFluid("ic2uu_matter");
        var output = FluidRegistry.getFluid("crystalloid");
        if (catalyst != null && input != null && output != null && output.canBePlacedInWorld()) {
            recipe = new Recipe(catalyst, input, output, 0.1F);
        }
    }

    public static @Nullable Recipe recipe() {
        return recipe;
    }

    @SubscribeEvent
    public static void dropped(EntityJoinWorldEvent event) {
        var world = event.getWorld();
        if (recipe != null && !world.isRemote && event.getEntity() instanceof EntityItem entity
            && entity.getItem().getItem() == recipe.catalyst()) {
            ACTIVE.computeIfAbsent(world, _ -> new ReferenceOpenHashSet<>()).add(entity);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        var entities = ACTIVE.get(event.world);
        if (entities == null) return;
        var iterator = entities.iterator();
        while (iterator.hasNext()) {
            var entity = iterator.next();
            var stack = entity.getItem();
            if (!entity.isEntityAlive() || entity.world != event.world || stack.getItem() != recipe.catalyst()) {
                iterator.remove();
                continue;
            }
            var pos = new BlockPos(entity);
            if (!event.world.isBlockLoaded(pos, false)) {
                iterator.remove();
                continue;
            }
            var state = event.world.getBlockState(pos);
            if (FluidRegistry.lookupFluidForBlock(state.getBlock()) != recipe.input()
                || state.getBlock().getMetaFromState(state) != 0) continue;
            if (event.world.rand.nextFloat() < recipe.chance()) {
                event.world.setBlockState(pos, recipe.output().getBlock().getDefaultState());
            }
            stack.shrink(1);
            if (stack.isEmpty()) {
                entity.setDead();
                iterator.remove();
            } else {
                entity.setItem(stack);
            }
        }
        if (entities.isEmpty()) ACTIVE.remove(event.world);
    }

    @SubscribeEvent
    public static void worldUnload(WorldEvent.Unload event) {
        ACTIVE.remove(event.getWorld());
    }

    public record Recipe(Item catalyst, Fluid input, Fluid output, float chance) {
        public ItemStack displayItem() {
            return new ItemStack(catalyst);
        }
    }
}
