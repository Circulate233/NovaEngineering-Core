package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.config.Actionable;
import ae2.api.orientation.BlockOrientation;
import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEKeyType;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistry;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.api.storage.HatchTier;
import com.circulation.prototype_eng.api.structure.MachineStructure;
import com.circulation.prototype_eng.api.structure.StructureBounds;
import com.circulation.prototype_eng.api.structure.StructureCatalog;
import com.circulation.prototype_eng.api.structure.StructureMatch;
import com.circulation.prototype_eng.api.structure.StructurePreviewProvider;
import com.circulation.prototype_eng.api.structure.StructureQueries;
import com.circulation.prototype_eng.api.structure.StructureQuery;
import com.circulation.prototype_eng.api.structure.StructureReadPlan;
import com.circulation.prototype_eng.api.structure.StructureReadSource;
import com.circulation.prototype_eng.api.structure.StructureSnapshot;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import com.circulation.prototype_eng.api.structure.json.StructurePredicateRegistry;
import com.circulation.prototype_eng.block.ResourceHatchBlock;
import com.circulation.prototype_eng.storage.SlottedResourceBuffer;
import com.circulation.prototype_eng.structure.json.BuiltinStructurePredicates;
import com.circulation.prototype_eng.structure.json.ForgeStructureBlocks;
import com.circulation.prototype_eng.structure.json.StructureJsonLoader;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorCasing;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorCellDrive;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorMEChannel;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorParallelProc;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorTail;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorThreadCore;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorThreadCoreHyper;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorTransmitterBus;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorCasing;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorMEChannel;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorParallelProc;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorPatternBus;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorVent;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorWorker;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageCasing;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageCellDrive;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageEnergyCell;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageMEChannel;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageVent;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorThreadCore;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageEnergyCell;
import github.kasuminova.novaeng.common.util.MachineCoolants;
import github.kasuminova.novaeng.testutil.AETestEnvironment;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.Reference2LongMaps;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ECOMigrationTest {
    private static StructureCatalog structures;

    @BeforeAll
    static void initialize() throws Exception {
        AETestEnvironment.initialize();
        for (var type : new Class<?>[]{BlockEStorageCasing.class, BlockEStorageMEChannel.class, BlockEStorageCellDrive.class,
            BlockEStorageVent.class, BlockEStorageEnergyCell.class, BlockEFabricatorCasing.class, BlockEFabricatorMEChannel.class,
            BlockEFabricatorPatternBus.class, BlockEFabricatorWorker.class, BlockEFabricatorVent.class, BlockEFabricatorParallelProc.class,
            BlockECalculatorCasing.class, BlockECalculatorMEChannel.class, BlockECalculatorParallelProc.class,
            BlockECalculatorCellDrive.class, BlockECalculatorThreadCore.class, BlockECalculatorThreadCoreHyper.class,
            BlockECalculatorTransmitterBus.class, BlockECalculatorTail.class}) {
            for (var field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && Block.class.isAssignableFrom(field.getType())) {
                    var block = (Block) field.get(null);
                    if (!ForgeRegistries.BLOCKS.containsKey(block.getRegistryName()))
                        ForgeRegistries.BLOCKS.register(block);
                }
            }
        }
        for (var mode : new HatchMode[]{HatchMode.INPUT, HatchMode.OUTPUT}) {
            var block = new ResourceHatchBlock(mode, HatchTier.LV1);
            if (!ForgeRegistries.BLOCKS.containsKey(block.getRegistryName())) ForgeRegistries.BLOCKS.register(block);
        }
        var predicates = new StructurePredicateRegistry();
        BuiltinStructurePredicates.register(predicates);
        predicates.freeze();
        structures = StructureJsonLoader.readDirectory(Path.of(System.getProperty("novaeng.test.projectDir"))
                                        .resolve("src/main/resources/assets/novaeng_core/prototype_eng/structures/eco"))
                                        .resolve(new StructureCatalog(ObjectLists.emptyList()), predicates, new ForgeStructureBlocks());
    }

    @SuppressWarnings("deprecation") // Structure palettes store the legacy block metadata alongside properties.
    private static void populate(MachineStructure structure, BlockPos anchor, int count, Map<BlockPos, IBlockState> blocks) {
        var geometry = ((StructurePreviewProvider) structure).previewGeometry();
        var origin = anchor.add(geometry.offset());
        int repeats = geometry.kind() == StructurePreviewProvider.Kind.SLICE ? count : 1;
        for (int index = 0; index < repeats; index++) {
            var at = origin.add(geometry.sliceOffset().getX() * index, geometry.sliceOffset().getY() * index,
                geometry.sliceOffset().getZ() * index);
            for (var entry : structure.displays().long2ObjectEntrySet()) {
                var option = entry.getValue().options().getFirst();
                var block = Objects.requireNonNull(ForgeRegistries.BLOCKS.getValue(option.blockId()));
                blocks.put(at.add(BlockPos.fromLong(entry.getLongKey())), option.applyProperties(block.getStateFromMeta(option.meta())));
            }
        }
        var childAnchor = geometry.kind() == StructurePreviewProvider.Kind.SLICE
            ? origin.add(geometry.sliceOffset().getX() * (repeats - 1), geometry.sliceOffset().getY() * (repeats - 1),
            geometry.sliceOffset().getZ() * (repeats - 1)) : origin;
        for (var child : geometry.children()) populate(child, childAnchor, count, blocks);
    }

    private static StructureMatch match(MachineStructure shape, Map<BlockPos, IBlockState> blocks) {
        var plan = new StructureReadPlan.Builder();
        shape.collectReads(plan, BlockPos.ORIGIN, BlockPos.ORIGIN);
        var snapshot = StructureSnapshot.capture(plan.build(), new StructureReadSource() {
            public void requireServerThread() {
            }

            public boolean isAreaLoaded(StructureBounds bounds) {
                return true;
            }

            @SuppressWarnings("unchecked")
            public <T> T read(StructureQuery<T> query, BlockPos position) {
                assertSame(StructureQueries.BLOCK_STATE, query);
                return (T) blocks.getOrDefault(position, Blocks.AIR.getDefaultState());
            }
        });
        return shape.match(snapshot, BlockPos.ORIGIN, BlockPos.ORIGIN);
    }

    private static SlottedResourceBuffer fluids(int capacity) {
        return new SlottedResourceBuffer(1, Reference2LongMaps.singleton(AEKeyType.fluids(), capacity), () -> {
        });
    }

    @Test
    void nineCanonicalMachinesRetainOriginalPhysicalControllers() {
        var registry = new MachineTypeRegistry();
        var event = new MachineTypeRegistrationEvent(registry);
        ECOMachines.machines(event);
        registry.freeze();
        assertEquals(9, registry.types().size());
        var runtime = new MachineRuntimeRegistrationEvent(registry);
        registry.resolveRuntime(structures, runtime.assemblies());
        assertTrue(runtime.assemblies().isEmpty());
        for (var type : registry.types()) {
            var block = event.controllerFactories().get(type.id()).apply(type);
            assertSame(type, block.type());
            assertEquals(type.id(), block.getRegistryName());
            assertEquals(type.id(), type.controllerModel());
            assertEquals(type.id().getPath().contains("fabricator")
                ? ControllerExecutionPolicy.FULL_ASYNC : ControllerExecutionPolicy.SYNCHRONOUS, type.executionPolicy());
            for (var facing : EnumFacing.HORIZONTALS) {
                var orientation = BlockOrientation.get(facing, EnumFacing.UP);
                var state = block.state(block.getDefaultState(), orientation);
                assertEquals(orientation, block.getOrientation(state));
                assertEquals(state, block.getStateFromMeta(block.getMetaFromState(state)));
            }
        }
    }

    @Test
    void allTiersMatchEveryExtensionLengthAndHorizontalOrientation() {
        for (String family : new String[]{"digital_storage", "fabricator", "calculator"}) {
            for (int tier : new int[]{4, 6, 9}) {
                var shape = Objects.requireNonNull(structures.get(ECOMachines.id("extendable_" + family + "_subsystem_l" + tier + "/shape"))).shape();
                for (var facing : EnumFacing.HORIZONTALS) {
                    var rotated = shape.transform(StructureTransform.of(BlockOrientation.get(facing, EnumFacing.UP)));
                    for (int count = 1; count <= 12; count++) {
                        Map<BlockPos, IBlockState> blocks = new Object2ObjectOpenHashMap<>();
                        populate(rotated, BlockPos.ORIGIN, count, blocks);
                        var match = match(rotated, blocks);
                        assertNotNull(match, family + tier + facing + count);
                        assertEquals(count, match.children().getFirst().repetitions());
                        assertEquals((family.equals("digital_storage") ? 11 : 17) + 6 * count + 6, match.allBlocks().size());
                        var broken = blocks.keySet().iterator().next();
                        blocks.put(broken, Blocks.AIR.getDefaultState());
                        assertNull(match(rotated, blocks));
                    }
                }
                for (int invalid : new int[]{0, 13}) {
                    Map<BlockPos, IBlockState> blocks = new Object2ObjectOpenHashMap<>();
                    populate(shape, BlockPos.ORIGIN, invalid, blocks);
                    assertNull(match(shape, blocks));
                }
            }
        }
    }

    @Test
    void coolantExchangeRespectsProductRatioAndFullOutputWithoutLosingInputs() {
        var water = AEFluidKey.of(FluidRegistry.WATER);
        var lava = AEFluidKey.of(FluidRegistry.LAVA);
        var coolant = new MachineCoolants.Coolant(new FluidStack(FluidRegistry.WATER, 1),
            new FluidStack(FluidRegistry.LAVA, 320), 190, water, lava);
        var coolants = MachineCoolants.INSTANCE.getCoolants();
        var previous = new ObjectArrayList<>(coolants);
        try {
            coolants.clear();
            coolants.add(coolant);
            var input = fluids(1000);
            var output = fluids(640);
            input.insert(water, 10, Actionable.MODULATE);
            assertEquals(380, ECOCooling.consume(input, ObjectLists.singleton(output), 1000));
            assertEquals(8, input.amount(water));
            assertEquals(640, output.amount(lava));
            assertEquals(0, ECOCooling.consume(input, ObjectLists.singleton(output), 1000));
            assertEquals(8, input.amount(water));
            output.extract(lava, 640, Actionable.MODULATE);
            assertEquals(190, ECOCooling.consume(input, ObjectLists.singleton(output), 1));
            assertEquals(7, input.amount(water));
            assertEquals(320, output.amount(lava));
            var consumed = new MachineCoolants.Coolant(new FluidStack(FluidRegistry.WATER, 1), null, 240, water, null);
            coolants.clear();
            coolants.add(consumed);
            assertEquals(480, ECOCooling.consume(input, ObjectLists.emptyList(), 241));
            assertEquals(5, input.amount(water));
        } finally {
            coolants.clear();
            coolants.addAll(previous);
        }
    }

    @Test
    void savedEnergyAndControllerProgressSurviveNewBase() {
        var cell = new EStorageEnergyCell(1_000_000);
        cell.setEnergyStored(123_456);
        var saved = new NBTTagCompound();
        cell.saveAdditional(saved);
        var restored = new EStorageEnergyCell();
        restored.loadTag(saved);
        assertEquals(123_456, restored.getEnergyStored());
        assertEquals(1_000_000, restored.getMaxEnergyStore());
        var type = ECOMachines.type("extendable_fabricator_subsystem_l4");
        var controller = new EFabricatorController(type, BlockOrientation.WEST_UP);
        controller.setTotalCrafted(12345);
        controller.setCoolantCache(789);
        controller.setActiveCooling(true);
        controller.setOverclocked(true);
        var tag = new NBTTagCompound();
        controller.saveAdditional(tag);
        var loaded = new EFabricatorController(type, BlockOrientation.NORTH_UP);
        loaded.loadTag(tag);
        assertSame(type, loaded.type());
        assertEquals(BlockOrientation.WEST_UP, loaded.orientation());
        assertEquals(12345, loaded.getTotalCrafted());
        assertEquals(789, loaded.getCoolantCache());
        assertTrue(loaded.getActiveCooling());
        assertTrue(loaded.getOverclocked());
        tag.removeTag("Machine");
        tag.setString("parentMachine", "other_mod:extendable_fabricator_subsystem_l4");
        tag.setByte("rotation", (byte) EnumFacing.WEST.getHorizontalIndex());
        var legacy = new EFabricatorController(type, BlockOrientation.NORTH_UP);
        legacy.loadTag(tag);
        assertSame(type, legacy.type());
        assertEquals(BlockOrientation.WEST_UP, legacy.orientation());
        assertEquals(12345, legacy.getTotalCrafted());
        assertEquals(789, legacy.getCoolantCache());
    }

    @Test
    void unloadedCpuTasksRemainPendingDuringSaveWithoutWorldAccess() {
        var tag = new NBTTagCompound();
        var cluster = new NBTTagCompound();
        cluster.setLong("availableStorage", 1024);
        cluster.setLong("usedExtraStorage", 93);
        cluster.setString("job", "existing-crafting-job");
        var clusters = new NBTTagList();
        clusters.appendTag(cluster);
        tag.setTag("clusters", clusters);
        tag.setByte("maxClusterCount", (byte) 4);
        var core = new ECalculatorThreadCore();
        core.loadTag(tag);
        var saved = new NBTTagCompound();
        core.saveAdditional(saved);
        assertEquals(clusters, saved.getTagList("clusters", 10));
        assertEquals(4, core.getMaxThreads());
    }
}
