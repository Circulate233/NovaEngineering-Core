package github.kasuminova.novaeng.common.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParser;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.function.BiFunction;

/** Carries a translation through MMCE's string status fields without choosing a language on the server. */
public final class MachineMessage {
    private static final String PREFIX = "novaeng:message:1:";
    private static final Object[] NO_ARGUMENTS = new Object[0];

    private MachineMessage() {
    }

    public static String encode(final String key, final Object... arguments) {
        final JsonArray message = new JsonArray();
        message.add(Objects.requireNonNull(key));
        for (final Object argument : arguments) {
            if (argument == null) {
                message.add(JsonNull.INSTANCE);
                continue;
            }
            final String type = switch (argument) {
                case String ignored -> "s";
                case Character ignored -> "c";
                case Boolean ignored -> "b";
                case Byte ignored -> "B";
                case Short ignored -> "S";
                case Integer ignored -> "i";
                case Long ignored -> "l";
                case Float ignored -> "f";
                case Double ignored -> "d";
                case BigInteger ignored -> "I";
                case BigDecimal ignored -> "D";
                default -> throw new IllegalArgumentException("Unsupported message argument: " + argument.getClass().getName());
            };
            final JsonArray entry = new JsonArray();
            entry.add(type);
            entry.add(argument.toString());
            message.add(entry);
        }
        // TOP encloses status strings in {*...*}; the payload must not contain its delimiters.
        return PREFIX + Base64.getUrlEncoder().withoutPadding()
                              .encodeToString(message.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static boolean isEncoded(final String message) {
        return message != null && message.startsWith(PREFIX);
    }

    /** The supplied formatter is invoked only by the client that displays the message. */
    public static String resolve(final String message, final BiFunction<String, Object[], String> formatter) {
        return resolve(message, formatter, 0);
    }

    private static String resolve(final String message, final BiFunction<String, Object[], String> formatter, final int depth) {
        final Translation translation = depth < 16 ? decode(message) : null;
        if (translation == null) return formatter.apply(message, NO_ARGUMENTS);
        final Object[] arguments = translation.arguments;
        for (int i = 0; i < arguments.length; i++) {
            if (arguments[i] instanceof String nested && isEncoded(nested)) {
                arguments[i] = resolve(nested, formatter, depth + 1);
            }
        }
        return formatter.apply(translation.key, arguments);
    }

    private static Translation decode(final String message) {
        if (!isEncoded(message)) return null;
        try {
            final String json = new String(Base64.getUrlDecoder().decode(message.substring(PREFIX.length())), StandardCharsets.UTF_8);
            final JsonArray entries = new JsonParser().parse(json).getAsJsonArray();
            final String key = entries.get(0).getAsString();
            final Object[] arguments = new Object[entries.size() - 1];
            for (int i = 0; i < arguments.length; i++) {
                final JsonElement element = entries.get(i + 1);
                if (element.isJsonNull()) continue;
                final JsonArray entry = element.getAsJsonArray();
                final String value = entry.get(1).getAsString();
                arguments[i] = switch (entry.get(0).getAsString()) {
                    case "s" -> value;
                    case "c" -> value.charAt(0);
                    case "b" -> Boolean.valueOf(value);
                    case "B" -> Byte.valueOf(value);
                    case "S" -> Short.valueOf(value);
                    case "i" -> Integer.valueOf(value);
                    case "l" -> Long.valueOf(value);
                    case "f" -> Float.valueOf(value);
                    case "d" -> Double.valueOf(value);
                    case "I" -> new BigInteger(value);
                    case "D" -> new BigDecimal(value);
                    default -> throw new IllegalArgumentException("Unknown message argument type");
                };
            }
            return new Translation(key, arguments);
        } catch (final RuntimeException ignored) {
            // An unknown or malformed payload remains an ordinary MMCE message string.
            return null;
        }
    }

    private record Translation(String key, Object[] arguments) {
    }
}
