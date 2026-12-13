package github.kasuminova.novaeng.common.integration.prototype.processing.integration;

import ae2.api.integrations.igtooltip.TooltipBuilder;
import ae2.api.integrations.igtooltip.styles.Alignment;
import ae2.api.integrations.igtooltip.styles.LayoutStyle;
import ae2.api.integrations.igtooltip.styles.NumberFormat;
import ae2.api.integrations.igtooltip.styles.ProgressStyle;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.integration.top.ProbeInfoRegistrationEvent;
import com.circulation.prototype_eng.api.integration.top.ProbeInfoRegistry;
import com.circulation.prototype_eng.api.machine.MachineControllerHost;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import github.kasuminova.novaeng.NovaEngCoreConfig;
import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.IllumPoolState;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.MiningInventory;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.ProcessingCondition;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningMachineSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.CovalentOverloaderMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.HighTemperatureMeltingFactoryMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseInsolatorMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseLenseMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Captured owner-thread values are the only machine data consumed by the tooltip body.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SpecialMachineProbeInfo {
    private static final String[] MINING_MACHINES = {"small_ore_drill", "mineral_extractor", "mana_ore_drill",
        "orichalcos_drill", "void_miner", "different_world"};

    private SpecialMachineProbeInfo() {
    }

    @SubscribeEvent
    public static void register(ProbeInfoRegistrationEvent event) {
        condition(event.registry(), "phaselense", PhaseLenseMachine.CONDITION, false, false);
        condition(event.registry(), "high_temp_melting_factory", HighTemperatureMeltingFactoryMachine.CONDITION, false, true);
        condition(event.registry(), "covalent_overloader", CovalentOverloaderMachine.CONDITION, true, true);
        event.registry().registerMachine(id("phaseinsolator"), ProbeInfoRegistry.Mode.APPEND, (_, host, data) -> {
            var machine = host.machine();
            if (machine != null)
                data.setInteger("Fertilizer", machine.components().get(PhaseInsolatorMachine.FERTILIZER).amount());
        }, (_, context, tooltip) -> {
            if (context.serverData().hasKey("Fertilizer")) {
                box(tooltip).text(tooltip.localize("novaeng.processing.fertilizer.stored")
                    + " " + context.serverData().getInteger("Fertilizer"));
            }
        });
        if (NovaEngCoreConfig.SERVER.specialMachine
            && Loader.isModLoaded("botania") && Loader.isModLoaded("astralsorcery")) {
            event.registry().registerMachine(id("illum_pool"), ProbeInfoRegistry.Mode.APPEND,
                (_, host, data) -> captureIllumPool(host, data),
                (_, context, tooltip) -> illumPool(context.serverData(), tooltip));
        }
        if (MiningMachineSupport.enabled()) {
            for (String name : MINING_MACHINES) {
                event.registry().registerMachine(id(name), ProbeInfoRegistry.Mode.APPEND,
                    (_, host, data) -> captureMining(host, data),
                    (_, context, tooltip) -> mining(context.serverData(), tooltip));
            }
        }
    }

    private static void condition(ProbeInfoRegistry registry, String machineId,
                                  ComponentType<MachineInstance, ProcessingCondition> type,
                                  boolean pressure, boolean warnings) {
        registry.registerMachine(id(machineId), ProbeInfoRegistry.Mode.APPEND, (_, host, data) -> {
            var machine = host.machine();
            if (machine == null) return;
            var state = machine.components().get(type);
            data.setFloat("Value", state.value());
            data.setDouble("Duration", state.duration());
        }, (_, context, tooltip) -> {
            var data = context.serverData();
            if (!data.hasKey("Value")) return;
            float value = data.getFloat("Value");
            var panel = box(tooltip);
            panel.text(tooltip.localize(pressure ? "novaeng.processing.pressure" : "novaeng.processing.temperature")
                + (pressure ? format(" %.3f kPa", value) : format(" %.1f K", value)));
            panel.text(tooltip.localize("novaeng.processing.duration") + format(" %.2f%%", data.getDouble("Duration") * 100));
            if (warnings && value <= (pressure ? 8_500 : 1_500)) {
                panel.text(TextFormatting.YELLOW + tooltip.localize(pressure
                    ? value <= 5_000 ? "novaeng.processing.pressure.critical" : "novaeng.processing.pressure.low"
                    : value <= 1_000 ? "novaeng.processing.temperature.critical" : "novaeng.processing.temperature.low"));
            }
        });
    }

    private static void captureIllumPool(MachineControllerHost host, NBTTagCompound data) {
        var machine = host.machine();
        if (machine == null) return;
        var state = machine.components().get(IllumPoolState.TYPE);
        if (state == null) return;
        data.setBoolean("Present", true);
        data.setInteger("Mana", state.mana);
        data.setInteger("Illum", state.illum);
        data.setInteger("ManaCapacity", IllumPoolState.MAX_MANA);
        data.setInteger("IllumCapacity", IllumPoolState.MAX_ILLUM);
        data.setString("Mode", state.mode);
        data.setInteger("Size", state.size);
        data.setInteger("Purity", state.purity);
        data.setInteger("Polishing", state.polishing);
        data.setInteger("Parallelism", state.maximumParallelism());
        data.setFloat("ManaRatio", state.manaRatio());
    }

    private static void captureMining(MachineControllerHost host, NBTTagCompound data) {
        var machine = host.machine();
        if (machine == null) return;
        var inventory = machine.components().get(MiningInventory.TYPE);
        if (inventory == null) return;
        data.setBoolean("Present", true);
        data.setByte("Research", inventory.researchProgress(machine));
        data.setInteger("Components", inventory.componentCount());
    }

    private static void mining(NBTTagCompound data, TooltipBuilder tooltip) {
        if (!data.getBoolean("Present")) return;
        var box = box(tooltip);
        box.text(tooltip.localize("top.drill.status") + "  ");
        box.text(tooltip.localize("top.drill.research_progress") + data.getByte("Research") + "  ");
        box.text(tooltip.localize("top.drill.components_amount") + data.getInteger("Components"));
    }

    private static void illumPool(NBTTagCompound data, TooltipBuilder tooltip) {
        if (!data.getBoolean("Present")) return;
        int mana = data.getInteger("Mana");
        int illum = data.getInteger("Illum");
        int manaCapacity = data.getInteger("ManaCapacity");
        int illumCapacity = data.getInteger("IllumCapacity");
        float manaPercent = (float) mana / manaCapacity;
        float illumPercent = (float) illum / illumCapacity;
        var manaRow = box(tooltip).horizontal(new LayoutStyle().alignment(Alignment.CENTER));
        manaRow.text(tooltip.localize("top.illum_pool.mana.stored"));
        manaRow.progress(Math.round(manaPercent * 100), 100, new ProgressStyle()
            .prefix(stored(mana, manaCapacity, manaPercent)).numberFormat(NumberFormat.NONE)
            .filledColor(0xCC63B8FF).alternateFilledColor(0xCC00BFFF).borderColor(0xCC4F94CD)
            .backgroundColor(0xFF000000).width(120));
        var illumRow = box(tooltip).horizontal(new LayoutStyle().alignment(Alignment.CENTER));
        illumRow.text(tooltip.localize("top.illum_pool.illum.stored"));
        illumRow.progress(Math.round(illumPercent * 100), 100, new ProgressStyle()
            .prefix(stored(illum, illumCapacity, illumPercent)).numberFormat(NumberFormat.NONE)
            .filledColor(0xCCFFFF00).alternateFilledColor(0xCCFFD700).borderColor(0xCCEEC900)
            .backgroundColor(0xFF000000).width(80));

        var details = box(tooltip);
        var left = details.vertical(new LayoutStyle().spacing(0));
        var middle = details.vertical(new LayoutStyle().spacing(0));
        var right = details.vertical(new LayoutStyle().spacing(0));
        left.text("§e" + tooltip.localize("novaeng.illum_pool.thread.name.illum") + "：");
        middle.text(tooltip.localize(switch (data.getString("Mode")) {
            case "alchemyCatalyst" -> "top.illum_pool.mode.a";
            case "conjurationCatalyst" -> "top.illum_pool.mode.b";
            case "dimensionCatalyst" -> "top.illum_pool.mode.c";
            case "starlightCatalyst" -> "top.illum_pool.mode.d";
            case "normal" -> "top.illum_pool.mode.e";
            default -> "top.illum_pool.mode.null";
        }));
        right.text("");

        int size = data.getInteger("Size");
        int purity = data.getInteger("Purity");
        int polishing = data.getInteger("Polishing");
        float sizeRatio = Math.clamp(size / 700F, .2F, 1F);
        float purityRatio = Math.clamp(purity / 80F, .5F, 1F);
        float polishingRatio = Math.clamp(polishing / 35F, .75F, 1F);
        int maximum = 256;
        left.text(tooltip.localize("top.illum_pool.crystal.size"));
        middle.text(Integer.toString(size));
        right.text(TextFormatting.DARK_GREEN + format(" (%s x %.1f%% = %s)",
            maximum, sizeRatio * 100, maximum = Math.round(maximum * sizeRatio)));

        left.text(tooltip.localize("top.illum_pool.crystal.purity"));
        middle.text(Integer.toString(purity));
        right.text(TextFormatting.DARK_GREEN + format(" (%s x %.1f%% = %s)",
            maximum, purityRatio * 100, maximum = Math.round(maximum * purityRatio))
            + ' ' + TextFormatting.DARK_AQUA + format("(-%.1f%%)", purity * .6F));

        left.text(tooltip.localize("top.illum_pool.crystal.polishing"));
        middle.text(Integer.toString(polishing));
        right.text(TextFormatting.DARK_GREEN + format(" (%s x %.1f%% = %s)",
            maximum, polishingRatio * 100, Math.round(maximum * polishingRatio))
            + ' ' + TextFormatting.DARK_AQUA + format("(-%.1f%%)", polishing * .9F));

        int parallelism = data.getInteger("Parallelism");
        left.text(tooltip.localize("top.max_parallelism"));
        middle.text(Integer.toString(parallelism));
        right.text(TextFormatting.DARK_GREEN + format(" (%.1f%%)", parallelism / 256F * 100));
        float manaRatio = data.getFloat("ManaRatio");
        left.text(tooltip.localize("top.illum_pool.mana.multiple"));
        middle.text(format("%.1f%%", manaRatio * 100));
        right.text(TextFormatting.DARK_AQUA + (illum > 0
            ? format(" (200%% - %.1f%%)", (2 - manaRatio / .75F) * 100) + "§e x 0.75"
            : format(" (200%% - %.1f%%)", (2 - manaRatio) * 100)));
    }

    private static TooltipBuilder box(TooltipBuilder tooltip) {
        return tooltip.horizontal(new LayoutStyle().borderColor(0x801E90FF));
    }

    private static String stored(int amount, int maximum, float fraction) {
        return NovaEngUtils.formatNumber(amount) + " / " + NovaEngUtils.formatNumber(maximum)
            + " (" + NovaEngUtils.formatFloat(fraction * 100, 2) + "%)";
    }

    private static String format(String pattern, Object... arguments) {
        return String.format(Locale.ROOT, pattern, arguments);
    }
}
