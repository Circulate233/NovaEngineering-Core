package github.kasuminova.novaeng.common.integration.prototype.processing.structure;

import WayofTime.bloodmagic.altar.AltarTier;
import WayofTime.bloodmagic.altar.ComponentType;
import WayofTime.bloodmagic.altar.IAltarComponent;
import WayofTime.bloodmagic.api.impl.BloodMagicAPI;
import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeWorkBudget;
import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.api.structure.MachineStructure;
import com.circulation.prototype_eng.api.structure.StructureDefinitions;
import com.circulation.prototype_eng.api.structure.StructureDisplay;
import com.circulation.prototype_eng.api.structure.StructureMatch;
import com.circulation.prototype_eng.api.structure.StructureMatchResult;
import com.circulation.prototype_eng.api.structure.StructureOperation;
import com.circulation.prototype_eng.api.structure.StructurePattern;
import com.circulation.prototype_eng.api.structure.StructurePredicate;
import com.circulation.prototype_eng.api.structure.StructurePredicateResult;
import com.circulation.prototype_eng.api.structure.StructurePredicates;
import com.circulation.prototype_eng.api.structure.StructurePreviewProvider;
import com.circulation.prototype_eng.api.structure.StructureQueries;
import com.circulation.prototype_eng.api.structure.StructureQuery;
import com.circulation.prototype_eng.api.structure.StructureReadPlan;
import com.circulation.prototype_eng.api.structure.StructureSnapshot;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import com.circulation.prototype_eng.block.HatchBlocks;
import com.circulation.prototype_eng.block.MEAssemblyBlocks;
import com.circulation.prototype_eng.block.ResourceHatchBlock;
import com.circulation.prototype_eng.util.BlockPos2ObjectMap;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BloodAltarMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Objects;
import java.util.function.UnaryOperator;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * The native tier definitions remain the single source of altar geometry and component semantics.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BloodAltarStructures {
    public static final ResourceLocation CRYSTAL_UPGRADE = id("mm_altar/crystal_upgrade");
    public static final ResourceLocation STAR_UPGRADE = id("mm_altar/star_upgrade");
    public static final ResourceLocation UNIVERSAL_UPGRADE = id("mm_altar/universal_upgrade");
    private static final ResourceLocation LIFE_ESSENCE_HATCH = new ResourceLocation("prototype_eng", "life_essence_hatch");
    private static final ResourceLocation ALTAR_DECORATION = new ResourceLocation("chisel", "bloodmagic");
    private static final Object2ObjectOpenHashMap<ComponentType, StructurePredicate> COMPONENTS = new Object2ObjectOpenHashMap<>();

    private BloodAltarStructures() {
    }

    @SubscribeEvent
    public static void structures(MachineRuntimeRegistrationEvent event) {
        MachineStructure child = null;
        var tiers = AltarTier.values();
        for (int index = Math.min(tiers.length, AltarTier.MAXTIERS) - 1; index >= 1; index--) {
            var tier = tiers[index];
            var blocks = new BlockPos2ObjectMap<StructurePredicate>();
            var previous = new Object2ObjectOpenHashMap<BlockPos, ComponentType>();
            for (var component : tiers[index - 1].getAltarComponents()) {
                previous.put(component.getOffset(), component.getComponent());
            }
            for (var component : tier.getAltarComponents()) {
                if (previous.get(component.getOffset()) == component.getComponent()) continue;
                blocks.put(component.getOffset(), component(component.getComponent()));
            }
            var shape = new OptionalTier(StructureDefinitions.template(id("mm_altar/tier_" + tier.toInt()), BlockOrientation.NORTH_UP,
                BlockPos.ORIGIN, false, new StructurePattern(blocks),
                ObjectLists.emptyList(), child == null ? ObjectLists.emptyList() : ObjectLists.singleton(child)));
            event.structure(shape);
            child = shape;
        }
        var base = new BlockPos2ObjectMap<StructurePredicate>();
        base.put(BlockPos.ORIGIN, StructurePredicates.state(RegistrarBloodMagicBlocks.ALTAR.getDefaultState()));
        var altar = StructureDefinitions.template(id("mm_altar/tier_1"), BlockOrientation.NORTH_UP, new BlockPos(0, -4, 0),
            false, new StructurePattern(base), ObjectLists.emptyList(), ObjectLists.singleton(Objects.requireNonNull(child)));
        event.structure(altar);
        var controller = new BlockPos2ObjectMap<StructurePredicate>();
        controller.put(new BlockPos(0, -1, 0), StructurePredicates.test(StructureQueries.BLOCK_STATE, state -> {
            var block = state.getBlock();
            var name = block.getRegistryName();
            return LIFE_ESSENCE_HATCH.equals(name) || ALTAR_DECORATION.equals(name) && block.getMetaFromState(state) == 3;
        }, new StructureDisplay("mm_altar_life_essence", ObjectArrayList.of(
            new StructureDisplay.BlockOption(LIFE_ESSENCE_HATCH, 2, Object2ObjectMaps.emptyMap()),
            new StructureDisplay.BlockOption(ALTAR_DECORATION, 3, Object2ObjectMaps.emptyMap())), null)));
        var itemInput = itemPort(HatchMode.INPUT);
        var itemOutput = itemPort(HatchMode.OUTPUT);
        controller.put(new BlockPos(-3, -5, 0), itemInput);
        controller.put(new BlockPos(0, -5, 3), itemInput);
        controller.put(new BlockPos(3, -5, 0), itemOutput);
        controller.put(new BlockPos(0, -5, -3), itemOutput);
        event.structure(StructureDefinitions.template(BloodAltarMachine.STRUCTURE_ID, BlockOrientation.NORTH_UP,
            BlockPos.ORIGIN, false, new StructurePattern(controller), ObjectLists.emptyList(), ObjectList.of(altar,
                upgrade(event, CRYSTAL_UPGRADE, RegistryPackBlocks.CRYSTALMATRIXFORCEFIELDCONTROLBLOCK, 3, -5, -4),
                upgrade(event, STAR_UPGRADE, RegistryPackBlocks.FALLENSTARFORCEFIELDCONTROLBLOCK, 5, -3, -3),
                upgrade(event, UNIVERSAL_UPGRADE, RegistryPackBlocks.UNIVERSALFORCEFIELDCONTROLBLOCK, 11, -2, -2))));
    }

    private static MachineStructure upgrade(MachineRuntimeRegistrationEvent event, ResourceLocation id,
                                            Block block, int radius, int bottom, int top) {
        var blocks = new BlockPos2ObjectMap<StructurePredicate>();
        var predicate = StructurePredicates.blocks(ObjectLists.singleton(block));
        for (int x = -radius; x <= radius; x += 2 * radius) {
            for (int z = -radius; z <= radius; z += 2 * radius) {
                for (int y = bottom; y <= top; y++) blocks.put(new BlockPos(x, y, z), predicate);
            }
        }
        var upgrade = new OptionalTier(StructureDefinitions.template(id, BlockOrientation.NORTH_UP, BlockPos.ORIGIN,
            false, new StructurePattern(blocks), ObjectLists.emptyList(), ObjectLists.emptyList()));
        event.structure(upgrade);
        return upgrade;
    }

    private static StructurePredicate itemPort(HatchMode mode) {
        var blocks = new ObjectArrayList<Block>();
        for (var hatch : HatchBlocks.all()) {
            if (hatch instanceof ResourceHatchBlock resource && (resource.mode() == mode || resource.mode() == HatchMode.MIXED))
                blocks.add(resource);
        }
        for (var hatch : MEAssemblyBlocks.resources()) {
            if (hatch.mode() == mode || hatch.mode() == HatchMode.MIXED) blocks.add(hatch);
        }
        blocks.add(MEAssemblyBlocks.pattern());
        blocks.add(MEAssemblyBlocks.mirror());
        return StructurePredicates.blocks(blocks);
    }

    private static StructurePredicate component(ComponentType type) {
        return COMPONENTS.computeIfAbsent(type, BloodAltarStructures::createComponent);
    }

    private static StructurePredicate createComponent(ComponentType type) {
        var states = new ObjectArrayList<>(BloodMagicAPI.INSTANCE.getComponentStates(type));
        // Blood Magic's NOTAIR accepts every non-air, non-liquid material, not just the preview material.
        var query = new StructureQuery<>(id("mm_altar/component/" + type.name().toLowerCase(Locale.ROOT)),
            (world, position) -> {
                var state = world.getBlockState(position);
                if (state.getBlock() instanceof IAltarComponent altar
                    && altar.getType(world, state, position) == type) return true;
                if (type == ComponentType.NOTAIR && state.getMaterial() != Material.AIR
                    && !state.getMaterial().isLiquid()) return true;
                return states.contains(state);
            }, UnaryOperator.identity(), Objects::equals);
        var options = new ObjectArrayList<StructureDisplay.BlockOption>();
        if (type == ComponentType.NOTAIR) {
            options.add(StructureDisplay.BlockOption.of(Blocks.STONEBRICK.getDefaultState(), Object2ObjectMaps.emptyMap()));
        } else {
            for (IBlockState state : states)
                options.add(StructureDisplay.BlockOption.of(state, Object2ObjectMaps.emptyMap()));
        }
        if (options.isEmpty())
            throw new IllegalStateException("Blood Magic has no registered altar components for " + type);
        return StructurePredicates.test(query, Boolean.TRUE::equals, new StructureDisplay("bloodmagic_" + type.name(), options, null));
    }

    /**
     * A missing tier closes its branch; higher-tier remnants cannot form independently.
     */
    private record OptionalTier(MachineStructure definition) implements MachineStructure, StructurePreviewProvider {
        @Override
        public ResourceLocation id() {
            return definition.id();
        }

        @Override
        public BlockOrientation orientation() {
            return definition.orientation();
        }

        @Override
        public boolean hideWorldBlocks() {
            return definition.hideWorldBlocks();
        }

        @Override
        public boolean planReusable() {
            return definition.planReusable();
        }

        @Override
        public BlockPos2ObjectMap<StructureDisplay> displays() {
            return definition.displays();
        }

        @Override
        public MachineStructure transform(StructureTransform rotation) {
            return new OptionalTier(definition.transform(rotation));
        }

        @Override
        public void collectReads(StructureReadPlan.Builder plan, BlockPos anchor, BlockPos controller) {
            definition.collectReads(plan, anchor, controller);
        }

        @Override
        public @Nullable StructureMatch match(StructureSnapshot snapshot, BlockPos anchor, BlockPos controller) {
            return beginMatch(snapshot, anchor, controller).run().match();
        }

        @Override
        @SuppressWarnings("ReturnOfInnerClass")
        // The retained cursor owns this attempt's native matcher and maps its result.
        public StructureOperation<StructureMatchResult> beginMatch(StructureSnapshot snapshot, BlockPos anchor, BlockPos controller) {
            var pending = definition.beginMatch(snapshot, anchor, controller);
            return new StructureOperation<>() {
                @Override
                public boolean advance(RecipeWorkBudget work) {
                    if (complete()) return true;
                    if (!pending.advance(work) || !work.take()) return false;
                    var result = pending.result();
                    if (result.status() == StructurePredicateResult.MISMATCH) {
                        finish(StructureMatchResult.matched(new StructureMatch(OptionalTier.this, anchor, 0,
                            ObjectLists.emptyList(), ObjectLists.emptyList())));
                    } else if (result.status() == StructurePredicateResult.UNAVAILABLE) {
                        finish(result);
                    } else {
                        var match = Objects.requireNonNull(result.match());
                        finish(StructureMatchResult.matched(new StructureMatch(OptionalTier.this,
                            match.origin(), 1, match.blocks(), match.children())));
                    }
                    return true;
                }
            };
        }

        @Override
        public Geometry previewGeometry() {
            var geometry = ((StructurePreviewProvider) definition).previewGeometry();
            return new Geometry(Kind.SLICE, geometry.offset(), 0, 1, BlockPos.ORIGIN, geometry.cells(), geometry.children());
        }
    }
}
