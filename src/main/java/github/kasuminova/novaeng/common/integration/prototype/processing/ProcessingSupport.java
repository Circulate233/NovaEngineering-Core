package github.kasuminova.novaeng.common.integration.prototype.processing;

import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.api.stacks.GenericStack;
import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.ResourceKeys;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.matching.NamedResourceMatcher;
import com.circulation.prototype_eng.api.recipe.matching.ResourceMatchers;
import com.circulation.prototype_eng.api.recipe.overlay.EnergyRequirementPatch;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessCodecs;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessNbt;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.InventoryInputRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourcePresenceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveContext;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.Sync;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureHatchBinding;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import com.formlesslab.ae2additions.init.ModContent;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSets;
import mcjty.rftools.blocks.ModBlocks;
import me.ramidzkh.mekae2.ae2.AEGasKey;
import mekanism.api.gas.GasRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;

public final class ProcessingSupport {
    private static final String CIRCUIT_PREFIX = "programming_circuit_";
    private static final NamedResourceMatcher ITEM_TAG_SUBSET = new NamedResourceMatcher(id("item_tag_subset"),
        (candidate, pattern) -> ResourceMatchers.ITEM_ONLY.matches(candidate, pattern)
            && NBTUtil.areNBTEquals(((AEItemKey) pattern).getReadOnlyStack().getTagCompound(),
            ((AEItemKey) candidate).getReadOnlyStack().getTagCompound(), true));
    private static final ResourcePresenceRequirement NO_MATERIALS =
        new ResourcePresenceRequirement(new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList()));
    // PE publishes current and historical definitions by ID after the single registration event.
    private static final Object2ObjectOpenHashMap<ResourceLocation, Demand> DEMANDS = new Object2ObjectOpenHashMap<>();

    private ProcessingSupport() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    public static char legacyCircuit(@Nullable GenericStack stack) {
        if (stack == null || !(stack.what() instanceof AEItemKey item)) return 0;
        var name = item.getItem().getRegistryName();
        if (!Tags.MOD_ID.equals(name.getNamespace())) return 0;
        String path = name.getPath();
        return path.length() == CIRCUIT_PREFIX.length() + 1 && path.startsWith(CIRCUIT_PREFIX)
            ? path.charAt(CIRCUIT_PREFIX.length()) : 0;
    }

    public static GenericStack fluid(String name, long amount) {
        return new GenericStack(Objects.requireNonNull(AEFluidKey.of(FluidRegistry.getFluid(name)), name), amount);
    }

    public static GenericStack mana(long amount) {
        return new GenericStack(ResourceKeys.mana(), amount);
    }

    public static GenericStack gas(String name, long amount) {
        return new GenericStack(Objects.requireNonNull(AEGasKey.of(GasRegistry.getGas(name)), name), amount);
    }

    public static GenericStack item(String name, int meta, long amount) {
        return new GenericStack(AEItemKey.of(itemStack(name, meta)), amount);
    }

    public static GenericStack item(Item item, int meta, long amount) {
        return new GenericStack(AEItemKey.of(itemStack(item, meta)), amount);
    }

    public static GenericStack item(Block block, int meta, long amount) {
        return item(Item.getItemFromBlock(block), meta, amount);
    }

    public static GenericStack item(ItemDefinition<?> definition, int meta, long amount) {
        return item(definition.item(), meta, amount);
    }

    public static ItemStack itemStack(Item item, int meta) {
        return new ItemStack(item, 1, meta);
    }

    public static ItemStack itemStack(Block block, int meta) {
        return new ItemStack(block, 1, meta);
    }

    public static ItemStack itemStack(ItemDefinition<?> definition, int meta) {
        return itemStack(definition.item(), meta);
    }

    public static ItemStack itemStack(String name, int meta) {
        var id = new ResourceLocation(name);
        var item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || !id.equals(item.getRegistryName()))
            throw new IllegalArgumentException("Unknown recipe item: " + id);
        return new ItemStack(item, 1, meta);
    }

    public static GenericStack taggedItem(String name, int meta, long amount, Consumer<NBTTagCompound> data) {
        return taggedItem(itemStack(name, meta), amount, data);
    }

    public static GenericStack taggedItem(Item item, int meta, long amount, Consumer<NBTTagCompound> data) {
        return taggedItem(itemStack(item, meta), amount, data);
    }

    public static GenericStack taggedItem(Block block, int meta, long amount, Consumer<NBTTagCompound> data) {
        return taggedItem(itemStack(block, meta), amount, data);
    }

    public static GenericStack taggedItem(ItemDefinition<?> definition, int meta, long amount, Consumer<NBTTagCompound> data) {
        return taggedItem(itemStack(definition, meta), amount, data);
    }

    private static GenericStack taggedItem(ItemStack stack, long amount, Consumer<NBTTagCompound> data) {
        var tag = new NBTTagCompound();
        data.accept(tag);
        stack.setTagCompound(tag);
        return new GenericStack(AEItemKey.of(stack), amount);
    }

    public static void itemInput(RecipeBuilder builder, ResourceLocation requirement, GenericStack material) {
        addDynamicInput(builder, requirement, itemGroup(material));
    }

    public static DynamicInputGroup itemGroup(GenericStack material) {
        return new DynamicInputGroup(ITEM_TAG_SUBSET, material.what(), material.amount(),
            ObjectLists.singleton(material.what()), Integer.MAX_VALUE);
    }

    public static void dynamicInputs(RecipeBuilder builder, ResourceLocation id, DynamicInputGroup... inputs) {
        addDynamicInputs(builder, id, ObjectArrayList.wrap(inputs));
    }

    private static void addDynamicInput(RecipeBuilder builder, ResourceLocation id, DynamicInputGroup input) {
        addDynamicInputs(builder, id, ObjectLists.singleton(input));
    }

    private static void addDynamicInputs(RecipeBuilder builder, ResourceLocation id, List<DynamicInputGroup> inputs) {
        var requirements = builder.requirements();
        for (int index = 0; index < requirements.size(); index++) {
            var requirement = requirements.get(index);
            if (!requirement.id().equals(id)) continue;
            var base = (ResourceRequirement) requirement.payload();
            List<DynamicInputGroup> groups = inputs;
            if (!base.dynamicInputs().isEmpty()) {
                groups = new ObjectArrayList<>(base.dynamicInputs().size() + inputs.size());
                groups.addAll(base.dynamicInputs());
                groups.addAll(inputs);
            }
            requirements.set(index, RecipeRequirements.RESOURCES.requirement(id,
                new ResourceRequirement(base.inputs(), base.inputsPerTick(), base.outputsPerTick(), base.outputs(),
                    base.voidExcessOutputs(), base.chance(), base.randomOutputs(), base.fuzzyInputs(), groups, base.inputAllocation())));
            return;
        }
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id, dynamicInput(inputs)));
    }

    private static ResourceRequirement dynamicInput(List<DynamicInputGroup> inputs) {
        return new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
            false, ResourceChance.ALWAYS, null, ObjectLists.emptyList(), inputs);
    }

    public static GenericStack oreOutput(String name, long amount) {
        for (var stack : OreDictionary.getOres(name, false)) {
            if (!stack.isEmpty()) return new GenericStack(AEItemKey.of(stack), amount);
        }
        throw new IllegalArgumentException("Empty recipe output ore dictionary entry: " + name);
    }

    public static RecipeRequirement<ResourceRequirement> chancedInput(ResourceLocation id, GenericStack stack, double percent) {
        return RecipeRequirements.RESOURCES.requirement(id, new ResourceRequirement(
            ObjectLists.singleton(stack), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
            false, new ResourceChance(percent, null), null));
    }

    public static RecipeRequirement<ResourceRequirement> chancedOutput(ResourceLocation id, GenericStack stack, double percent) {
        return RecipeRequirements.RESOURCES.requirement(id, new ResourceRequirement(
            ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.singleton(stack),
            false, new ResourceChance(percent, null), null));
    }

    public static RecipeRequirement<SelectiveRequirement> recipeModifier(String name, SelectiveModifierDescriptor modifier) {
        return RecipeRequirements.SELECTIVE.requirement(id(name),
            new SelectiveRequirement(ObjectLists.singleton(presence(name + "/present")), ObjectLists.singleton(modifier)));
    }

    public static void scaleRecipeEnergy(SelectiveContext context, RecipeRequirement<EnergyRequirement> energy,
                                         boolean input, double multiplier) {
        var current = RecipeOverlays.getOrCreate(context.process()).resolve(energy).payload();
        var patch = input ? new EnergyRequirementPatch(Math.round(current.inputPerTick() * multiplier), -1, -1)
            : new EnergyRequirementPatch(-1, Math.round(current.outputPerTick() * multiplier), -1);
        context.putRequirementOverlay(energy, context.modifierId().toString(), RecipeOverlayTypes.ENERGY_RATES, patch);
    }

    public static StructureHatchBinding structureHatch(MachineInstance machine, BlockPos offset) {
        var lifecycle = machine.lifecycle();
        if (lifecycle == null || !(lifecycle.host() instanceof MachineStructureHost host)) {
            return StructureHatchBinding.EMPTY;
        }
        var position = loadedStructurePosition(host, offset);
        return position == null ? StructureHatchBinding.EMPTY : host.hatchesAt(position);
    }

    public static @Nullable IBlockState structureBlock(MachineInstance machine, BlockPos offset) {
        var lifecycle = machine.lifecycle();
        if (lifecycle == null || !(lifecycle.host() instanceof MachineStructureHost host)) return null;
        var position = loadedStructurePosition(host, offset);
        return position == null ? null : host.world().getBlockState(position);
    }

    private static @Nullable BlockPos loadedStructurePosition(MachineStructureHost host, BlockPos offset) {
        host.requireServerThread();
        var configuration = host.structureConfiguration();
        if (configuration == null) return null;
        var position = StructureTransform.of(configuration.orientation()).applyAt(host.identity().controllerPos(), offset);
        return host.world().isBlockLoaded(position) ? position : null;
    }

    public static GenericStack preferredOreOutput(String name, long amount) {
        var entries = OreDictionary.getOres(name, false);
        if (entries.isEmpty()) throw new IllegalArgumentException("Empty recipe output ore dictionary entry: " + name);
        if (entries.getFirst().getItem() == Item.getItemFromBlock(ModBlocks.dimensionalShardBlock)) {
            return new GenericStack(AEItemKey.of(entries.getFirst().getItem()), amount);
        }
        var preferred = entries.getFirst();
        int best = Integer.MAX_VALUE;
        for (var stack : entries) {
            if (stack.isEmpty()) continue;
            int priority = switch (stack.getItem().getRegistryName().getNamespace()) {
                case "minecraft" -> 0;
                case Tags.MOD_ID -> 1;
                case "thermalfoundation" -> 2;
                case "mekanism" -> 3;
                case "mets" -> 4;
                case "enderio" -> 5;
                case "taiga" -> 6;
                case "tconstruct" -> 7;
                case "astraladditions" -> 8;
                default -> 9;
            };
            if (priority >= best) continue;
            preferred = stack;
            best = priority;
            if (best == 0) break;
        }
        return new GenericStack(AEItemKey.of(preferred), amount);
    }

    private static Demand demand(RecipeRegistrationEvent event, ResourceLocation recipe) {
        if (DEMANDS.isEmpty()) {
            event.networkExtensions().register((candidate, requirements) -> {
                var demand = DEMANDS.get(candidate.id());
                if (demand == null) return;
                if (demand.compute != 0) requirements.resource(COMPUTE, demand.compute);
                for (var research : demand.research) requirements.research(research, 1);
            });
        }
        return DEMANDS.computeIfAbsent(recipe, _ -> new Demand());
    }

    public static void compute(RecipeRegistrationEvent event, MachineRecipe recipe, double amount) {
        demand(event, recipe.id()).compute += amount;
    }

    public static AEItemKey infiniteWater() {
        return (AEItemKey) taggedItem(ModContent.INFINITY_CELL, 0, 1, tag -> {
            var keys = new NBTTagList();
            keys.appendTag(AEFluidKey.of(FluidRegistry.WATER).toTagGeneric());
            tag.setTag("InfinityKeys", keys);
            tag.setString("InfinityVariant", "infinity_water");
        }).what();
    }

    public static RecipeBuilder ore(RecipeBuilder builder, ResourceLocation requirement, String name, long amount) {
        addDynamicInput(builder, requirement, oreGroup(name, amount));
        return builder;
    }

    public static DynamicInputGroup oreGroup(String name, long amount) {
        var entries = OreDictionary.getOres(name, false);
        var display = new ObjectArrayList<AEKey>(entries.size());
        ReferenceOpenHashSet<Item> wildcard = null;
        for (var stack : entries) {
            if (stack.isEmpty()) continue;
            var shown = stack;
            if (stack.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                if (wildcard == null) wildcard = new ReferenceOpenHashSet<>();
                wildcard.add(stack.getItem());
                shown = stack.copy();
                shown.setItemDamage(0);
            }
            var key = AEItemKey.of(shown);
            if (!display.contains(key)) display.add(key);
        }
        if (display.isEmpty()) throw new IllegalArgumentException("Empty recipe ore dictionary entry: " + name);
        Set<Item> wildcardItems = wildcard == null ? ReferenceSets.emptySet() : wildcard;
        var matcher = new NamedResourceMatcher(id("ore/" + name.toLowerCase(Locale.ROOT)),
            (candidate, _) -> {
                if (!(candidate instanceof AEItemKey item)) return false;
                if (wildcardItems.contains(item.getItem())) return true;
                for (int index = 0; index < display.size(); index++) {
                    var entry = (AEItemKey) display.get(index);
                    if (OreDictionary.itemMatches(entry.getReadOnlyStack(), item.getReadOnlyStack(), false))
                        return true;
                }
                return false;
            });
        return new DynamicInputGroup(matcher, display.getFirst(), amount, display, Integer.MAX_VALUE);
    }

    public static void research(RecipeRegistrationEvent event, MachineRecipe recipe, String... names) {
        research(event, recipe.id(), names);
    }

    public static void research(RecipeRegistrationEvent event, ResourceLocation recipe, String... names) {
        var demand = demand(event, recipe);
        for (var name : names) demand.research.add(id(name));
    }

    public static RecipeRequirement<ResourcePresenceRequirement> presence(String name, GenericStack... materials) {
        if (materials.length == 0) return RecipeRequirements.RESOURCE_PRESENCE.requirement(id(name), NO_MATERIALS);
        var fixed = new ObjectArrayList<GenericStack>();
        var groups = new ObjectArrayList<DynamicInputGroup>();
        for (var material : materials) {
            if (material.what() instanceof AEItemKey) {
                groups.add(itemGroup(material));
            } else {
                fixed.add(material);
            }
        }
        return RecipeRequirements.RESOURCE_PRESENCE.requirement(id(name),
            new ResourcePresenceRequirement(new ResourceRequirement(fixed, ObjectLists.emptyList(),
                ObjectLists.emptyList(), ObjectLists.emptyList(), false,
                ResourceChance.ALWAYS, null,
                ObjectLists.emptyList(), groups)));
    }

    public static RecipeRequirement<ResourcePresenceRequirement> orePresence(String name, String ore, long amount) {
        return RecipeRequirements.RESOURCE_PRESENCE.requirement(id(name),
            new ResourcePresenceRequirement(dynamicInput(ObjectLists.singleton(oreGroup(ore, amount)))));
    }

    public static RecipeRequirement<InventoryInputRequirement> catalysts(String machine, GenericStack... materials) {
        return RecipeRequirements.INVENTORY_INPUT.requirement(id(machine + "/catalysts"),
            new InventoryInputRequirement((available, _) -> {
                for (var material : materials) {
                    long count = 0;
                    for (var stack : available) {
                        if (stack.what().equals(material.what())) {
                            count += Math.min(material.amount() - count, stack.amount());
                            if (count >= material.amount()) break;
                        }
                    }
                    if (count < material.amount())
                        return new ProcessResult.Blocked("recipe.novaeng_core.missing_catalysts");
                }
                return ProcessResult.SUCCESS;
            }, (_, _, _) -> {
            }));
    }

    public static void afterCommitOnOwner(RecipeEvent event, Runnable update) {
        afterCommit(event, () -> Sync.runSync(update));
    }

    public static void afterCommit(RecipeEvent event, Runnable update) {
        event.addTransaction(new RequirementTransaction() {
            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
            }

            @Override
            public void complete() {
                update.run();
            }

            @Override
            public void rollback() {
            }
        });
    }

    public static void energyRate(RecipeEvent event, RecipeRequirement<EnergyRequirement> target,
                                  String layer, long input, long output) {
        var overlays = event.process().components().get(RecipeOverlays.TYPE);
        var active = (overlays == null ? target : overlays.resolve(target)).payload();
        if ((input == -1 || active.inputPerTick() == input) && (output == -1 || active.outputPerTick() == output))
            return;
        trackOverlay(event, RecipeOverlays.getOrCreate(event.process()).put(target, layer,
            RecipeOverlayTypes.ENERGY_RATES, new EnergyRequirementPatch(input, output, -1)));
    }

    public static void singleTickOutput(RecipeEvent event, RecipeRequirement<ResourceRequirement> target,
                                        String layer, GenericStack product, long amount) {
        var overlays = event.process().components().get(RecipeOverlays.TYPE);
        var active = (overlays == null ? target : overlays.resolve(target)).payload().outputsPerTick();
        if (amount == 0 ? active.isEmpty() : active.size() == 1 && active.getFirst().amount() == amount
            && active.getFirst().what().equals(product.what())) return;
        List<GenericStack> outputs = amount == 0 ? ObjectLists.emptyList()
            : ObjectLists.singleton(amount == product.amount() ? product : new GenericStack(product.what(), amount));
        trackOverlay(event, RecipeOverlays.getOrCreate(event.process()).put(target, layer,
            RecipeOverlayTypes.RESOURCE_IO, new ResourceRequirementPatch(null, null, outputs, null, -1)));
    }

    public static void trackOverlay(RecipeEvent event, RecipeOverlays.Change change) {
        event.addTransaction(new RequirementTransaction() {
            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
            }

            @Override
            public void complete() {
                change.complete();
            }

            @Override
            public void rollback() {
                change.rollback();
            }
        });
    }

    public static void register(RecipeRegistrationEvent event, RecipePool pool) {
        event.registry().register(pool);
        var recipes = pool.recipes();
        var codecs = new ObjectArrayList<RecipeProcessNbt>(recipes.size());
        for (var recipe : recipes) codecs.add(RecipeProcessNbt.builder(recipe, "processing-v1").build());
        event.registry().registerProcessCodecs(new RecipeProcessCodecs(codecs));
    }

    private static final class Demand {
        private final ObjectArrayList<ResourceLocation> research = new ObjectArrayList<>();
        private double compute;
    }
}
