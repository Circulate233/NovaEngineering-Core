package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import ae2.api.stacks.GenericStack;
import cofh.thermalexpansion.init.TEItems;
import com.circulation.prototype_eng.api.machine.attribute.AttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.NumericAttributeModifier;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.CatalystRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveContext;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MelonFusionMachine;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mekanism.common.MekanismItems;
import mekanism.generators.common.GeneratorsBlocks;
import morph.avaritia.init.ModBlocks;
import morph.avaritia.init.ModItems;
import nc.init.NCItems;
import net.lrsoft.mets.item.reactor.ReactorItemManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeModContainer;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import quaternary.botaniatweaks.modules.botania.ModuleBotania;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.gas;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MelonFusionRecipes {
    private static final ResourceLocation ENERGY = id("melonfusion/energy");
    private static final ResourceLocation MELON = id("melonfusion/melon");
    private static final ResourceLocation PUMPKIN = id("melonfusion/pumpkin");
    private static final ResourceLocation FUEL = id("melonfusion/fuel");
    private static final ResourceLocation OUTPUT = id("melonfusion/output");
    private static final ResourceLocation MATERIAL_CHANCE = id("melonfusion/material_consumption");
    private static final ResourceLocation FUEL_CHANCE = id("melonfusion/fuel_consumption");
    private static final ResourceLocation FUEL_AMOUNT = id("melonfusion/fuel_amount");

    private MelonFusionRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var gas = gas("ethene", 3_200);
        var fuel = input(FUEL, FUEL_CHANCE, gas);
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, 0, 1, 0, true));
        var builder = new RecipeBuilder(id("melonfusion/melongod"), 320)
            .addRequirement(input(MELON, MATERIAL_CHANCE, item(Blocks.MELON_BLOCK, 0, 4)))
            .addRequirement(input(PUMPKIN, MATERIAL_CHANCE, item(Blocks.PUMPKIN, 0, 4)))
            .addRequirement(fuel)
            .addRequirement(energy)
            .addOutput(OUTPUT, item(Items.MELON, 0, 64));

        var upgrades = new ObjectArrayList<>(ObjectList.of(
            discount(item(Items.MELON, 0, 64), 0.99, 1.0),
            discount(item(Blocks.LIT_PUMPKIN, 0, 64), 0.99, 1.0),
            discount(item(MekanismItems.BioFuel, 0, 64), 0.95, 1.0),
            discount(taggedItem(Items.POTIONITEM, 0, 1, tag -> tag.setString("Potion", "cofhcore:swiftness4")), 0.94, 1.0),
            discount(item(Items.GOLDEN_APPLE, 1, 32), 0.9, 1.0),
            discount(item(ModuleBotania.taters.get(3), 0, 1), 0.9, 1.0),
            discount(item(ModBlocks.resource, 2, 16), 0.9, 0.85),
            discount(RegistryPackItems.MANA_CRYSTAL_3.genericStack(16), 0.88, 0.8),
            discount(item(ModItems.ultimate_stew, 0, 12), 0.88, 0.8),
            discount(item(com.meteor.extrabotany.common.item.ModItems.relics, 0, 1), 0.8, 0.6),
            discount(RegistryExtended.MEDAL_RADIANT_CHAMAELEON.genericStack(4), 0.8, 0.6),
            discount(RegistryPackItems.MANA_CORE.genericStack(1), 0.55, 0.4),
            discount(RegistryPackItems.RAINBOW_CORE.genericStack(1), 0.55, 0.4),
            discount(RegistryPackItems.ELEMENT_CORE.genericStack(1), 0.55, 0.4),
            discount(ethyleneBucket(), 1.0, 0.9),
            power(taggedItem(Items.POTIONITEM, 0, 1, tag -> tag.setString("Potion", "cofhcore:strength4")), 1.01, 2.0),
            power(item(GeneratorsBlocks.Generator, 3, 1), 1.1, 3.0),
            power(item(TEItems.itemFrame, 128, 64), 1.15, 4.0),
            power(item(ItemName.upgrade.getInstance(), 0, 64), 1.15, 4.0),
            power(item(ReactorItemManager.advOCHeatVent, 0, 32), 1.0, 5.0),
            power(item(vazkii.psi.common.item.base.ModItems.cadCore, 0, 1), 1.2, 6.0),
            power(item(MekanismItems.SpeedUpgrade, 0, 8), 1.2, 6.0),
            power(item(NCItems.upgrade, 0, 64), 1.2, 6.0),
            power(item(com.sosnitzka.taiga.Blocks.vibraniumBlock, 0, 32), 1.3, 8.0),
            power(RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(64), 1.3, 8.0),
            power(RegistryExtended.MEDAL_RADIANT_HOROLOGIUM.genericStack(4), 1.45, 10.0),
            power(RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(32), 1.5, 10.0),
            power(item(RegistryPackBlocks.FALLENSTARFORCEFIELDCONTROLBLOCK, 0, 32), 1.8, 15.0),
            power(RegistryPackItems.ANTIMATTER_CORE.genericStack(64), 2.2, 20.0),
            capacity(ethyleneTank(), 6.0),
            capacity(item(PackMachineItems.STARBURST_REACTOR_CONTROLLER, 0, 1), 8.0),
            capacity(item(PackMachineItems.MELONFUSION_CONTROLLER, 0, 1), 12.0)));
        if (Loader.isModLoaded("super_solar_panels")) {
            upgrades.add(upgrades.size() - 1, capacity(item("super_solar_panels:machines", 11, 1), 8.0));
        }
        for (int index = 0; index < upgrades.size(); index++) {
            var upgrade = upgrades.get(index);
            String name = "melonfusion/upgrade_" + index;
            builder.addRequirement(CatalystRequirement.of(id(name), upgrade.catalyst(), 0,
                ObjectLists.singleton(new SelectiveModifierDescriptor(id(name + "/modifier"), CallbackThread.ASYNC, context -> {
                    scale(context, MATERIAL_CHANCE, upgrade.materialChanceFactor());
                    scale(context, FUEL_CHANCE, upgrade.fuelChanceFactor());
                    if (upgrade.fuelAmountFactor() != 1) {
                        scale(context, FUEL_AMOUNT, upgrade.fuelAmountFactor());
                        long amount = Math.round(gas.amount() * context.process().attributes().value(FUEL_AMOUNT, 1));
                        context.putRequirementOverlay(fuel, name, RecipeOverlayTypes.RESOURCE_IO,
                            new ResourceRequirementPatch(ObjectLists.singleton(new GenericStack(gas.what(), amount)),
                                null, null, null, -1));
                    }
                    if (upgrade.powerFactor() != 1) scaleRecipeEnergy(context, energy, false, upgrade.powerFactor());
                    if (upgrade.durationFactor() != 1) context.mulProcessSpeed(name, 1 / upgrade.durationFactor());
                }))));
        }

        register(event, new DefaultRecipePool(MelonFusionMachine.POOL_ID, MelonFusionMachine.TITLE,
            ObjectLists.singleton(builder.build())));
    }

    private static RecipeRequirement<ResourceRequirement> input(ResourceLocation id, ResourceLocation chanceMultiplier,
                                                                GenericStack stack) {
        return RecipeRequirements.RESOURCES.requirement(id,
            new ResourceRequirement(ObjectLists.singleton(stack), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                false, new ResourceChance(100, chanceMultiplier), null));
    }

    private static GenericStack ethyleneBucket() {
        return taggedItem(ForgeModContainer.getInstance().universalBucket, 0, 1, tag -> {
            tag.setString("FluidName", "ethene");
            tag.setInteger("Amount", 1_000);
        });
    }

    private static void scale(SelectiveContext context, ResourceLocation attribute, double factor) {
        if (factor != 1) {
            context.putProcessAttributeModifier(attribute, new NumericAttributeModifier(context.modifierId().toString(),
                factor - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static GenericStack ethyleneTank() {
        return taggedItem(RegistrarBloodMagicBlocks.BLOOD_TANK, 15, 1, tag -> {
            var fluid = new NBTTagCompound();
            fluid.setString("FluidName", "liquidethene");
            fluid.setInteger("Amount", 524_288_000);
            tag.setTag("Fluid", fluid);
        });
    }

    private static Upgrade discount(GenericStack stack, double materialChance, double fuelChance) {
        return new Upgrade(stack, materialChance, fuelChance, 1, 1, 1);
    }

    private static Upgrade power(GenericStack stack, double fuelAmount, double power) {
        return new Upgrade(stack, 1, 1, fuelAmount, power, 1);
    }

    private static Upgrade capacity(GenericStack stack, double factor) {
        return new Upgrade(stack, 1, 1, factor, factor, factor);
    }

    private record Upgrade(GenericStack catalyst, double materialChanceFactor, double fuelChanceFactor,
                           double fuelAmountFactor, double powerFactor, double durationFactor) {
    }
}
