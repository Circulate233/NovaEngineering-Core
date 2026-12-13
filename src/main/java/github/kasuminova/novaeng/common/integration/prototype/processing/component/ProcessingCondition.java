package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_SPEED;
import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatDouble;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class ProcessingCondition {
    public static final MachineComponentCodec<ProcessingCondition> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, ProcessingCondition state) {
            var data = new NBTTagCompound();
            data.setFloat("Value", state.value);
            return data;
        }

        @Override
        public ProcessingCondition restore(MachineInstance owner, ProcessingCondition state, NBTTagCompound data) {
            state.value = data.getFloat("Value");
            return state;
        }
    };
    private final Profile profile;
    private final RequirementTransaction workingTick = new RequirementTransaction() {
        @Override
        public ProcessResult result() {
            return ProcessResult.SUCCESS;
        }

        @Override
        public void commit() {
        }

        @Override
        public void complete() {
            worked = true;
        }

        @Override
        public void rollback() {
        }
    };
    private float value;
    private double durationFactor = 1;
    private int energyFactor = 1;
    private boolean worked;
    private ProcessingCondition(Profile profile) {
        this.profile = profile;
        value = profile.initial;
    }

    public static ComponentType<MachineInstance, ProcessingCondition> component(String machine, Profile profile) {
        return new ComponentType<>(id(machine + "/process_condition"), _ -> new ProcessingCondition(profile),
            ObjectLists.emptyList());
    }

    public static void loaded(MachineLifecycleEvent.Loaded event, ComponentType<MachineInstance, ProcessingCondition> type) {
        event.machine().components().get(type).updateSpeed(event.machine());
    }

    public static void processed(RecipeTickEvent event, ComponentType<MachineInstance, ProcessingCondition> type) {
        if (event.phase() == RecipeEvent.Phase.POST) {
            event.addTransaction(event.machine().components().get(type).workingTick);
        }
    }

    public static void tick(MachineTickEvent.Post event, ComponentType<MachineInstance, ProcessingCondition> type) {
        var machine = event.machine();
        var condition = machine.components().get(type);
        float next = Math.max(condition.profile.initial, condition.value + (condition.worked
            ? condition.increase() : -condition.decrease()));
        condition.worked = false;
        if (next != condition.value) {
            condition.value = next;
            condition.updateSpeed(machine);
        }
    }

    public float value() {
        return value;
    }

    public double duration() {
        return Math.min(1500F / value, profile.maxDuration) * durationFactor;
    }

    public void gui(MachineGuiInfoEvent event) {
        boolean pressure = profile == Profile.INFUSER;
        event.addLine(new TextComponentTranslation(pressure ? "novaeng.processing.pressure" : "novaeng.processing.temperature")
            .appendText("§b " + formatDouble(value, pressure ? 3 : 1) + (pressure ? " kPa" : " K")));
        double percent = duration() * 100;
        event.addLine(new TextComponentTranslation("novaeng.processing.duration")
            .appendText((percent >= 100 ? "§c " : "§a ") + formatDouble(percent, 2) + "%"));
        if (profile != Profile.PRISM && value <= (pressure ? 8_500 : 1_500)) {
            String warning = pressure
                ? value <= 5_000 ? "novaeng.processing.pressure.critical" : "novaeng.processing.pressure.low"
                : value <= 1_000 ? "novaeng.processing.temperature.critical" : "novaeng.processing.temperature.low";
            event.addLine(new TextComponentTranslation(warning).setStyle(new Style().setColor(TextFormatting.YELLOW)));
        }
    }

    public int energyFactor() {
        return energyFactor;
    }

    public void hatch(MachineInstance machine, int tier) {
        durationFactor = switch (tier) {
            case 4 -> 0.8;
            case 5 -> 0.65;
            case 6 -> 0.5;
            case 7 -> 0.25;
            default -> 1;
        };
        energyFactor = switch (tier) {
            case 4 -> 2;
            case 5 -> 3;
            case 6 -> 4;
            case 7 -> 8;
            default -> 1;
        };
        updateSpeed(machine);
    }

    private void updateSpeed(MachineInstance machine) {
        double speed = 1 / duration();
        if (machine.attributes().value(PROCESS_SPEED, 1) != speed) machine.attributes().setBase(PROCESS_SPEED, speed);
    }

    private float increase() {
        return switch (profile) {
            case PRISM -> value >= 7500 ? 0 : value >= 4000 ? 0.5F : value >= 1500 ? 1 : 2;
            case MELTER -> value >= 10000 ? 0 : value >= 7000 ? 1.25F : value >= 3500 ? 2.5F : 5;
            case INFUSER -> value >= 14999 ? 0 : value >= 7500 ? 2.5F : value >= 5000 ? 5 : 10;
        };
    }

    private float decrease() {
        return switch (profile) {
            case PRISM -> value >= 5000 ? 1.5F : value >= 2500 ? 1 : 0.5F;
            case MELTER -> value >= 7500 ? 3 : value >= 5000 ? 1.5F : 0.5F;
            case INFUSER -> value >= 12500 ? 20 : value >= 5000 ? 12 : value >= 500 ? 5 : 0.675F;
        };
    }

    public enum Profile {
        PRISM(300, 2.5F),
        MELTER(300, 2.5F),
        INFUSER(101.325F, 5);

        final float initial;
        final float maxDuration;

        Profile(float initial, float maxDuration) {
            this.initial = initial;
            this.maxDuration = maxDuration;
        }
    }
}
