package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.structure.*;
import com.circulation.prototype_eng.block.ResourceHatchBlock;
import com.circulation.prototype_eng.block.MEResourceHatchBlock;
import com.circulation.prototype_eng.util.BlockPos2ObjectMap;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.util.List;
import java.util.Objects;

import static github.kasuminova.novaeng.common.integration.prototype.ECOMachines.id;

public final class ECOStructures {
    private ECOStructures() {
    }

    public static MachineStructure create(String name) {
        int tier = Integer.parseInt(name.substring(name.length() - 1));
        String family = name.substring("extendable_".length(), name.indexOf("_subsystem"));
        StructurePattern head;
        StructurePattern slice;
        StructurePattern end;
        int start;
        switch (family) {
            case "digital_storage" -> {
                head = digitalStorageHead(tier);
                slice = digitalStorageSlice(tier);
                end = digitalStorageEnd(tier);
                start = -1;
            }
            case "fabricator" -> {
                head = fabricatorHead(tier);
                slice = fabricatorSlice(tier);
                end = fabricatorEnd(tier);
                start = -2;
            }
            case "calculator" -> {
                head = calculatorHead(tier);
                slice = calculatorSlice(tier);
                end = calculatorEnd(tier);
                start = -2;
            }
            default -> throw new IllegalArgumentException("Unknown ECO structure: " + name);
        }
        List<MachineStructure> tailChildren = ObjectLists.emptyList();
        if (family.equals("calculator")) {
            var visible = new BlockPos2ObjectMap<StructurePredicate>();
            var hidden = new BlockPos2ObjectMap<StructurePredicate>();
            for (var entry : end.blocks().long2ObjectEntrySet()) {
                if (BlockPos.fromLong(entry.getLongKey()).equals(BlockPos.ORIGIN))
                    visible.put(entry.getLongKey(), entry.getValue());
                else hidden.put(entry.getLongKey(), entry.getValue());
            }
            end = new StructurePattern(visible);
            tailChildren = ObjectLists.singleton(StructureDefinitions.template(id(name + "/end_casing"), BlockOrientation.NORTH_UP,
                BlockPos.ORIGIN, true, new StructurePattern(hidden), ObjectLists.emptyList(), ObjectLists.emptyList()));
        }
        var tail = StructureDefinitions.template(id(name + "/end"), BlockOrientation.NORTH_UP,
            new BlockPos(-1, 0, 0), false, end, ObjectLists.emptyList(), tailChildren);
        var extension = StructureDefinitions.slice(id(name + "/extension"), BlockOrientation.NORTH_UP,
            new BlockPos(start, 0, 0), false, slice, 1, 12, new BlockPos(-1, 0, 0), ObjectLists.emptyList(), ObjectLists.singleton(tail));
        return StructureDefinitions.template(id(name + "/shape"), BlockOrientation.NORTH_UP, BlockPos.ORIGIN,
            true, head, ObjectLists.emptyList(), ObjectLists.singleton(extension));
    }

    private static void cell(BlockPos2ObjectMap<StructurePredicate> cells, int x, int y, int z, StructurePredicate... options) {
        cells.put(new BlockPos(x, y, z), StructurePredicates.any(ObjectArrayList.wrap(options)));
    }

    private static StructurePredicate state(String token) {
        String[] fields = token.split("@", 2);
        var key = new ResourceLocation(fields[0]);
        if (!ForgeRegistries.BLOCKS.containsKey(key)) throw new IllegalArgumentException("Unknown ECO block: " + token);
        var block = Objects.requireNonNull(ForgeRegistries.BLOCKS.getValue(key));
        return StructurePredicates.state(block.getStateFromMeta(Integer.parseInt(fields[1])));
    }

    private static StructurePredicate port(String role) {
        var blocks = new ObjectArrayList<Block>();
        for (Block block : ForgeRegistries.BLOCKS) {
            var mode = block instanceof ResourceHatchBlock hatch ? hatch.mode()
                : block instanceof MEResourceHatchBlock hatch ? hatch.mode() : null;
            if (mode != null && (role.equals("input") ? mode.hasInput() : mode.hasOutput())) blocks.add(block);
        }
        if (blocks.isEmpty()) throw new IllegalStateException("No PE resource hatch for ECO " + role);
        return StructurePredicates.blocks(blocks);
    }

    private static StructurePattern digitalStorageHead(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 1, 0, 1, state("novaeng_core:estorage_me_channel@0"));
        cell(cells, 1, 0, 0, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 0, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 1, 1, 0, state("novaeng_core:estorage_casing@0"));
        cell(cells, 1, 1, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, -1, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:estorage_casing@0"));
        cell(cells, 1, -1, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 1, -1, 0, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:estorage_casing@0"));
        return new StructurePattern(cells);
    }

    private static StructurePattern digitalStorageSlice(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 0, -1, 1, state("novaeng_core:estorage_energy_cell_l" + tier + "@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:estorage_cell_drive@2"));
        cell(cells, 0, 0, 0, state("novaeng_core:estorage_cell_drive@2"));
        cell(cells, 0, 0, 1, state("novaeng_core:estorage_vent@2"));
        cell(cells, 0, 1, 1, state("novaeng_core:estorage_energy_cell_l" + tier + "@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:estorage_cell_drive@2"));
        return new StructurePattern(cells);
    }

    private static StructurePattern digitalStorageEnd(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 0, -1, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 0, 0, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 0, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:estorage_casing@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:estorage_casing@0"));
        return new StructurePattern(cells);
    }

    private static StructurePattern fabricatorHead(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 1, 0, 1, state("novaeng_core:efabricator_me_channel@0"));
        cell(cells, 1, 1, 1, port("input"));
        cell(cells, 1, -1, 1, port("output"));
        cell(cells, -1, 0, 1, state("novaeng_core:efabricator_vent@2"));
        cell(cells, -1, 0, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 1, 0, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 0, 1, state("novaeng_core:efabricator_vent@2"));
        cell(cells, 1, 1, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, -1, -1, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, -1, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 1, -1, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, -1, 1, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, -1, 1, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, -1, -1, 0, state("novaeng_core:efabricator_casing@0"));
        return new StructurePattern(cells);
    }

    private static StructurePattern fabricatorSlice(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 0, -1, 1, state("novaeng_core:efabricator_pattern_bus@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:efabricator_parallel_proc_l" + tier + "@2"));
        cell(cells, 0, 0, 0, state("novaeng_core:efabricator_worker@2"));
        cell(cells, 0, 0, 1, state("novaeng_core:efabricator_vent@2"));
        cell(cells, 0, 1, 1, state("novaeng_core:efabricator_pattern_bus@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:efabricator_parallel_proc_l" + tier + "@2"));
        return new StructurePattern(cells);
    }

    private static StructurePattern fabricatorEnd(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 0, -1, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 0, 0, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 0, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:efabricator_casing@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:efabricator_casing@0"));
        return new StructurePattern(cells);
    }

    private static StructurePattern calculatorHead(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 1, 0, 1, state("novaeng_core:ecalculator_me_channel@0"));
        cell(cells, 1, 1, 1, port("input"));
        cell(cells, 1, -1, 1, port("output"));
        cell(cells, -1, 0, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, -1, 0, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 1, 0, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, 0, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 1, 1, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, -1, -1, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, -1, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 1, -1, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, -1, 1, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, -1, 1, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, -1, -1, 0, state("novaeng_core:ecalculator_casing@0"));
        return new StructurePattern(cells);
    }

    private static StructurePattern calculatorSlice(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 0, -1, 1, state("novaeng_core:ecalculator_parallel_proc_l" + tier + "@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:ecalculator_cell_drive@2"));
        cell(cells, 0, 0, 0, state("novaeng_core:ecalculator_transmitter_bus@2"));
        cell(cells, 0, 0, 1, state("novaeng_core:ecalculator_thread_core_l" + tier + "@0"), state("novaeng_core:ecalculator_thread_core_hyper_l" + tier + "@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:ecalculator_parallel_proc_l" + tier + "@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:ecalculator_cell_drive@2"));
        return new StructurePattern(cells);
    }

    private static StructurePattern calculatorEnd(int tier) {
        var cells = new BlockPos2ObjectMap<StructurePredicate>();
        cell(cells, 0, -1, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, -1, 0, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, 0, 0, state("novaeng_core:ecalculator_tail_l" + tier + "@2"));
        cell(cells, 0, 0, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, 1, 1, state("novaeng_core:ecalculator_casing@0"));
        cell(cells, 0, 1, 0, state("novaeng_core:ecalculator_casing@2"));
        return new StructurePattern(cells);
    }
}
