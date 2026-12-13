package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.api.stacks.GenericStack;
import ae2.api.util.AEColor;
import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.BloodMagicRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.scheduler.Sync;
import com.glodblock.github.dmeblood.common.Registry;
import electroblob.wizardry.registry.WizardryBlocks;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.PackHatchItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.block.BlockDemonWillHatch;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DemonWillHatch;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SpiritForgeMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.util.LocalizedItemText;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import xyz.phanta.tconevo.init.TconEvoItems;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SpiritForgeRecipes {
    private static final ResourceLocation RESOURCES = id("spirit_forge/resources");
    private static final ResourceLocation WILL = id("spirit_forge/will");
    private static final RecipeRequirementType<WillCost> WILL_COST =
        new RecipeRequirementType<>(WILL, new WillSystem());
    private static final ObjectList<AEColor> COLORS = ObjectList.of(AEColor.WHITE, AEColor.LIGHT_BLUE, AEColor.LIME, AEColor.CYAN, AEColor.MAGENTA);
    private static final RequirementTransaction NO_HATCH = new Rejection(new ProcessResult.Blocked("novaeng.spirit_forge.no_hatch"));
    private static final RequirementTransaction NOT_ENOUGH_WILL =
        new Rejection(new ProcessResult.Blocked("novaeng.spirit_forge.not_enough_will"));
    private static final RequirementTransaction INFINITE_WILL =
        new Rejection(new ProcessResult.Blocked("novaeng.spirit_forge.infinite_will"));

    private SpiritForgeRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(44);
        forging(recipes);
        for (int type = 0; type < COLORS.size(); type++) {
            recipes.add(recipe("jingti" + type, 5, SpiritForgeMachine.CRYSTALLIZING, 50, 50, false)
                .addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(COLORS.get(type)), 0, 1))
                .addOutput(RESOURCES, item(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, type, 1)).build());
        }
        recipes.add(recipe("sanbo", 10, SpiritForgeMachine.RELEASING, 1_000, 1_000, true)
            .addRequirement(presence("spirit_forge/crucible", item(RegistrarBloodMagicBlocks.DEMON_CRUCIBLE, 0, 1)))
            .addRequirement(BloodMagicRequirements.demonWillOutput(id("spirit_forge/aura"),
                BloodMagicRequirements.WillType.DEFAULT, 1_000, 1_000)).build());
        var altar = presence("spirit_forge/imbuement_altar", item(WizardryBlocks.imbuement_altar, 0, 1));
        var receptacles = presence("spirit_forge/receptacles", item(WizardryBlocks.receptacle, 0, 4));
        for (int element = 1; element <= 7; element++) {
            recipes.add(recipe("zl" + element, 10, SpiritForgeMachine.INFUSING, 10_000, 10_000, true)
                .addInput(RESOURCES, item(WizardryItems.spectral_dust, element, 4))
                .addInput(RESOURCES, item(WizardryBlocks.crystal_block, 0, 1))
                .addRequirement(altar).addRequirement(receptacles)
                .addOutput(RESOURCES, item(WizardryBlocks.crystal_block, element, 1)).build());
        }
        for (var recipe : recipes) research(event, recipe, "emo");
        var endCrystal = endGem(false);
        var endModel = endGem(true);
        research(event, endCrystal, "law_of_cycles");
        research(event, endModel, "law_of_cycles");
        recipes.add(endCrystal);
        recipes.add(endModel);
        register(event, new DefaultRecipePool(SpiritForgeMachine.POOL_ID, SpiritForgeMachine.TITLE, recipes));
    }

    private static void forging(ObjectList<MachineRecipe> recipes) {
        var ashes = forge("asfh", 0, 0, item(RegistrarBloodMagicItems.ARCANE_ASHES, 0, 1))
            .addInput(RESOURCES, item(Items.REDSTONE, 0, 1))
            .addInput(RESOURCES, item(Items.GUNPOWDER, 0, 1));
        itemInput(ashes, RESOURCES, item(Items.COAL, OreDictionary.WILDCARD_VALUE, 1));
        recipes.add(ore(ashes, RESOURCES, "dyeWhite", 1).build());
        for (var tool : ObjectList.of(
            new SentientTool("gzzj", Items.IRON_SWORD, RegistrarBloodMagicItems.SENTIENT_SWORD),
            new SentientTool("gzzf", Items.IRON_AXE, RegistrarBloodMagicItems.SENTIENT_AXE),
            new SentientTool("gzzga", Items.IRON_PICKAXE, RegistrarBloodMagicItems.SENTIENT_PICKAXE),
            new SentientTool("gzzq", Items.IRON_SHOVEL, RegistrarBloodMagicItems.SENTIENT_SHOVEL))) {
            recipes.add(forge(tool.recipe, 0, 0, item(tool.sentient, 0, 1))
                .addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 0, 1))
                .addInput(RESOURCES, item(tool.input, 0, 1)).build());
        }
        recipes.add(forge("gzzgj", 0, 0, item(RegistrarBloodMagicItems.SENTIENT_BOW, 0, 1))
            .addInput(RESOURCES, item(Items.BOW, 0, 1)).addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 1, 1))
            .addInput(RESOURCES, item(Items.STRING, 0, 2)).build());
        var petty = forge("hunshi0", 1, 1, item(RegistrarBloodMagicItems.SOUL_GEM, 0, 1))
            .addInput(RESOURCES, item(Items.GOLD_INGOT, 0, 1)).addInput(RESOURCES, item(Items.REDSTONE, 0, 1));
        recipes.add(ore(ore(petty, RESOURCES, "dyeBlue", 1), RESOURCES, "blockGlass", 1).build());
        var lesser = forge("hunshi1", 20, 60, item(RegistrarBloodMagicItems.SOUL_GEM, 1, 1)).addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 0, 1));
        recipes.add(ore(ore(ore(lesser, RESOURCES, "gemDiamond", 1), RESOURCES, "blockRedstone", 1), RESOURCES, "blockLapis", 1).build());
        var common = forge("hunshi2", 50, 240, item(RegistrarBloodMagicItems.SOUL_GEM, 2, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 1, 1)).addInput(RESOURCES, item(RegistrarBloodMagicItems.SLATE, 2, 1));
        recipes.add(ore(ore(common, RESOURCES, "gemDiamond", 1), RESOURCES, "blockGold", 1).build());
        recipes.add(forge("hunshi3", 100, 1_000, item(RegistrarBloodMagicItems.SOUL_GEM, 3, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 2, 1)).addInput(RESOURCES, item(RegistrarBloodMagicItems.SLATE, 3, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.BLOOD_SHARD, 0, 1)).addInput(RESOURCES, item(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, 0, 1)).build());
        recipes.add(ore(forge("hunshi4", 500, 4_000, item(RegistrarBloodMagicItems.SOUL_GEM, 4, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 3, 1)), RESOURCES, "netherStar", 1).build());
        recipes.add(forge("gzd", 6, 16, item(TconEvoItems.METAL, 30, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 0, 1)).addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 1)).build());
        recipes.add(ore(forge("jdljgj", 5, 400, item(RegistrarBloodMagicItems.NODE_ROUTER, 0, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SLATE, 1, 1)).addInput(RESOURCES, item(Items.DYE, 4, 2)), RESOURCES, "stickWood", 1).build());
        recipes.add(ore(forge("kjlj", 10, 400, item(RegistrarBloodMagicItems.COMPONENT, 10, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SLATE, 0, 1)), RESOURCES, "blockGlass", 1).build());
        recipes.add(ore(ore(forge("lyjd_kz", 200, 400, item(RegistrarBloodMagicBlocks.MASTER_ROUTING_NODE, 0, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.SLATE, 2, 1)), RESOURCES, "blockIron", 1), RESOURCES, "gemDiamond", 1).build());
        recipes.add(ore(routing("lyjd_", 5, RegistrarBloodMagicBlocks.ITEM_ROUTING_NODE)
            .addInput(RESOURCES, item(Blocks.STONE, 0, 1)), RESOURCES, "blockGlass", 1).build());
        recipes.add(ore(routing("lyjd_input", 25, RegistrarBloodMagicBlocks.INPUT_ROUTING_NODE)
            .addInput(RESOURCES, item(RegistrarBloodMagicBlocks.ITEM_ROUTING_NODE, 0, 1)), RESOURCES, "blockGlass", 1).build());
        recipes.add(routing("lyjd_output", 25, RegistrarBloodMagicBlocks.OUTPUT_ROUTING_NODE)
            .addInput(RESOURCES, item(Blocks.STONE, 0, 1)).addInput(RESOURCES, item(RegistrarBloodMagicBlocks.ITEM_ROUTING_NODE, 0, 1)).build());
        recipes.add(forge("gzkj", 150, 240, item(RegistrarBloodMagicItems.SENTIENT_ARMOUR_GEM, 0, 1))
            .addInput(RESOURCES, item(Items.DIAMOND_CHESTPLATE, 0, 1)).addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 1, 1))
            .addInput(RESOURCES, item(Blocks.IRON_BLOCK, 0, 1)).addInput(RESOURCES, item(Blocks.OBSIDIAN, 0, 1)).build());
        var gauge = ore(forge("lycl", 150, 240, item(RegistrarBloodMagicItems.DEMON_WILL_GAUGE, 0, 1))
                .addInput(RESOURCES, item(Items.GOLD_INGOT, 0, 1)).addInput(RESOURCES, item(Items.REDSTONE, 0, 1)),
            RESOURCES, "blockGlass", 1);
        itemInput(gauge, RESOURCES, item(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, OreDictionary.WILDCARD_VALUE, 1));
        recipes.add(gauge.build());
        recipes.add(ore(forge("emjjt", 100, 500, item(RegistrarBloodMagicBlocks.DEMON_CRYSTALLIZER, 0, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicBlocks.SOUL_FORGE, 0, 1)).addInput(RESOURCES, item(Blocks.STONE, 0, 1))
            .addInput(RESOURCES, item(Items.DYE, 4, 1)), RESOURCES, "blockGlass", 1).build());
        recipes.add(ore(forge("emgg", 100, 400, item(RegistrarBloodMagicBlocks.DEMON_CRUCIBLE, 0, 1))
            .addInput(RESOURCES, item(Blocks.CAULDRON, 0, 1)).addInput(RESOURCES, item(Blocks.STONE, 0, 1))
            .addInput(RESOURCES, item(Items.DYE, 4, 1)), RESOURCES, "gemDiamond", 1).build());
        var pylon = forge("emdn", 50, 400, item(RegistrarBloodMagicBlocks.DEMON_PYLON, 0, 1))
            .addInput(RESOURCES, item(Blocks.IRON_BLOCK, 0, 1)).addInput(RESOURCES, item(Blocks.STONE, 0, 1))
            .addInput(RESOURCES, item(Items.DYE, 4, 1));
        itemInput(pylon, RESOURCES, item(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, OreDictionary.WILDCARD_VALUE, 1));
        recipes.add(pylon.build());
        recipes.add(forge("yscx", 100, 500, item(RegistrarBloodMagicItems.RITUAL_DISMANTLER, 0, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, 2, 2)).addInput(RESOURCES, item(RegistrarBloodMagicItems.RITUAL_DIVINER, 0, 1))
            .addInput(RESOURCES, item(RegistrarBloodMagicItems.BLOOD_SHARD, 0, 1)).build());
        for (int type = 0; type < COLORS.size(); type++) {
            recipes.add(forge("jingcu" + type, 100, 1_200, item(RegistrarBloodMagicBlocks.DEMON_CRYSTAL, type, 1))
                .addInput(RESOURCES, item(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, type, 4)).build());
        }
    }

    private static RecipeBuilder routing(String name, int cost, Block output) {
        return forge(name, cost, 400, item(output, 0, 1)).addInput(RESOURCES, item(Items.GLOWSTONE_DUST, 0, 1))
                                                         .addInput(RESOURCES, item(Items.REDSTONE, 0, 1));
    }

    private static RecipeBuilder forge(String name, int cost, int minimum, GenericStack output) {
        return recipe(name, 5, SpiritForgeMachine.FORGING, cost, minimum * 10, false)
            .addOutput(RESOURCES, output);
    }

    private static MachineRecipe endGem(boolean model) {
        var recipe = recipe(model ? "yzyzdasdahs_model" : "yzyzdasdahs", 1_200, SpiritForgeMachine.FORGING,
            DemonWillHatch.CAPACITY, DemonWillHatch.CAPACITY, true)
            .addInput(RESOURCES, item(RegistryPackBlocks.ARKFORCEFIELDCONTROLBLOCK, 0, 16))
            .addInput(RESOURCES, item(Registry.blockDigitalWillInjectorItem, 0, 1))
            .addOutput(RESOURCES, taggedItem(RegistrarBloodMagicItems.SOUL_GEM, 4, 1, tag -> {
                tag.setDouble("souls", Double.POSITIVE_INFINITY);
                var display = new NBTTagCompound();
                LocalizedItemText.name(display, "text.novaeng_core.will.name");
                var lore = new NBTTagList();
                lore.appendTag(LocalizedItemText.line("text.novaeng_core.will.0"));
                lore.appendTag(LocalizedItemText.line("text.novaeng_core.will.1"));
                lore.appendTag(LocalizedItemText.line("text.novaeng_core.will.2"));
                lore.appendTag(LocalizedItemText.line("text.novaeng_core.will.3"));
                display.setTag(LocalizedItemText.LORE, lore);
                tag.setTag("display", display);
            }));
        itemInput(recipe, RESOURCES, taggedItem(RegistrarBloodMagicItems.SOUL_GEM, 4, 1, tag -> tag.setDouble("souls", 16_384)));
        if (model) itemInput(recipe, RESOURCES, taggedItem(DMLRegistry.getDataModel("chaosguardian").getItem(), 0, 1,
            tag -> tag.setInteger("tier", 4)));
        else recipe.addInput(RESOURCES, RegistryExtended.GEM_CRYSTAL_RGP.genericStack(8));
        return recipe.build();
    }

    private static RecipeBuilder recipe(String name, int ticks, ResourceLocation group, double cost, double minimum,
                                        boolean single) {
        return new RecipeBuilder(id("spirit_forge/" + name), ticks).recipeGroups(ObjectSets.singleton(group))
                                                                   .addRequirement(WILL_COST.requirement(WILL, new WillCost(cost, minimum)))
                                                                   .parallelismSelection(process -> {
                                                                       var hatch = SpiritForgeMachine.hatch(process.owner());
                                                                       var attributes = process.attributes();
                                                                       double suggested = attributes.value(PROCESS_PARALLELISM, 1);
                                                                       double limit = hatch == null || single ? 1 : cost == 0 ? suggested : Math.floor(hatch.will() / cost);
                                                                       attributes.setResolvedBase(PROCESS_PARALLELISM, Math.clamp(limit, 1, Math.max(1, suggested)));
                                                                   });
    }

    @SubscribeEvent
    public static void crafting(RegistryEvent.Register<IRecipe> event) {
        event.getRegistry().register(new ShapedOreRecipe(null, new ItemStack(BlockDemonWillHatch.INSTANCE),
            "WWW", "WPW", "WWW", 'W', RegistrarBloodMagicItems.MONSTER_SOUL, 'P', RegistrarBloodMagicBlocks.DEMON_PYLON)
            .setRegistryName(id("demon_will_hatch")));
        var output = ForgeRegistries.ITEMS.getValue(new ResourceLocation("prototype_eng", "demon_will_output_hatch"));
        event.getRegistry().register(new ShapedOreRecipe(null, new ItemStack(PackHatchItems.DEMON_WILL_OUTPUT), "WWW", "WCW", "WWW",
            'W', RegistrarBloodMagicItems.MONSTER_SOUL, 'C', RegistrarBloodMagicBlocks.DEMON_CRUCIBLE)
            .setRegistryName(id("demon_will_output_hatch")));
    }

    private record SentientTool(String recipe, Item input, Item sentient) {
    }

    private record WillCost(double amount, double minimum) {
    }

    private record Rejection(ProcessResult result) implements RequirementTransaction {
        @Override
        public void commit() {
        }

        @Override
        public void rollback() {
        }
    }

    private static final class WillSystem implements RecipeRequirementSystem<WillCost> {
        @Override
        public RequirementTransaction start(RecipeProcess process, RecipeRequirement<WillCost> requirement) {
            var hatch = Sync.callSync(() -> SpiritForgeMachine.hatch(process.owner()));
            if (hatch == null) return NO_HATCH;
            var cost = requirement.payload();
            double needed = cost.amount * RecipeParallelism.effective(process);
            double available = hatch.will();
            if (Double.isInfinite(available) && cost.amount == DemonWillHatch.CAPACITY) {
                return INFINITE_WILL;
            }
            if (available < Math.max(needed, cost.minimum)) return NOT_ENOUGH_WILL;
            if (needed == 0 || Double.isInfinite(available)) return RequirementTransaction.SUCCESS;
            return new RequirementTransaction() {
                private boolean committed;

                @Override
                public ProcessResult result() {
                    return ProcessResult.SUCCESS;
                }

                @Override
                public void commit() {
                    Sync.runSync(() -> {
                        if (!hatch.available() || hatch.will() != available)
                            throw new IllegalStateException("The demon will hatch changed during recipe admission");
                        hatch.setWill(available - needed);
                        committed = true;
                    });
                }

                @Override
                public void complete() {
                    Sync.runSync(hatch::transfer);
                }

                @Override
                public void rollback() {
                    if (committed) Sync.runSync(() -> hatch.setWill(available));
                }
            };
        }
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Displays {
        private Displays() {
        }

        @SubscribeEvent
        public static void register(RecipePoolJeiRegistrationEvent event) {
            event.displays().register(WILL_COST, (_, requirement, display) -> {
                var cost = requirement.payload();
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.spirit_forge.will.minimum", (long) cost.minimum));
                display.information(JeiRecipeDisplay.Text.of(() -> "novaeng.spirit_forge.will.cost", (long) cost.amount));
            });
        }
    }
}
