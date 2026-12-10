package github.kasuminova.novaeng.common.util;

import github.kasuminova.novaeng.common.tile.ecotech.EPart;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class EPartMap<P extends EPart<?>> {

    private final ObjectArrayList<P> members = new ObjectArrayList<>();
    protected final Map<Class<?>, List<P>> parts = new Reference2ObjectOpenHashMap<>();

    public void addPart(final P part) {
        members.add(part);
        parts.computeIfAbsent(part.getClass(), k -> new ObjectArrayList<>()).add(part);
        for (Class<?> clazz : ClassUtils.getAllSuperClasses(part.getClass(), EPart.class))
            parts.computeIfAbsent(clazz, k -> new ObjectArrayList<>()).add(part);
    }

    public <R extends P> List<R> getParts(final Class<R> partClass) {
        return (List<R>) parts.getOrDefault(partClass, ObjectLists.emptyList());
    }

    public void forEachPart(final Consumer<P> consumer) {
        int size = members.size();
        Object[] arrays = members.elements();
        for (int i = 0; i < size; i++) {
            consumer.accept((P) arrays[i]);
        }
    }

    public void assemble(final EPartController<P> controller) {
        int size = members.size();
        Object[] arrays = members.elements();
        for (int i = 0; i < size; i++) {
            ((P) arrays[i]).setController(controller);
            ((P) arrays[i]).onAssembled();
        }
    }

    public void disassemble() {
        int size = members.size();
        Object[] arrays = members.elements();
        for (int i = 0; i < size; i++) {
            ((P) arrays[i]).setController(null);
            ((P) arrays[i]).onDisassembled();
        }
        clear();
    }

    public void clear() {
        members.clear();
        parts.clear();
    }

}
