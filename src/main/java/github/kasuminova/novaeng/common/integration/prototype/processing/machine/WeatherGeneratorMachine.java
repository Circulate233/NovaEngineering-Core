package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.scheduler.Sync;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatNumber;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class WeatherGeneratorMachine {
    public static final String TITLE = "tile.novaeng_core.weather_generator.name";
    public static final ResourceLocation POOL_ID = id("weather_generator/recipes");
    private static final long CAPACITY = 1_000_000_000_000L;
    private static final long PASSIVE_CHARGE = 5_000_000;
    private static final long LIGHTNING_CHARGE = 20_000_000_000L;
    private static final ComponentType<MachineInstance, WeatherGeneratorMachine.Buffer> BUFFER =
        new ComponentType<>(id("weather_generator/buffer"), _ -> new Buffer(), ObjectLists.emptyList());
    private static final MachineComponentCodec<Buffer> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, Buffer buffer) {
            var tag = new NBTTagCompound();
            tag.setLong("Energy", buffer.energy);
            return tag;
        }

        @Override
        public Buffer restore(MachineInstance owner, Buffer buffer, NBTTagCompound tag) {
            buffer.energy = Math.clamp(tag.getLong("Energy"), 0, CAPACITY);
            return buffer;
        }
    };
    private static final MachineType TYPE = MachineType.builder(id("weather_generator"), () -> TITLE, id("weather_generator/structure"))
                                                       .saveRevision("weather-generator-v1").recipePool(POOL_ID).requiresNetwork(false).executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .component(BUFFER, CODEC).onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, WeatherGeneratorMachine::charge)
                                                       .onEvent(MachineGuiInfoEvent.class, event -> event.addLine(new TextComponentTranslation("novaeng.weather_generator.gui.energy",
                                                           formatNumber(buffer(event.machine()).energy()))))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(8, 8)).build();

    private WeatherGeneratorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static Buffer buffer(MachineInstance machine) {
        return machine.components().get(BUFFER);
    }

    private static void charge(MachineTickEvent.Normal event) {
        var machine = event.machine();
        var buffer = buffer(machine);
        if (!machine.canProcessRecipes()) {
            buffer.weatherDelay = 0;
            return;
        }
        if (--buffer.weatherDelay <= 0) Sync.runSync(() -> checkWeather(machine, buffer));
        buffer.energy = Math.min(CAPACITY, buffer.energy + PASSIVE_CHARGE);
    }

    private static void checkWeather(MachineInstance machine, Buffer buffer) {
        var host = machine.lifecycle().host();
        var world = host.world();
        int phase = (int) (world.getTotalWorldTime() % 20);
        buffer.weatherDelay = 20 - phase;
        if (phase != 0 || !world.isThundering()) return;
        var pos = host.identity().controllerPos();
        var random = world.rand;
        if (random.nextFloat() < 0.04F * Math.clamp(pos.getY(), 60, 120) / 60) {
            buffer.energy = Math.min(CAPACITY, buffer.energy + LIGHTNING_CHARGE);
            world.addWeatherEffect(new EntityLightningBolt(world, pos.getX() + random.nextInt(4) - 2,
                pos.getY() + 9 + random.nextInt(6), pos.getZ() + random.nextInt(4) - 2, false));
        }
    }

    public static final class Buffer {
        private long energy;
        private int weatherDelay;

        public long energy() {
            return energy;
        }

        public void discharge(long amount) {
            energy -= amount;
        }
    }
}
