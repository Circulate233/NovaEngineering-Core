package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEKey;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.matching.NamedResourceMatcher;
import com.circulation.prototype_eng.api.recipe.matching.ResourceMatchers;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SuperluminalMaterialAcceleratorMachine;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.common.util.LocalizedItemText;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import moremekasuitmodules.common.MekaSuitMoreModulesItem;
import morph.avaritia.init.ModItems;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.tools.ranged.TinkerRangedWeapons;
import xyz.phanta.tconevo.init.TconEvoItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SuperluminalMaterialAcceleratorRecipes {
    private static final ResourceLocation RESOURCES = id("light-speed_material_accelerator/resources");
    private static final ResourceLocation ENERGY = id("light-speed_material_accelerator/energy");

    private SuperluminalMaterialAcceleratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("light-speed_material_accelerator/alpha_sword"), 72000);
        builder.energy(ENERGY, 0, 100000000000L, 0, 0);
        dynamicInputs(builder, RESOURCES,
            itemGroup(item(Items.DIAMOND_SWORD, 0, 1)),
            oreGroup("ingotAlloyT3", 1),
            oreGroup("gemCrystalRGP", 16),
            itemGroup(item(ModTweaks.enhancementCrystal, 0, 2)));
        builder.addInput(RESOURCES, fluid("crystalloid", 100000000));
        builder.addOutput(RESOURCES, taggedItem(Items.DIAMOND_SWORD, 0, 1, tag -> tag.merge(alphaSwordTag())));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("light-speed_material_accelerator/fallen_star_arrow"), 72000);
        builder.energy(ENERGY, 0, 100000000000L, 0, 0);
        dynamicInputs(builder, RESOURCES,
            itemGroup(RegistryExtended.ARROW_ITEM.genericStack(1)),
            oreGroup("ingotAlloyT3", 2),
            oreGroup("gemCrystalRGP", 32),
            itemGroup(item(ModTweaks.enhancementCrystal, 0, 4)));
        builder.addInput(RESOURCES, fluid("crystalloid", 100000000));
        builder.addOutput(RESOURCES, taggedItem(TinkerRangedWeapons.arrow, 0, 1, tag -> tag.merge(fallenStarArrowTag())));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("light-speed_material_accelerator/starfall_bow"), 72000);
        builder.energy(ENERGY, 0, 100000000000L, 0, 0);
        dynamicInputs(builder, RESOURCES,
            itemGroup(item(ModItems.infinity_bow, 0, 1)),
            oreGroup("ingotAlloyT3", 4),
            oreGroup("gemCrystalRGP", 64),
            itemGroup(item(ModTweaks.enhancementCrystal, 0, 8)));
        builder.addInput(RESOURCES, fluid("crystalloid", 100000000));
        builder.addOutput(RESOURCES, taggedItem(TinkerRangedWeapons.longBow, 0, 1, tag -> tag.merge(starfallBowTag())));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("light-speed_material_accelerator/sceptre"), 72000);
        builder.energy(ENERGY, 0, 100000000000L, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotAlloyT3", 3),
            oreGroup("gemCrystalRGP", 48),
            itemGroup(item(ModTweaks.enhancementCrystal, 0, 6)));
        builder.addInput(RESOURCES, fluid("crystalloid", 100000000));
        var wands = new ObjectArrayList<AEKey>();
        for (var wand : ObjectList.of(WizardryItems.master_wand, WizardryItems.master_fire_wand, WizardryItems.master_ice_wand,
            WizardryItems.master_lightning_wand, WizardryItems.master_necromancy_wand, WizardryItems.master_earth_wand,
            WizardryItems.master_sorcery_wand, WizardryItems.master_healing_wand)) {
            wands.add(item(wand, 0, 1).what());
        }
        var wandMatcher = new NamedResourceMatcher(id("light-speed_material_accelerator/master_wand"),
            (candidate, _) -> {
                for (var wand : wands) {
                    if (ResourceMatchers.ITEM_ONLY.matches(candidate, wand))
                        return true;
                }
                return false;
            });
        var base = builder.resources(RESOURCES);
        var groups = new ObjectArrayList<>(base.dynamicInputs());
        groups.add(new DynamicInputGroup(wandMatcher, wands.getFirst(), 1, wands, Integer.MAX_VALUE));
        builder.replaceRequirement(RecipeRequirements.RESOURCES.requirement(RESOURCES,
            new ResourceRequirement(base.inputs(), base.inputsPerTick(), base.outputsPerTick(), base.outputs(),
                base.voidExcessOutputs(), base.chance(), base.randomOutputs(), base.fuzzyInputs(), groups, base.inputAllocation())));
        builder.addOutput(RESOURCES, taggedItem(TconEvoItems.TOOL_SCEPTRE, 0, 1, tag -> tag.merge(sceptreTag())));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("light-speed_material_accelerator/ram_max"), 72000);
        builder.energy(ENERGY, 0, 500000000000L, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 100000000));
        dynamicInputs(builder, RESOURCES,
            itemGroup(RegistryNetworkItems.HYPERNET_RAM_T5.genericStack(80)),
            itemGroup(RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(64)),
            itemGroup(RegistryPackItems.ANTIMATTER_CORE.genericStack(64)),
            itemGroup(item("avaritiaio:infinitecapacitor", 0, 16)));
        builder.addInput(RESOURCES, fluid("infinity_metal", 14400));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_MAX.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("light-speed_material_accelerator/gpu_max"), 72000);
        builder.energy(ENERGY, 0, 500000000000L, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 100000000));
        dynamicInputs(builder, RESOURCES,
            itemGroup(RegistryNetworkItems.HYPERNET_GPU_T3.genericStack(192)),
            itemGroup(RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(64)),
            itemGroup(RegistryPackItems.ANTIMATTER_CORE.genericStack(64)),
            itemGroup(item("avaritiaio:infinitecapacitor", 0, 16)));
        builder.addInput(RESOURCES, fluid("infinity_metal", 14400));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_GPU_MAX.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("light-speed_material_accelerator/mekanismmoduleupgrade25"), 100000);
        builder.energy(ENERGY, 0, 1900000000000L, 0, 0);
        dynamicInputs(builder, RESOURCES,
            itemGroup(item(MekaSuitMoreModulesItem.MODULE_ENERGY_SHIELD, 0, 5)),
            itemGroup(RegistryExtended.GEM_CRYSTAL_RGP.genericStack(64)),
            itemGroup(RegistryPackItems.SUPERLUMINAL_CORE.genericStack(1)),
            itemGroup(RegistryPackItems.ANTIMATTER_CORE.genericStack(64)),
            itemGroup(item("avaritiaio:infinitecapacitor", 0, 64)),
            itemGroup(item(DAFeatures.chaosHeart, 0, 8)),
            itemGroup(item(DAFeatures.chaosStabilizerCore, 0, 4)),
            itemGroup(taggedItem(DAFeatures.chaoticBoots, 0, 1, tag -> tag.merge(chaoticBootsTag()))),
            itemGroup(taggedItem(DAFeatures.chaoticChest, 0, 1, tag -> tag.merge(chaoticChestTag()))),
            itemGroup(taggedItem(DAFeatures.chaoticHelm, 0, 1, tag -> tag.merge(chaoticHelmTag()))),
            itemGroup(taggedItem(DAFeatures.chaoticLegs, 0, 1, tag -> tag.merge(chaoticLegsTag()))),
            itemGroup(taggedItem(MekanismBlocks.BasicBlock2, 3, 8, tag -> tag.merge(ultimateEnergyCubeTag()))),
            itemGroup(item(MekanismItems.ControlCircuit, 3, 2)),
            itemGroup(item(MekanismItems.CosmicMatter, 0, 4)),
            itemGroup(item(MekaSuitMoreModulesItem.MODULE_EMERGENCY_RESCUE, 0, 8)),
            itemGroup(item(MekanismItems.PlutoniumPellet, 0, 4)),
            itemGroup(item(MekanismItems.PoloniumPellet, 0, 8)));
        builder.addInput(RESOURCES, fluid("crystalloid", 500000000));
        builder.addOutput(RESOURCES, item(MekaSuitMoreModulesItem.MODULE_ADVANCED_INTERCEPTION_SYSTEM, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 200000.0);

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("light-speed_material_accelerator/melongodmake"), 30_000);
            builder.energy(ENERGY, 0, 1_000_000_000_000L, 0, 0);
            builder.addInput(RESOURCES, item(Blocks.MELON_BLOCK, 0, 640));
            builder.addInput(RESOURCES, item(Blocks.PUMPKIN, 0, 640));
            builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(128));
            builder.addInput(RESOURCES, item(PackMachineItems.TOKMAK_REACTOR_CONTROLLER, 0, 32));
            builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(128));
            builder.addInput(RESOURCES, RegistryExtended.GEM_CRYSTAL_RGP.genericStack(64));
            builder.addInput(RESOURCES, item("avaritiaio:infinitecapacitor", 0, 48));
            builder.addInput(RESOURCES, item(PackMachineItems.STARBURST_REACTOR_CONTROLLER, 0, 7));
            builder.addInput(RESOURCES, item("super_solar_panels:machines", 11, 3));
            builder.addInput(RESOURCES, fluid("crystalloid", 327_680_000));
            builder.addOutput(RESOURCES, item(PackMachineItems.MELONFUSION_CONTROLLER, 0, 1));
            var melonFusion = builder.build();
            recipes.add(melonFusion);
            compute(event, melonFusion, 300_000);
            research(event, melonFusion, "truemelonfusion");
        }

        register(event, new DefaultRecipePool(SuperluminalMaterialAcceleratorMachine.POOL_ID, "tile.novaeng_core.light-speed_material_accelerator.name", recipes));
    }

    private static NBTTagCompound alphaSwordTag() {
        var tag1 = new NBTTagCompound();
        var tag2 = new NBTTagList();
        var tag3 = new NBTTagCompound();
        tag3.setTag("lvl", new NBTTagShort((short) 32767));
        tag3.setTag("id", new NBTTagShort((short) 16));
        tag2.appendTag(tag3);
        var tag6 = new NBTTagCompound();
        tag6.setTag("lvl", new NBTTagShort((short) 10));
        tag6.setTag("id", new NBTTagShort((short) 19));
        tag2.appendTag(tag6);
        var tag9 = new NBTTagCompound();
        tag9.setTag("lvl", new NBTTagShort((short) 32767));
        tag9.setTag("id", new NBTTagShort((short) 20));
        tag2.appendTag(tag9);
        var tag12 = new NBTTagCompound();
        tag12.setTag("lvl", new NBTTagShort((short) 10));
        tag12.setTag("id", new NBTTagShort((short) 21));
        tag2.appendTag(tag12);
        var tag15 = new NBTTagCompound();
        tag15.setTag("lvl", new NBTTagShort((short) 3));
        tag15.setTag("id", new NBTTagShort((short) 22));
        tag2.appendTag(tag15);
        var tag18 = new NBTTagCompound();
        tag18.setTag("lvl", new NBTTagShort((short) 32767));
        tag18.setTag("id", new NBTTagShort((short) 34));
        tag2.appendTag(tag18);
        var tag21 = new NBTTagCompound();
        tag21.setTag("lvl", new NBTTagShort((short) 1));
        tag21.setTag("id", new NBTTagShort((short) 70));
        tag2.appendTag(tag21);
        var tag24 = new NBTTagCompound();
        tag24.setTag("lvl", new NBTTagShort((short) 1));
        tag24.setTag("id", new NBTTagShort((short) 71));
        tag2.appendTag(tag24);
        tag1.setTag("ench", tag2);
        tag1.setTag("Unbreakable", new NBTTagByte((byte) 1));
        var tag28 = new NBTTagCompound();
        var tag29 = new NBTTagList();
        tag29.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.difficulty11"));
        tag28.setTag(LocalizedItemText.LORE, tag29);
        tag28.setTag("Name", new NBTTagString("Alpha's Stacked 32k 's"));
        tag1.setTag("display", tag28);
        return tag1;
    }

    private static NBTTagCompound fallenStarArrowTag() {
        var tag1 = new NBTTagCompound();
        tag1.setTag("Unbreakable", new NBTTagByte((byte) 1));
        var tag3 = new NBTTagCompound();
        tag3.setTag("AttackSpeedMultiplier", new NBTTagFloat(1.0F));
        tag3.setTag("Accuracy", new NBTTagFloat(1.0F));
        tag3.setTag("MiningSpeed", new NBTTagFloat(66.6F));
        tag3.setTag("FreeModifiers", new NBTTagInt(3));
        tag3.setTag("Durability", new NBTTagInt(546));
        tag3.setTag("HarvestLevel", new NBTTagInt(93));
        tag3.setTag("Attack", new NBTTagInt(90000));
        tag1.setTag("StatsOriginal", tag3);
        var tag11 = new NBTTagCompound();
        var tag12 = new NBTTagList();
        tag12.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.difficulty11"));
        tag12.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.experimental"));
        tag12.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.crystal"));
        tag12.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.predecessor"));
        tag12.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.alloy"));
        tag11.setTag(LocalizedItemText.LORE, tag12);
        tag11.setTag("Name", new NBTTagString("§cECO-§dK9000"));
        tag1.setTag("display", tag11);
        var tag19 = new NBTTagCompound();
        tag19.setTag("AttackSpeedMultiplier", new NBTTagFloat(1.0F));
        tag19.setTag("Accuracy", new NBTTagFloat(1.0F));
        tag19.setTag("MiningSpeed", new NBTTagFloat(67.1F));
        tag19.setTag("FreeModifiers", new NBTTagInt(25));
        tag19.setTag("Durability", new NBTTagInt(1319));
        tag19.setTag("HarvestLevel", new NBTTagInt(93));
        tag19.setTag("Attack", new NBTTagFloat(9010.523F));
        tag1.setTag("Stats", tag19);
        var tag27 = new NBTTagCompound();
        var tag28 = new NBTTagList();
        tag28.appendTag(new NBTTagString("tool"));
        tag28.appendTag(new NBTTagString("projectile"));
        tag28.appendTag(new NBTTagString("no_melee"));
        tag27.setTag("Categories", tag28);
        tag1.setTag("Special", tag27);
        var tag32 = new NBTTagCompound();
        tag32.setTag("UsedModifiers", new NBTTagInt(54));
        var tag34 = new NBTTagList();
        tag34.appendTag(new NBTTagString("endrod"));
        tag34.appendTag(new NBTTagString("infinity_metal"));
        tag34.appendTag(new NBTTagString("invar"));
        tag32.setTag("Materials", tag34);
        var tag38 = new NBTTagList();
        tag38.appendTag(new NBTTagString("toolleveling"));
        tag38.appendTag(new NBTTagString("tconevo.entropic"));
        tag38.appendTag(new NBTTagString("sharpness"));
        tag38.appendTag(new NBTTagString("tconevo.flux_burn"));
        tag38.appendTag(new NBTTagString("creative"));
        tag38.appendTag(new NBTTagString("luck"));
        tag38.appendTag(new NBTTagString("beheading"));
        tag38.appendTag(new NBTTagString("necrotic"));
        tag38.appendTag(new NBTTagString("fiery"));
        tag38.appendTag(new NBTTagString("tconevo.reaping"));
        tag38.appendTag(new NBTTagString("emerald"));
        tag38.appendTag(new NBTTagString("diamond"));
        tag38.appendTag(new NBTTagString("soulbound"));
        tag38.appendTag(new NBTTagString("extratraittntexplosive"));
        tag38.appendTag(new NBTTagString("tconevo.primordial"));
        tag38.appendTag(new NBTTagString("fins"));
        tag32.setTag("Modifiers", tag38);
        tag1.setTag("TinkerData", tag32);
        var tag55 = new NBTTagList();
        var tag56 = new NBTTagCompound();
        tag56.setTag("identifier", new NBTTagString("endspeed"));
        tag56.setTag("color", new NBTTagInt(-1507370));
        tag56.setTag("level", new NBTTagInt(1));
        tag55.appendTag(tag56);
        var tag60 = new NBTTagCompound();
        tag60.setTag("identifier", new NBTTagString("tconevo.omnipotence"));
        tag60.setTag("color", new NBTTagInt(-11757164));
        tag60.setTag("level", new NBTTagInt(1));
        tag55.appendTag(tag60);
        var tag64 = new NBTTagCompound();
        tag64.setTag("identifier", new NBTTagString("tconevo.infinitum"));
        tag64.setTag("color", new NBTTagInt(-11757164));
        tag64.setTag("level", new NBTTagInt(1));
        tag55.appendTag(tag64);
        var tag68 = new NBTTagCompound();
        tag68.setTag("identifier", new NBTTagString("duritos"));
        tag68.setTag("color", new NBTTagInt(-7101283));
        tag68.setTag("level", new NBTTagInt(1));
        tag55.appendTag(tag68);
        var tag72 = new NBTTagCompound();
        tag72.setTag("identifier", new NBTTagString("toolleveling"));
        tag72.setTag("color", new NBTTagInt(16777215));
        tag72.setTag("level", new NBTTagInt(13));
        tag72.setTag("xp", new NBTTagInt(197062));
        tag72.setTag("bonus_modifiers", new NBTTagInt(12));
        tag55.appendTag(tag72);
        var tag78 = new NBTTagCompound();
        tag78.setTag("identifier", new NBTTagString("tconevo.entropic"));
        tag78.setTag("color", new NBTTagInt(16737792));
        tag78.setTag("level", new NBTTagInt(5));
        tag55.appendTag(tag78);
        var tag82 = new NBTTagCompound();
        tag82.setTag("identifier", new NBTTagString("sharpness"));
        tag82.setTag("current", new NBTTagInt(360));
        tag82.setTag("color", new NBTTagInt(16774902));
        tag82.setTag("level", new NBTTagInt(5));
        tag82.setTag("max", new NBTTagInt(360));
        tag82.setTag("extraInfo", new NBTTagString("360 / 360"));
        tag55.appendTag(tag82);
        var tag89 = new NBTTagCompound();
        tag89.setTag("identifier", new NBTTagString("tconevo.flux_burn"));
        tag89.setTag("color", new NBTTagInt(11150920));
        tag89.setTag("level", new NBTTagInt(5));
        tag55.appendTag(tag89);
        var tag93 = new NBTTagCompound();
        tag93.setTag("identifier", new NBTTagString("creative"));
        tag93.setTag("color", new NBTTagInt(0));
        tag93.setTag("level", new NBTTagInt(64));
        tag55.appendTag(tag93);
        var tag97 = new NBTTagCompound();
        tag97.setTag("identifier", new NBTTagString("luck"));
        tag97.setTag("current", new NBTTagInt(360));
        tag97.setTag("color", new NBTTagInt(2970082));
        tag97.setTag("level", new NBTTagInt(3));
        tag97.setTag("max", new NBTTagInt(360));
        tag97.setTag("modifierUsed", new NBTTagByte((byte) 1));
        tag97.setTag("extraInfo", new NBTTagString("360 / 360"));
        tag55.appendTag(tag97);
        var tag105 = new NBTTagCompound();
        tag105.setTag("identifier", new NBTTagString("beheading"));
        tag105.setTag("color", new NBTTagInt(1070923));
        tag105.setTag("level", new NBTTagInt(10));
        tag55.appendTag(tag105);
        var tag109 = new NBTTagCompound();
        tag109.setTag("identifier", new NBTTagString("necrotic"));
        tag109.setTag("color", new NBTTagInt(6160384));
        tag109.setTag("level", new NBTTagInt(10));
        tag55.appendTag(tag109);
        var tag113 = new NBTTagCompound();
        tag113.setTag("identifier", new NBTTagString("fiery"));
        tag113.setTag("current", new NBTTagInt(125));
        tag113.setTag("color", new NBTTagInt(15375922));
        tag113.setTag("level", new NBTTagInt(5));
        tag113.setTag("max", new NBTTagInt(125));
        tag113.setTag("extraInfo", new NBTTagString("125 / 125"));
        tag55.appendTag(tag113);
        var tag120 = new NBTTagCompound();
        tag120.setTag("identifier", new NBTTagString("tconevo.reaping"));
        tag120.setTag("color", new NBTTagInt(1983894));
        tag120.setTag("level", new NBTTagInt(5));
        tag55.appendTag(tag120);
        var tag124 = new NBTTagCompound();
        tag124.setTag("identifier", new NBTTagString("emerald"));
        tag124.setTag("color", new NBTTagInt(4322180));
        tag55.appendTag(tag124);
        var tag127 = new NBTTagCompound();
        tag127.setTag("identifier", new NBTTagString("diamond"));
        tag127.setTag("color", new NBTTagInt(9237730));
        tag55.appendTag(tag127);
        var tag130 = new NBTTagCompound();
        tag130.setTag("identifier", new NBTTagString("soulbound"));
        tag130.setTag("color", new NBTTagInt(16120748));
        tag55.appendTag(tag130);
        var tag133 = new NBTTagCompound();
        tag133.setTag("identifier", new NBTTagString("explosive"));
        tag133.setTag("color", new NBTTagInt(-43691));
        tag133.setTag("level", new NBTTagInt(1));
        tag55.appendTag(tag133);
        var tag137 = new NBTTagCompound();
        tag137.setTag("identifier", new NBTTagString("extratraittntexplosive"));
        tag137.setTag("color", new NBTTagInt(-43691));
        tag55.appendTag(tag137);
        var tag140 = new NBTTagCompound();
        tag140.setTag("identifier", new NBTTagString("tconevo.primordial"));
        tag140.setTag("color", new NBTTagInt(4411999));
        tag140.setTag("level", new NBTTagInt(5));
        tag55.appendTag(tag140);
        var tag144 = new NBTTagCompound();
        tag144.setTag("identifier", new NBTTagString("fins"));
        tag144.setTag("color", new NBTTagInt(11259375));
        tag144.setTag("level", new NBTTagInt(1));
        tag55.appendTag(tag144);
        tag1.setTag("Modifiers", tag55);
        var tag148 = new NBTTagList();
        tag148.appendTag(new NBTTagString("endspeed"));
        tag148.appendTag(new NBTTagString("tconevo.omnipotence"));
        tag148.appendTag(new NBTTagString("tconevo.infinitum"));
        tag148.appendTag(new NBTTagString("duritos"));
        tag148.appendTag(new NBTTagString("toolleveling"));
        tag148.appendTag(new NBTTagString("tconevo.entropic"));
        tag148.appendTag(new NBTTagString("tconevo.flux_burn"));
        tag148.appendTag(new NBTTagString("luck"));
        tag148.appendTag(new NBTTagString("necrotic"));
        tag148.appendTag(new NBTTagString("fiery"));
        tag148.appendTag(new NBTTagString("tconevo.reaping"));
        tag148.appendTag(new NBTTagString("explosive"));
        tag148.appendTag(new NBTTagString("tconevo.primordial"));
        tag148.appendTag(new NBTTagString("fins"));
        tag1.setTag("Traits", tag148);
        return tag1;
    }

    private static NBTTagCompound starfallBowTag() {
        var tag1 = new NBTTagCompound();
        tag1.setTag("EvolvedTier", new NBTTagInt(3));
        tag1.setTag("Unbreakable", new NBTTagByte((byte) 1));
        var tag4 = new NBTTagCompound();
        tag4.setTag("AttackSpeedMultiplier", new NBTTagFloat(1.0F));
        tag4.setTag("MiningSpeed", new NBTTagFloat(44.3F));
        tag4.setTag("DrawSpeed", new NBTTagFloat(3.9299998F));
        tag4.setTag("FreeModifiers", new NBTTagInt(3));
        tag4.setTag("ProjectileBonusDamage", new NBTTagFloat(342.0F));
        tag4.setTag("Durability", new NBTTagInt(4286));
        tag4.setTag("HarvestLevel", new NBTTagInt(93));
        tag4.setTag("Attack", new NBTTagFloat(114514.0F));
        tag4.setTag("Range", new NBTTagFloat(1.5F));
        tag1.setTag("StatsOriginal", tag4);
        var tag14 = new NBTTagCompound();
        var tag15 = new NBTTagList();
        tag15.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.difficulty12plus"));
        tag14.setTag(LocalizedItemText.LORE, tag15);
        LocalizedItemText.name(tag14, "text.novaeng_core.weapon.thousand_stars");
        tag1.setTag("display", tag14);
        tag1.setTag("ResetFlag", new NBTTagByte((byte) 0));
        var tag19 = new NBTTagCompound();
        tag19.setTag("AttackSpeedMultiplier", new NBTTagFloat(1.2345679E11F));
        tag19.setTag("MiningSpeed", new NBTTagFloat(500.0F));
        tag19.setTag("DrawSpeed", new NBTTagFloat(1.2345679E8F));
        tag19.setTag("FreeModifiers", new NBTTagInt(21));
        tag19.setTag("ProjectileBonusDamage", new NBTTagFloat(342.0F));
        tag19.setTag("Durability", new NBTTagInt(6929));
        tag19.setTag("HarvestLevel", new NBTTagInt(93));
        tag19.setTag("Attack", new NBTTagFloat(1.234568E15F));
        tag19.setTag("Range", new NBTTagFloat(1.5F));
        tag1.setTag("Stats", tag19);
        var tag29 = new NBTTagCompound();
        var tag30 = new NBTTagList();
        tag30.appendTag(new NBTTagString("tool"));
        tag30.appendTag(new NBTTagString("launcher"));
        tag29.setTag("Categories", tag30);
        tag1.setTag("Special", tag29);
        tag1.setTag("EvolvedEnergy", new NBTTagInt(7762770));
        tag1.setTag("PhotovoltaicRate", new NBTTagInt(204800));
        var tag35 = new NBTTagCompound();
        tag35.setTag("UsedModifiers", new NBTTagInt(58));
        var tag37 = new NBTTagList();
        tag37.appendTag(new NBTTagString("chaotic_metal"));
        tag37.appendTag(new NBTTagString("infinity_metal"));
        tag37.appendTag(new NBTTagString("universal_metal"));
        tag37.appendTag(new NBTTagString("soularium"));
        tag35.setTag("Materials", tag37);
        var tag42 = new NBTTagList();
        tag42.appendTag(new NBTTagString("tconevo.draconic_energy"));
        tag42.appendTag(new NBTTagString("tconevo.draconic_draw_speed"));
        tag42.appendTag(new NBTTagString("tconevo.draconic_arrow_speed"));
        tag42.appendTag(new NBTTagString("toolleveling"));
        tag42.appendTag(new NBTTagString("tconevo.entropic"));
        tag42.appendTag(new NBTTagString("tconevo.flux_burn"));
        tag42.appendTag(new NBTTagString("tconevo.reaping"));
        tag42.appendTag(new NBTTagString("creative"));
        tag42.appendTag(new NBTTagString("fiery"));
        tag42.appendTag(new NBTTagString("beheading"));
        tag42.appendTag(new NBTTagString("necrotic"));
        tag42.appendTag(new NBTTagString("sharpness"));
        tag42.appendTag(new NBTTagString("haste"));
        tag42.appendTag(new NBTTagString("soulbound"));
        tag42.appendTag(new NBTTagString("emerald"));
        tag42.appendTag(new NBTTagString("diamond"));
        tag42.appendTag(new NBTTagString("tconevo.photovoltaic"));
        tag42.appendTag(new NBTTagString("tconevo.primordial"));
        tag35.setTag("Modifiers", tag42);
        tag1.setTag("TinkerData", tag35);
        var tag61 = new NBTTagList();
        tag61.appendTag(new NBTTagString("tconevo.soul_rend3"));
        tag61.appendTag(new NBTTagString("tconevo.evolved"));
        tag61.appendTag(new NBTTagString("tconevo.draconic_energy"));
        tag61.appendTag(new NBTTagString("tconevo.draconic_draw_speed"));
        tag61.appendTag(new NBTTagString("tconevo.draconic_arrow_speed"));
        tag61.appendTag(new NBTTagString("tconevo.omnipotence"));
        tag61.appendTag(new NBTTagString("tconevo.infinitum"));
        tag61.appendTag(new NBTTagString("tconevo.ruination"));
        tag61.appendTag(new NBTTagString("crumbling"));
        tag61.appendTag(new NBTTagString("writable1"));
        tag61.appendTag(new NBTTagString("toolleveling"));
        tag61.appendTag(new NBTTagString("tconevo.entropic"));
        tag61.appendTag(new NBTTagString("tconevo.flux_burn"));
        tag61.appendTag(new NBTTagString("tconevo.reaping"));
        tag61.appendTag(new NBTTagString("fiery"));
        tag61.appendTag(new NBTTagString("necrotic"));
        tag61.appendTag(new NBTTagString("tconevo.photovoltaic"));
        tag61.appendTag(new NBTTagString("tconevo.primordial"));
        tag1.setTag("Traits", tag61);
        var tag80 = new NBTTagList();
        var tag81 = new NBTTagCompound();
        tag81.setTag("identifier", new NBTTagString("tconevo.soul_rend"));
        tag81.setTag("color", new NBTTagInt(-10066330));
        tag81.setTag("level", new NBTTagInt(3));
        tag80.appendTag(tag81);
        var tag85 = new NBTTagCompound();
        tag85.setTag("identifier", new NBTTagString("tconevo.evolved"));
        tag85.setTag("color", new NBTTagInt(-10066330));
        tag85.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag85);
        var tag89 = new NBTTagCompound();
        tag89.setTag("identifier", new NBTTagString("tconevo.draconic_energy"));
        tag89.setTag("color", new NBTTagInt(43690));
        tag89.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag89);
        var tag93 = new NBTTagCompound();
        tag93.setTag("identifier", new NBTTagString("tconevo.draconic_draw_speed"));
        tag93.setTag("color", new NBTTagInt(43690));
        tag93.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag93);
        var tag97 = new NBTTagCompound();
        tag97.setTag("identifier", new NBTTagString("tconevo.draconic_arrow_speed"));
        tag97.setTag("color", new NBTTagInt(43690));
        tag97.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag97);
        var tag101 = new NBTTagCompound();
        tag101.setTag("identifier", new NBTTagString("tconevo.omnipotence"));
        tag101.setTag("color", new NBTTagInt(-11757164));
        tag101.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag101);
        var tag105 = new NBTTagCompound();
        tag105.setTag("identifier", new NBTTagString("tconevo.infinitum"));
        tag105.setTag("color", new NBTTagInt(-11757164));
        tag105.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag105);
        var tag109 = new NBTTagCompound();
        tag109.setTag("identifier", new NBTTagString("tconevo.ruination"));
        tag109.setTag("color", new NBTTagInt(-2662954));
        tag109.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag109);
        var tag113 = new NBTTagCompound();
        tag113.setTag("identifier", new NBTTagString("crumbling"));
        tag113.setTag("color", new NBTTagInt(-2662954));
        tag113.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag113);
        var tag117 = new NBTTagCompound();
        tag117.setTag("identifier", new NBTTagString("writable"));
        tag117.setTag("color", new NBTTagInt(-9872563));
        tag117.setTag("level", new NBTTagInt(1));
        tag117.setTag("writable1", new NBTTagByte((byte) 1));
        tag80.appendTag(tag117);
        var tag122 = new NBTTagCompound();
        tag122.setTag("identifier", new NBTTagString("toolleveling"));
        tag122.setTag("color", new NBTTagInt(16777215));
        tag122.setTag("level", new NBTTagInt(1));
        tag122.setTag("xp", new NBTTagInt(0));
        tag122.setTag("bonus_modifiers", new NBTTagInt(0));
        tag80.appendTag(tag122);
        var tag128 = new NBTTagCompound();
        tag128.setTag("identifier", new NBTTagString("tconevo.entropic"));
        tag128.setTag("color", new NBTTagInt(16737792));
        tag128.setTag("level", new NBTTagInt(5));
        tag80.appendTag(tag128);
        var tag132 = new NBTTagCompound();
        tag132.setTag("identifier", new NBTTagString("tconevo.flux_burn"));
        tag132.setTag("color", new NBTTagInt(11150920));
        tag132.setTag("level", new NBTTagInt(5));
        tag80.appendTag(tag132);
        var tag136 = new NBTTagCompound();
        tag136.setTag("identifier", new NBTTagString("tconevo.reaping"));
        tag136.setTag("color", new NBTTagInt(1983894));
        tag136.setTag("level", new NBTTagInt(5));
        tag80.appendTag(tag136);
        var tag140 = new NBTTagCompound();
        tag140.setTag("identifier", new NBTTagString("creative"));
        tag140.setTag("color", new NBTTagInt(0));
        tag140.setTag("level", new NBTTagInt(64));
        tag80.appendTag(tag140);
        var tag144 = new NBTTagCompound();
        tag144.setTag("identifier", new NBTTagString("fiery"));
        tag144.setTag("current", new NBTTagInt(125));
        tag144.setTag("color", new NBTTagInt(15375922));
        tag144.setTag("level", new NBTTagInt(5));
        tag144.setTag("max", new NBTTagInt(125));
        tag144.setTag("extraInfo", new NBTTagString("125 / 125"));
        tag80.appendTag(tag144);
        var tag151 = new NBTTagCompound();
        tag151.setTag("identifier", new NBTTagString("beheading"));
        tag151.setTag("color", new NBTTagInt(1070923));
        tag151.setTag("level", new NBTTagInt(10));
        tag80.appendTag(tag151);
        var tag155 = new NBTTagCompound();
        tag155.setTag("identifier", new NBTTagString("necrotic"));
        tag155.setTag("color", new NBTTagInt(6160384));
        tag155.setTag("level", new NBTTagInt(10));
        tag80.appendTag(tag155);
        var tag159 = new NBTTagCompound();
        tag159.setTag("identifier", new NBTTagString("sharpness"));
        tag159.setTag("current", new NBTTagInt(360));
        tag159.setTag("color", new NBTTagInt(16774902));
        tag159.setTag("level", new NBTTagInt(5));
        tag159.setTag("max", new NBTTagInt(360));
        tag159.setTag("extraInfo", new NBTTagString("360 / 360"));
        tag80.appendTag(tag159);
        var tag166 = new NBTTagCompound();
        tag166.setTag("identifier", new NBTTagString("haste"));
        tag166.setTag("current", new NBTTagInt(250));
        tag166.setTag("color", new NBTTagInt(9502720));
        tag166.setTag("level", new NBTTagInt(5));
        tag166.setTag("max", new NBTTagInt(250));
        tag166.setTag("extraInfo", new NBTTagString("250 / 250"));
        tag80.appendTag(tag166);
        var tag173 = new NBTTagCompound();
        tag173.setTag("identifier", new NBTTagString("soulbound"));
        tag173.setTag("color", new NBTTagInt(16120748));
        tag80.appendTag(tag173);
        var tag176 = new NBTTagCompound();
        tag176.setTag("identifier", new NBTTagString("emerald"));
        tag176.setTag("color", new NBTTagInt(4322180));
        tag80.appendTag(tag176);
        var tag179 = new NBTTagCompound();
        tag179.setTag("identifier", new NBTTagString("diamond"));
        tag179.setTag("color", new NBTTagInt(9237730));
        tag80.appendTag(tag179);
        var tag182 = new NBTTagCompound();
        tag182.setTag("identifier", new NBTTagString("tconevo.photovoltaic"));
        tag182.setTag("color", new NBTTagInt(3894951));
        tag182.setTag("level", new NBTTagInt(1));
        tag80.appendTag(tag182);
        var tag186 = new NBTTagCompound();
        tag186.setTag("identifier", new NBTTagString("tconevo.primordial"));
        tag186.setTag("color", new NBTTagInt(4411999));
        tag186.setTag("level", new NBTTagInt(5));
        tag80.appendTag(tag186);
        tag1.setTag("Modifiers", tag80);
        return tag1;
    }

    private static NBTTagCompound sceptreTag() {
        var tag1 = new NBTTagCompound();
        var tag2 = new NBTTagList();
        var tag3 = new NBTTagCompound();
        tag3.setTag("lvl", new NBTTagShort((short) 3));
        tag3.setTag("id", new NBTTagShort((short) 21));
        tag2.appendTag(tag3);
        tag1.setTag("ench", tag2);
        var tag6 = new NBTTagCompound();
        tag6.setTag("AttackSpeedMultiplier", new NBTTagFloat(1.0F));
        tag6.setTag("MiningSpeed", new NBTTagFloat(4.5F));
        tag6.setTag("DrawSpeed", new NBTTagFloat(1.0F));
        tag6.setTag("FreeModifiers", new NBTTagInt(3));
        tag6.setTag("ProjectileBonusDamage", new NBTTagFloat(0.0F));
        tag6.setTag("Durability", new NBTTagInt(3088));
        tag6.setTag("HarvestLevel", new NBTTagInt(93));
        tag6.setTag("Attack", new NBTTagFloat(4503.75F));
        tag6.setTag("Range", new NBTTagFloat(2.0F));
        tag1.setTag("StatsOriginal", tag6);
        tag1.setTag("Unbreakable", new NBTTagByte((byte) 1));
        var tag17 = new NBTTagCompound();
        var tag18 = new NBTTagList();
        tag18.appendTag(LocalizedItemText.line("text.novaeng_core.weapon.difficulty12"));
        tag17.setTag(LocalizedItemText.LORE, tag18);
        LocalizedItemText.name(tag17, "text.novaeng_core.weapon.firecracker");
        tag1.setTag("display", tag17);
        var tag21 = new NBTTagCompound();
        tag21.setTag("AttackSpeedMultiplier", new NBTTagFloat(2.0F));
        tag21.setTag("MiningSpeed", new NBTTagFloat(5.0F));
        tag21.setTag("DrawSpeed", new NBTTagFloat(1.5F));
        tag21.setTag("FreeModifiers", new NBTTagInt(6));
        tag21.setTag("ProjectileBonusDamage", new NBTTagFloat(0.0F));
        tag21.setTag("Durability", new NBTTagInt(5132));
        tag21.setTag("HarvestLevel", new NBTTagInt(93));
        tag21.setTag("Attack", new NBTTagFloat(4511.449F));
        tag21.setTag("Range", new NBTTagFloat(2.0F));
        tag1.setTag("Stats", tag21);
        var tag31 = new NBTTagCompound();
        tag31.setTag("dint", new NBTTagInt(0));
        var tag33 = new NBTTagList();
        tag33.appendTag(new NBTTagString("tool"));
        tag33.appendTag(new NBTTagString("weapon"));
        tag33.appendTag(new NBTTagString("launcher"));
        tag31.setTag("Categories", tag33);
        tag31.setTag("bonus", new NBTTagFloat(50000.0F));
        tag31.setTag("killcount", new NBTTagInt(0));
        tag31.setTag("curse", new NBTTagInt(0));
        tag31.setTag("health", new NBTTagFloat(1865.8833F));
        tag31.setTag("active", new NBTTagByte((byte) 0));
        tag31.setTag("brokenblocks", new NBTTagInt(0));
        tag31.setTag("radius", new NBTTagFloat(0.0F));
        tag31.setTag("dfloat", new NBTTagFloat(0.0F));
        tag1.setTag("Special", tag31);
        var tag45 = new NBTTagCompound();
        tag45.setTag("UsedModifiers", new NBTTagInt(67));
        var tag47 = new NBTTagList();
        tag47.appendTag(new NBTTagString("universal_metal"));
        tag47.appendTag(new NBTTagString("infinity_metal"));
        tag47.appendTag(new NBTTagString("platinum"));
        tag47.appendTag(new NBTTagString("nihilite"));
        tag45.setTag("Materials", tag47);
        var tag52 = new NBTTagList();
        tag52.appendTag(new NBTTagString("toolleveling"));
        tag52.appendTag(new NBTTagString("extratraitvibrant_crystaltconevo.chain_lightning"));
        tag52.appendTag(new NBTTagString("creative"));
        tag52.appendTag(new NBTTagString("tconevo.entropic"));
        tag52.appendTag(new NBTTagString("webbed"));
        tag52.appendTag(new NBTTagString("tconevo.flux_burn"));
        tag52.appendTag(new NBTTagString("tconevo.primordial"));
        tag52.appendTag(new NBTTagString("tconevo.reaping"));
        tag52.appendTag(new NBTTagString("knockback"));
        tag52.appendTag(new NBTTagString("beheading"));
        tag52.appendTag(new NBTTagString("necrotic"));
        tag52.appendTag(new NBTTagString("soulbound"));
        tag52.appendTag(new NBTTagString("luck"));
        tag52.appendTag(new NBTTagString("sharpness"));
        tag52.appendTag(new NBTTagString("shulking"));
        tag52.appendTag(new NBTTagString("haste"));
        tag52.appendTag(new NBTTagString("fiery"));
        tag52.appendTag(new NBTTagString("emerald"));
        tag52.appendTag(new NBTTagString("diamond"));
        tag45.setTag("Modifiers", tag52);
        tag1.setTag("TinkerData", tag45);
        var tag72 = new NBTTagList();
        var tag73 = new NBTTagCompound();
        tag73.setTag("identifier", new NBTTagString("crumbling"));
        tag73.setTag("color", new NBTTagInt(-2662954));
        tag73.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag73);
        var tag77 = new NBTTagCompound();
        tag77.setTag("identifier", new NBTTagString("tconevo.ruination"));
        tag77.setTag("color", new NBTTagInt(-2662954));
        tag77.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag77);
        var tag81 = new NBTTagCompound();
        tag81.setTag("identifier", new NBTTagString("tconevo.omnipotence"));
        tag81.setTag("color", new NBTTagInt(-11757164));
        tag81.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag81);
        var tag85 = new NBTTagCompound();
        tag85.setTag("identifier", new NBTTagString("tconevo.infinitum"));
        tag85.setTag("color", new NBTTagInt(-11757164));
        tag85.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag85);
        var tag89 = new NBTTagCompound();
        tag89.setTag("identifier", new NBTTagString("coldblooded"));
        tag89.setTag("color", new NBTTagInt(-10366477));
        tag89.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag89);
        var tag93 = new NBTTagCompound();
        tag93.setTag("identifier", new NBTTagString("souleater"));
        tag93.setTag("color", new NBTTagInt(-11184811));
        tag93.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag93);
        var tag97 = new NBTTagCompound();
        tag97.setTag("identifier", new NBTTagString("toolleveling"));
        tag97.setTag("color", new NBTTagInt(16777215));
        tag97.setTag("level", new NBTTagInt(7));
        tag97.setTag("xp", new NBTTagInt(19824));
        tag97.setTag("bonus_modifiers", new NBTTagInt(6));
        tag72.appendTag(tag97);
        var tag103 = new NBTTagCompound();
        tag103.setTag("identifier", new NBTTagString("tconevo.chain_lightning"));
        tag103.setTag("color", new NBTTagInt(-9845976));
        tag103.setTag("level", new NBTTagInt(1));
        tag72.appendTag(tag103);
        var tag107 = new NBTTagCompound();
        tag107.setTag("identifier", new NBTTagString("extratraitvibrant_crystaltconevo.chain_lightning"));
        tag107.setTag("color", new NBTTagInt(-9845976));
        tag72.appendTag(tag107);
        var tag110 = new NBTTagCompound();
        tag110.setTag("identifier", new NBTTagString("creative"));
        tag110.setTag("color", new NBTTagInt(0));
        tag110.setTag("level", new NBTTagInt(64));
        tag72.appendTag(tag110);
        var tag114 = new NBTTagCompound();
        tag114.setTag("identifier", new NBTTagString("tconevo.entropic"));
        tag114.setTag("color", new NBTTagInt(16737792));
        tag114.setTag("level", new NBTTagInt(5));
        tag72.appendTag(tag114);
        var tag118 = new NBTTagCompound();
        tag118.setTag("identifier", new NBTTagString("webbed"));
        tag118.setTag("color", new NBTTagInt(16777215));
        tag118.setTag("level", new NBTTagInt(3));
        tag72.appendTag(tag118);
        var tag122 = new NBTTagCompound();
        tag122.setTag("identifier", new NBTTagString("tconevo.flux_burn"));
        tag122.setTag("color", new NBTTagInt(11150920));
        tag122.setTag("level", new NBTTagInt(5));
        tag72.appendTag(tag122);
        var tag126 = new NBTTagCompound();
        tag126.setTag("identifier", new NBTTagString("tconevo.primordial"));
        tag126.setTag("color", new NBTTagInt(4411999));
        tag126.setTag("level", new NBTTagInt(5));
        tag72.appendTag(tag126);
        var tag130 = new NBTTagCompound();
        tag130.setTag("identifier", new NBTTagString("tconevo.reaping"));
        tag130.setTag("color", new NBTTagInt(1983894));
        tag130.setTag("level", new NBTTagInt(5));
        tag72.appendTag(tag130);
        var tag134 = new NBTTagCompound();
        tag134.setTag("identifier", new NBTTagString("knockback"));
        tag134.setTag("current", new NBTTagInt(50));
        tag134.setTag("color", new NBTTagInt(10461087));
        tag134.setTag("level", new NBTTagInt(5));
        tag134.setTag("max", new NBTTagInt(50));
        tag134.setTag("extraInfo", new NBTTagString("49 / 50"));
        tag72.appendTag(tag134);
        var tag141 = new NBTTagCompound();
        tag141.setTag("identifier", new NBTTagString("beheading"));
        tag141.setTag("color", new NBTTagInt(1070923));
        tag141.setTag("level", new NBTTagInt(10));
        tag72.appendTag(tag141);
        var tag145 = new NBTTagCompound();
        tag145.setTag("identifier", new NBTTagString("necrotic"));
        tag145.setTag("color", new NBTTagInt(6160384));
        tag145.setTag("level", new NBTTagInt(10));
        tag72.appendTag(tag145);
        var tag149 = new NBTTagCompound();
        tag149.setTag("identifier", new NBTTagString("soulbound"));
        tag149.setTag("color", new NBTTagInt(16120748));
        tag72.appendTag(tag149);
        var tag152 = new NBTTagCompound();
        tag152.setTag("identifier", new NBTTagString("luck"));
        tag152.setTag("current", new NBTTagInt(360));
        tag152.setTag("color", new NBTTagInt(2970082));
        tag152.setTag("level", new NBTTagInt(3));
        tag152.setTag("max", new NBTTagInt(360));
        tag152.setTag("modifierUsed", new NBTTagByte((byte) 1));
        tag152.setTag("extraInfo", new NBTTagString("359 / 360"));
        tag72.appendTag(tag152);
        var tag160 = new NBTTagCompound();
        tag160.setTag("identifier", new NBTTagString("sharpness"));
        tag160.setTag("current", new NBTTagInt(360));
        tag160.setTag("color", new NBTTagInt(16774902));
        tag160.setTag("level", new NBTTagInt(5));
        tag160.setTag("max", new NBTTagInt(360));
        tag160.setTag("extraInfo", new NBTTagString("359 / 360"));
        tag72.appendTag(tag160);
        var tag167 = new NBTTagCompound();
        tag167.setTag("identifier", new NBTTagString("shulking"));
        tag167.setTag("current", new NBTTagInt(50));
        tag167.setTag("color", new NBTTagInt(11193599));
        tag167.setTag("level", new NBTTagInt(1));
        tag167.setTag("max", new NBTTagInt(50));
        tag167.setTag("extraInfo", new NBTTagString("49 / 50"));
        tag72.appendTag(tag167);
        var tag174 = new NBTTagCompound();
        tag174.setTag("identifier", new NBTTagString("haste"));
        tag174.setTag("current", new NBTTagInt(250));
        tag174.setTag("color", new NBTTagInt(9502720));
        tag174.setTag("level", new NBTTagInt(5));
        tag174.setTag("max", new NBTTagInt(250));
        tag174.setTag("extraInfo", new NBTTagString("249 / 250"));
        tag72.appendTag(tag174);
        var tag181 = new NBTTagCompound();
        tag181.setTag("identifier", new NBTTagString("fiery"));
        tag181.setTag("current", new NBTTagInt(125));
        tag181.setTag("color", new NBTTagInt(15375922));
        tag181.setTag("level", new NBTTagInt(5));
        tag181.setTag("max", new NBTTagInt(125));
        tag181.setTag("extraInfo", new NBTTagString("124 / 125"));
        tag72.appendTag(tag181);
        var tag188 = new NBTTagCompound();
        tag188.setTag("identifier", new NBTTagString("emerald"));
        tag188.setTag("color", new NBTTagInt(4322180));
        tag72.appendTag(tag188);
        var tag191 = new NBTTagCompound();
        tag191.setTag("identifier", new NBTTagString("diamond"));
        tag191.setTag("color", new NBTTagInt(9237730));
        tag72.appendTag(tag191);
        tag1.setTag("Modifiers", tag72);
        var tag194 = new NBTTagList();
        tag194.appendTag(new NBTTagString("crumbling"));
        tag194.appendTag(new NBTTagString("tconevo.ruination"));
        tag194.appendTag(new NBTTagString("tconevo.omnipotence"));
        tag194.appendTag(new NBTTagString("tconevo.infinitum"));
        tag194.appendTag(new NBTTagString("coldblooded"));
        tag194.appendTag(new NBTTagString("souleater"));
        tag194.appendTag(new NBTTagString("toolleveling"));
        tag194.appendTag(new NBTTagString("tconevo.chain_lightning"));
        tag194.appendTag(new NBTTagString("tconevo.entropic"));
        tag194.appendTag(new NBTTagString("webbed"));
        tag194.appendTag(new NBTTagString("tconevo.flux_burn"));
        tag194.appendTag(new NBTTagString("tconevo.primordial"));
        tag194.appendTag(new NBTTagString("tconevo.reaping"));
        tag194.appendTag(new NBTTagString("knockback"));
        tag194.appendTag(new NBTTagString("necrotic"));
        tag194.appendTag(new NBTTagString("luck"));
        tag194.appendTag(new NBTTagString("shulking"));
        tag194.appendTag(new NBTTagString("fiery"));
        tag1.setTag("Traits", tag194);
        return tag1;
    }

    private static NBTTagCompound chaoticBootsTag() {
        var tag1 = new NBTTagCompound();
        var tag2 = new NBTTagCompound();
        tag2.setTag("shieldRec", new NBTTagByte((byte) 4));
        tag2.setTag("shieldCap", new NBTTagByte((byte) 4));
        tag2.setTag("rfCap", new NBTTagByte((byte) 4));
        tag2.setTag("jumpBoost", new NBTTagByte((byte) 4));
        tag1.setTag("DEUpgrades", tag2);
        tag1.setTag("Energy", new NBTTagInt(1920000000));
        tag1.setTag("isStable", new NBTTagByte((byte) 1));
        return tag1;
    }

    private static NBTTagCompound chaoticChestTag() {
        var tag1 = new NBTTagCompound();
        var tag2 = new NBTTagCompound();
        tag2.setTag("attackDmg", new NBTTagByte((byte) 4));
        tag2.setTag("shieldRec", new NBTTagByte((byte) 4));
        tag2.setTag("shieldCap", new NBTTagByte((byte) 4));
        tag2.setTag("rfCap", new NBTTagByte((byte) 4));
        tag1.setTag("DEUpgrades", tag2);
        tag1.setTag("Energy", new NBTTagInt(1920000000));
        tag1.setTag("isStable", new NBTTagByte((byte) 1));
        return tag1;
    }

    private static NBTTagCompound chaoticHelmTag() {
        var tag1 = new NBTTagCompound();
        var tag2 = new NBTTagCompound();
        tag2.setTag("shieldRec", new NBTTagByte((byte) 4));
        tag2.setTag("shieldCap", new NBTTagByte((byte) 4));
        tag2.setTag("rfCap", new NBTTagByte((byte) 4));
        tag1.setTag("DEUpgrades", tag2);
        tag1.setTag("Energy", new NBTTagInt(1920000000));
        tag1.setTag("isStable", new NBTTagByte((byte) 1));
        return tag1;
    }

    private static NBTTagCompound chaoticLegsTag() {
        var tag1 = new NBTTagCompound();
        var tag2 = new NBTTagCompound();
        tag2.setTag("moveSpeed", new NBTTagByte((byte) 4));
        tag2.setTag("shieldRec", new NBTTagByte((byte) 4));
        tag2.setTag("shieldCap", new NBTTagByte((byte) 4));
        tag2.setTag("rfCap", new NBTTagByte((byte) 4));
        tag1.setTag("DEUpgrades", tag2);
        tag1.setTag("Energy", new NBTTagInt(1920000000));
        tag1.setTag("isStable", new NBTTagByte((byte) 1));
        return tag1;
    }

    private static NBTTagCompound ultimateEnergyCubeTag() {
        var tag1 = new NBTTagCompound();
        tag1.setTag("tier", new NBTTagInt(3));
        var tag3 = new NBTTagCompound();
        tag3.setTag("energyStored", new NBTTagDouble(1.28E12D));
        tag1.setTag("mekData", tag3);
        return tag1;
    }
}
