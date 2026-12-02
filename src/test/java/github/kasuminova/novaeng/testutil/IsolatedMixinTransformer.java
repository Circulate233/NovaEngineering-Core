package github.kasuminova.novaeng.testutil;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.launch.platform.container.ContainerHandleVirtual;
import org.spongepowered.asm.logging.LoggerAdapterDefault;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.service.IAdviceProvider;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.IClassProvider;
import org.spongepowered.asm.service.IFeatureValidator;
import org.spongepowered.asm.service.IGlobalPropertyService;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.IPropertyKey;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.service.clean.ICleanMixinService;
import org.spongepowered.asm.util.ReEntranceLock;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Runs the real dependency injectors without changing the test JVM's global Mixin service. */
public final class IsolatedMixinTransformer {
    private IsolatedMixinTransformer() {
    }

    public static byte[][] transform(final String[] targets, final String... mixins) throws Exception {
        return transformInPackage("github.kasuminova.novaeng.mixin.mmce", targets, mixins);
    }

    public static byte[][] transformInPackage(final String mixinPackage, final String[] targets,
                                              final String... mixins) throws Exception {
        return transformInPackage(mixinPackage, targets, Map.of(), mixins);
    }

    public static byte[][] transformInPackage(final String mixinPackage, final String[] targets,
                                              final Map<String, byte[]> bytecodeOverrides,
                                              final String... mixins) throws Exception {
        return transformInPackages(Object2ObjectMaps.singleton(mixinPackage, ObjectArrayList.wrap(mixins)), targets, bytecodeOverrides);
    }

    public static byte[][] transformInPackages(final Map<String, List<String>> packages, final String[] targets,
                                               final Map<String, byte[]> bytecodeOverrides) throws Exception {
        final var urls = new ObjectLinkedOpenHashSet<URL>();
        for (ClassLoader loader = IsolatedMixinTransformer.class.getClassLoader(); loader != null; loader = loader.getParent()) {
            if (loader instanceof URLClassLoader urlLoader) urls.addAll(List.of(urlLoader.getURLs()));
        }
        // Gradle uses a URLClassLoader; also support direct IDE/JUnit console execution.
        for (final String path : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) {
            urls.add(java.nio.file.Path.of(path).toUri().toURL());
        }
        try (final URLClassLoader isolated = new URLClassLoader(urls.toArray(URL[]::new), ClassLoader.getPlatformClassLoader())) {
            final Class<?> runner = Class.forName(IsolatedMixinTransformer.class.getName(), true, isolated);
            try {
                return (byte[][]) runner.getMethod("runConfigurations", Map.class, String[].class, Map.class)
                                        .invoke(null, packages, targets, bytecodeOverrides);
            } catch (final java.lang.reflect.InvocationTargetException e) {
                if (e.getCause() instanceof Exception exception) throw exception;
                throw (Error) e.getCause();
            }
        }
    }

    public static byte[][] run(final String[] targets, final String[] mixins) throws Exception {
        return run("github.kasuminova.novaeng.mixin.mmce", targets, mixins);
    }

    public static byte[][] run(final String mixinPackage, final String[] targets, final String[] mixins) throws Exception {
        return run(mixinPackage, targets, Map.of(), mixins);
    }

    public static byte[][] run(final String mixinPackage, final String[] targets,
                              final Map<String, byte[]> bytecodeOverrides, final String[] mixins) throws Exception {
        return runConfigurations(Object2ObjectMaps.singleton(mixinPackage, ObjectArrayList.wrap(mixins)), targets, bytecodeOverrides);
    }

    public static byte[][] runConfigurations(final Map<String, List<String>> packages, final String[] targets,
                                             final Map<String, byte[]> bytecodeOverrides) throws Exception {
        final ClassLoader loader = IsolatedMixinTransformer.class.getClassLoader();
        final var getInstance = MixinService.class.getDeclaredMethod("getInstance");
        getInstance.setAccessible(true);
        final Object owner = getInstance.invoke(null);
        final Map<IPropertyKey, Object> properties = new Object2ObjectOpenHashMap<>();
        final Map<String, IPropertyKey> keys = new Object2ObjectOpenHashMap<>();
        final IGlobalPropertyService propertyService = (IGlobalPropertyService) Proxy.newProxyInstance(loader,
            new Class<?>[]{IGlobalPropertyService.class}, (proxy, method, args) -> switch (method.getName()) {
                case "resolveKey" -> keys.computeIfAbsent((String) args[0], key -> new IPropertyKey() { });
                case "setProperty" -> { properties.put((IPropertyKey) args[0], args[1]); yield null; }
                case "getProperty", "getPropertyString" -> properties.getOrDefault(args[0], args.length == 2 ? args[1] : null);
                default -> throw new AssertionError(method);
            });
        final Map<String, String> configs = new Object2ObjectLinkedOpenHashMap<>();
        for (final var entry : packages.entrySet()) {
            final StringBuilder config = new StringBuilder("{\"required\":true,\"minVersion\":\"0.8.7\",\"compatibilityLevel\":\"JAVA_25\",")
                .append("\"package\":\"").append(entry.getKey()).append("\",\"mixins\":[");
            final List<String> mixins = entry.getValue();
            for (int i = 0; i < mixins.size(); i++) {
                if (i > 0) config.append(',');
                config.append('"').append(mixins.get(i)).append('"');
            }
            configs.put("nova-isolated-test-" + configs.size() + ".json",
                config.append("],\"injectors\":{\"defaultRequire\":1}}").toString());
        }
        final IClassBytecodeProvider bytecode = (IClassBytecodeProvider) Proxy.newProxyInstance(loader,
            new Class<?>[]{IClassBytecodeProvider.class}, (proxy, method, args) -> {
                try (final InputStream stream = classStream(loader, bytecodeOverrides, (String) args[0])) {
                    if (stream == null) throw new ClassNotFoundException((String) args[0]);
                    final var node = new ClassNode();
                    new ClassReader(stream).accept(node, args.length > 2 ? (int) args[2] : 0);
                    return node;
                }
            });
        final IClassProvider classes = (IClassProvider) Proxy.newProxyInstance(loader,
            new Class<?>[]{IClassProvider.class}, (proxy, method, args) -> {
                if (method.getName().equals("getClassPath")) return new URL[0];
                return Class.forName((String) args[0], args.length > 1 && (boolean) args[1], loader);
            });
        final var lock = new ReEntranceLock(1);
        final IMixinService service = (IMixinService) Proxy.newProxyInstance(loader,
            new Class<?>[]{IMixinService.class, ICleanMixinService.class}, (proxy, method, args) -> switch (method.getName()) {
                case "getName" -> "isolated-test";
                case "isValid" -> true;
                case "getInitialPhase" -> MixinEnvironment.Phase.DEFAULT;
                case "getLogger" -> new LoggerAdapterDefault((String) args[0]);
                case "getClassProvider" -> classes;
                case "getBytecodeProvider" -> bytecode;
                case "getReEntranceLock" -> lock;
                case "getPlatformAgents", "getMixinContainers" -> List.of();
                case "getPrimaryContainer" -> new ContainerHandleVirtual("isolated-test");
                case "getSideName" -> "SERVER";
                case "getFeatureValidator" -> IFeatureValidator.ALLOW_ALL;
                case "getAdviceProvider" -> IAdviceProvider.GENERIC;
                case "getResourceAsStream" -> configs.containsKey(args[0])
                    ? new ByteArrayInputStream(configs.get(args[0]).getBytes(StandardCharsets.UTF_8)) : loader.getResourceAsStream((String) args[0]);
                case "getResource" -> loader.getResource((String) args[0]);
                default -> null;
            });
        for (final var value : Map.of("service", service, "propertyService", propertyService).entrySet()) {
            final var field = MixinService.class.getDeclaredField(value.getKey());
            field.setAccessible(true);
            field.set(owner, value.getValue());
        }
        MixinBootstrap.init();
        final Class<?> transformerClass = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer");
        final var constructor = transformerClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        final Object transformer = constructor.newInstance();
        MixinExtrasBootstrap.init();
        for (final String config : configs.keySet()) Mixins.addConfiguration(config);
        final var transform = transformerClass.getMethod("transformClassBytes", String.class, String.class, byte[].class);
        final byte[][] result = new byte[targets.length][];
        for (int i = 0; i < targets.length; i++) {
            final String name = targets[i].replace('/', '.');
            try (final InputStream stream = classStream(loader, bytecodeOverrides, targets[i])) {
                if (stream == null) throw new ClassNotFoundException(name);
                result[i] = (byte[]) transform.invoke(transformer, name, name, stream.readAllBytes());
            }
        }
        return result;
    }

    private static InputStream classStream(final ClassLoader loader, final Map<String, byte[]> overrides,
                                           final String name) {
        final String internalName = name.replace('.', '/');
        final byte[] replacement = overrides.get(internalName);
        return replacement == null ? loader.getResourceAsStream(internalName + ".class")
            : new ByteArrayInputStream(replacement);
    }
}
