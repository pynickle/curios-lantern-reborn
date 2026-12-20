package com.euphony.curioslantern.config;

import com.euphony.curioslantern.CuriosLantern;
import com.euphony.curioslantern.model.HipSide;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public record CuriosLanternConfig(
        boolean lanternSwing,
        HipSide hipSide,
        boolean hideWhenInvisible
) {
    private static final Logger LOGGER = LoggerFactory.getLogger(CuriosLantern.MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final CuriosLanternConfig DEFAULTS = new CuriosLanternConfig(
            true,
            HipSide.RIGHT,
            true
    );

    public CuriosLanternConfig {
        hipSide = hipSide == null ? HipSide.RIGHT : hipSide;
    }

    public static CuriosLanternConfig defaults() {
        return DEFAULTS;
    }

    public static CuriosLanternConfig fromJson(String json) {
        if (json == null || json.isBlank()) {
            return DEFAULTS;
        }
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                return DEFAULTS;
            }
            JsonObject obj = parsed.getAsJsonObject();
            boolean lanternSwing = readBoolean(obj, "lanternSwing", DEFAULTS.lanternSwing);
            HipSide hipSide = readHipSide(obj, "hipSide", DEFAULTS.hipSide);
            boolean hideWhenInvisible = readBoolean(obj, "hideWhenInvisible", DEFAULTS.hideWhenInvisible);
            return new CuriosLanternConfig(lanternSwing, hipSide, hideWhenInvisible);
        } catch (JsonSyntaxException e) {
            LOGGER.warn("Failed to parse Curios Lantern config JSON; falling back to defaults.", e);
            return DEFAULTS;
        }
    }

    public String toJson() {
        return GSON.toJson(this) + "\n";
    }

    public static CuriosLanternConfig loadOrCreate(Path file) {
        if (!Files.exists(file)) {
            writeAtomic(file, DEFAULTS.toJson());
            return DEFAULTS;
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            return fromJson(content);
        } catch (IOException e) {
            LOGGER.warn("Failed to read Curios Lantern config at {}; falling back to defaults.", file, e);
            return DEFAULTS;
        }
    }

    private static void writeAtomic(Path file, String content) {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write default Curios Lantern config to {}.", file, e);
            try {
                Files.deleteIfExists(temp);
            } catch (IOException cleanupError) {
                LOGGER.debug("Failed to clean up temporary config file {}.", temp, cleanupError);
            }
        }
    }

    private static boolean readBoolean(JsonObject obj, String key, boolean fallback) {
        JsonElement el = obj.get(key);
        if (el instanceof JsonPrimitive primitive && primitive.isBoolean()) {
            return primitive.getAsBoolean();
        }
        return fallback;
    }

    private static HipSide readHipSide(JsonObject obj, String key, HipSide fallback) {
        JsonElement el = obj.get(key);
        if (el instanceof JsonPrimitive primitive && primitive.isString()) {
            return HipSide.fromName(primitive.getAsString(), fallback);
        }
        return fallback;
    }
}
