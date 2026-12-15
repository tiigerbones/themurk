package com.enchantedwisp.murk.config;

import com.enchantedwisp.murk.TheMurk;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Reads and writes the config classes as commented JSON5 (config/murk.json5, config/murk-client.json5).
 * Works the same on every loader, so the mod no longer needs Cloth Config.
 *
 * <p>Every public, non-static field is one entry. Reading is lenient: comments, unquoted keys and the files
 * Cloth's AutoConfig wrote before are all accepted. Unknown keys are ignored and missing ones keep their
 * default, and the file is rewritten afterwards so new options show up with their comments.
 */
public final class ConfigIO {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    // Older local murk.json5 files held the HUD preferences. Capture them before the
    // normal rewrite, then let existing murk-client.json5 values take precedence.
    private static final JsonObject legacyVisuals = new JsonObject();

    private ConfigIO() {}

    private static void rememberVisual(JsonObject local, String oldKey, String key) {
        if (local.has(oldKey)) legacyVisuals.add(key, local.get(oldKey));
    }

    public static <T> T load(Path file, Class<T> type, Supplier<T> defaults) {
        T config = defaults.get();
        if (type == MurkClientConfig.class) apply(legacyVisuals, config);
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonElement root = JsonParser.parseReader(reader);
                if (root.isJsonObject()) {
                    JsonObject local = root.getAsJsonObject();
                    if (type == MurkConfig.class) {
                        rememberVisual(local, "general_enableWarningText", "enableWarningText");
                        rememberVisual(local, "general_enableGraspText", "enableGraspText");
                        rememberVisual(local, "general_warningTextCooldown", "warningTextCooldown");
                        rememberVisual(local, "effect_showGraspIcon", "showGraspIcon");
                    }
                    apply(local, config);
                } else {
                    TheMurk.LOGGER.warn("{} is not a JSON object, leaving it untouched", file.getFileName());
                    return config;
                }
            } catch (Exception e) {
                TheMurk.LOGGER.error("Failed to read {}, using defaults", file.getFileName(), e);
                return defaults.get();
            }
        }
        save(file, config);
        return config;
    }

    public static String toJson(Object config) {
        return GSON.toJson(config);
    }

    public static <T> T fromJson(String json, Supplier<T> defaults) {
        T config = defaults.get();
        apply(JsonParser.parseString(json).getAsJsonObject(), config);
        return config;
    }

    // The editor also owns its dimension and biome lists.
    public static <T> T copy(T config, Supplier<T> defaults) {
        return fromJson(toJson(config), defaults);
    }

    public static boolean save(Path file, Object config) {
        StringBuilder out = new StringBuilder("{\n");
        Field[] fields = entries(config.getClass());
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            Comment comment = field.getAnnotation(Comment.class);
            if (comment != null) {
                out.append("\t/* ").append(comment.value().replace("*/", "* /")).append(" */\n");
            }
            String value;
            try {
                value = GSON.toJson(field.get(config), field.getGenericType());
            } catch (IllegalAccessException e) {
                continue;
            }
            out.append('\t').append(GSON.toJson(field.getName())).append(": ")
                    .append(value.replace("\n", "\n\t"));
            out.append(i < fields.length - 1 ? ",\n" : "\n");
        }
        out.append("}\n");

        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                writer.write(out.toString());
            }
            return true;
        } catch (IOException e) {
            TheMurk.LOGGER.error("Failed to save {}", file.getFileName(), e);
            return false;
        }
    }

    private static void apply(JsonObject json, Object config) {
        for (Field field : entries(config.getClass())) {
            JsonElement element = json.get(field.getName());
            if (element == null || element.isJsonNull()) {
                continue;
            }
            try {
                Object value = GSON.fromJson(element, field.getGenericType());
                if (value != null) {
                    field.set(config, value);
                }
            } catch (Exception e) {
                TheMurk.LOGGER.warn("Ignoring config value {}: {}", field.getName(), e.getMessage());
            }
        }
    }

    private static Field[] entries(Class<?> type) {
        return java.util.Arrays.stream(type.getFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers()))
                .toArray(Field[]::new);
    }
}
