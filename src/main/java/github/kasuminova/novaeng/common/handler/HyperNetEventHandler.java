package github.kasuminova.novaeng.common.handler;

import github.kasuminova.mmce.common.util.concurrent.Action;
import github.kasuminova.mmce.common.util.concurrent.Queues;
import github.kasuminova.novaeng.NovaEngineeringCore;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.Queue;

@SuppressWarnings("MethodMayBeStatic")
public class HyperNetEventHandler {
    public static final HyperNetEventHandler INSTANCE = new HyperNetEventHandler();

    private static final Queue<Action> TICK_START_ACTIONS = Queues.createConcurrentQueue();
    private static final Queue<Action> TICK_END_ACTIONS = Queues.createConcurrentQueue();

    private HyperNetEventHandler() {

    }

    public static void addTickStartAction(final Action action) {
        TICK_START_ACTIONS.offer(action);
    }

    public static void addTickEndAction(final Action action) {
        TICK_END_ACTIONS.offer(action);
    }

    @SubscribeEvent
    public void onServerTick(final TickEvent.ServerTickEvent event) {
        if (event.side.isClient() || event.phase != TickEvent.Phase.START) {
            return;
        }

        Action action;
        while ((action = TICK_START_ACTIONS.poll()) != null) {
            try {
                action.doAction();
            } catch (Exception e) {
                NovaEngineeringCore.log.warn("HyperNet operation failed", e);
            }
        }
    }

    // MMCE waits for its asynchronous machine tasks at LOW priority.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerTickEnd(final TickEvent.ServerTickEvent event) {
        if (event.side.isClient() || event.phase != TickEvent.Phase.END) {
            return;
        }

        Action action;
        while ((action = TICK_END_ACTIONS.poll()) != null) {
            try {
                action.doAction();
            } catch (Exception e) {
                NovaEngineeringCore.log.warn("HyperNet operation failed", e);
            }
        }
    }

}
