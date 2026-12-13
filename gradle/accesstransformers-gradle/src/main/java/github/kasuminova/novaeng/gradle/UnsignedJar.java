package github.kasuminova.novaeng.gradle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** Removes signatures invalidated by bytecode transformation, preserving mod manifest attributes. */
public final class UnsignedJar {
    private UnsignedJar() {
    }

    public static void strip(Path path) throws IOException {
        Path temporary = null;
        try {
            try (var input = new ZipFile(path.toFile())) {
                var manifestEntry = input.getEntry(JarFile.MANIFEST_NAME);
                Manifest manifest = null;
                boolean changed = false;
                if (manifestEntry != null) {
                    try (var stream = input.getInputStream(manifestEntry)) {
                        manifest = new Manifest(stream);
                    }
                    changed = stripAttributes(manifest.getMainAttributes());
                    var sections = manifest.getEntries().values().iterator();
                    while (sections.hasNext()) {
                        var attributes = sections.next();
                        if (stripAttributes(attributes)) {
                            changed = true;
                            if (attributes.isEmpty()) sections.remove();
                        }
                    }
                }
                if (!changed && input.stream().noneMatch(entry -> signature(entry.getName()))) return;

                temporary = Files.createTempFile(path.getParent(), "unsigned-", ".jar");
                try (var output = new ZipOutputStream(Files.newOutputStream(temporary))) {
                    var entries = input.entries();
                    while (entries.hasMoreElements()) {
                        var entry = entries.nextElement();
                        if (signature(entry.getName())) continue;
                        var copy = new ZipEntry(entry.getName());
                        copy.setTime(entry.getTime());
                        output.putNextEntry(copy);
                        if (entry.getName().equals(JarFile.MANIFEST_NAME)) {
                            manifest.write(output);
                        } else {
                            try (var stream = input.getInputStream(entry)) {
                                stream.transferTo(output);
                            }
                        }
                        output.closeEntry();
                    }
                }
            }
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            if (temporary != null) Files.deleteIfExists(temporary);
        }
    }

    private static boolean stripAttributes(Attributes attributes) {
        return attributes.keySet().removeIf(key -> {
            String name = key.toString().toUpperCase(Locale.ROOT);
            return name.equals("SIGNATURE-VERSION") || name.equals("MAGIC")
                || name.endsWith("-DIGEST") || name.contains("-DIGEST-");
        });
    }

    private static boolean signature(String name) {
        String upper = name.toUpperCase(Locale.ROOT);
        if (!upper.startsWith("META-INF/")) return false;
        String file = upper.substring("META-INF/".length());
        return file.indexOf('/') < 0 && (file.endsWith(".SF") || file.endsWith(".RSA")
            || file.endsWith(".DSA") || file.endsWith(".EC") || file.startsWith("SIG-"));
    }
}
