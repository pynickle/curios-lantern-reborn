package com.euphony.curioslantern.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TagResourceIntegrityTest {
    private static final Pattern RESOURCE_PATTERN = Pattern.compile("^#?[a-z0-9_.-]+:[a-z0-9_./-]+$");
    private static final List<String> TIER_TAG_PATHS = List.of(
            "data/curios_lantern/tags/item/lanterns.json",
            "data/curios_lantern/tags/item/medium_lanterns.json",
            "data/curios_lantern/tags/item/large_lanterns.json"
    );
    private static final Set<String> UNSUPPORTED_MOD_NAMESPACES = Set.of(
            "skinnedlanterns", // legacy Forge namespace; 26.4 Fabric release uses skinned_lanterns
            "suppsquared",
            "supplementaries",
            "chipped",
            "quark",
            "twigs",
            "hardcore_torches",
            "cyclic",
            "mcwlights",
            "fetzisasiandeco"
    );
    private static final Set<String> REMOVED_MOD_IDS = Set.of(
            "betterend:bulb_lantern",
            "#additionallanterns:normal_lanterns"
    );

    @Test
    void commonSizeTierTagsAreValidUniqueAndContainOnlyVerifiedIds() throws Exception {
        Set<String> seenAcrossAllTiers = new HashSet<>();
        List<String> standardIds = new ArrayList<>();

        for (String path : TIER_TAG_PATHS) {
            JsonObject root = parseClasspathJson(path);
            assertTrue(root.has("values") && root.get("values").isJsonArray(),
                    () -> path + " must define a values array");
            JsonArray values = root.getAsJsonArray("values");
            Set<String> seenInFile = new HashSet<>();

            for (JsonElement element : values) {
                String id;
                boolean optional;
                if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                    id = element.getAsString();
                    optional = false;
                } else if (element.isJsonObject()) {
                    JsonObject obj = element.getAsJsonObject();
                    assertTrue(obj.has("id") && obj.get("id").isJsonPrimitive(),
                            () -> path + " object entry missing string id: " + obj);
                    id = obj.get("id").getAsString();
                    optional = obj.has("required") && !obj.get("required").getAsBoolean();
                } else {
                    throw new AssertionError("Unsupported tag entry in " + path + ": " + element);
                }

                assertTrue(RESOURCE_PATTERN.matcher(id).matches(),
                        () -> "Invalid resource ID in " + path + ": " + id);
                assertFalse(REMOVED_MOD_IDS.contains(id),
                        () -> "Removed mod ID found in " + path + ": " + id);

                String rawId = id.startsWith("#") ? id.substring(1) : id;
                String namespace = rawId.substring(0, rawId.indexOf(':'));
                assertFalse(UNSUPPORTED_MOD_NAMESPACES.contains(namespace),
                        () -> "Unsupported mod namespace found in " + path + ": " + id);

                assertTrue(seenInFile.add(id),
                        () -> "Duplicate entry in " + path + ": " + id);
                assertTrue(seenAcrossAllTiers.add(id),
                        () -> "Duplicate entry across size tier tags: " + id);

                if (!rawId.startsWith("minecraft:")) {
                    assertTrue(optional,
                            () -> "Modded tag entry must be optional (required=false) in " + path + ": " + id);
                }
                if (path.endsWith("/lanterns.json")) {
                    standardIds.add(id);
                }
            }
        }

        assertTrue(standardIds.contains("#minecraft:lanterns"),
                "lanterns.json must contain #minecraft:lanterns to cover vanilla lanterns and copper lantern variants");
    }

    @Test
    void loaderBeltTagsAndSlotActivationsReferenceAllSizeTierTags() throws Exception {
        Path repoRoot = findRepoRoot();

        JsonObject fabricEntities = parseFileJson(repoRoot.resolve("fabric/src/main/resources/data/trinkets/entities/curios_lantern.json"));
        assertTrue(containsString(fabricEntities.getAsJsonArray("entities"), "player"));
        assertTrue(containsString(fabricEntities.getAsJsonArray("slots"), "legs/belt"));

        JsonObject fabricBeltTag = parseFileJson(repoRoot.resolve("fabric/src/main/resources/data/trinkets/tags/item/legs/belt.json"));
        assertReferencesAllTiers(fabricBeltTag.getAsJsonArray("values"));

        JsonObject neoEntities = parseFileJson(repoRoot.resolve("neoforge/src/main/resources/data/curios_lantern/curios/entities/curios_lantern.json"));
        assertTrue(containsString(neoEntities.getAsJsonArray("entities"), "minecraft:player"));
        assertTrue(containsString(neoEntities.getAsJsonArray("slots"), "belt"));

        JsonObject neoBeltTag = parseFileJson(repoRoot.resolve("neoforge/src/main/resources/data/curios/tags/item/belt.json"));
        assertReferencesAllTiers(neoBeltTag.getAsJsonArray("values"));
    }

    @Test
    void localizationFilesStayInSync() throws Exception {
        JsonObject enUs = parseClasspathJson("assets/curios_lantern/lang/en_us.json");
        JsonObject zhCn = parseClasspathJson("assets/curios_lantern/lang/zh_cn.json");

        assertFalse(enUs.keySet().isEmpty(), "en_us.json must not be empty");
        assertEquals(enUs.keySet(), zhCn.keySet(), "en_us.json and zh_cn.json keys must match");
    }

    @Test
    void mixinConfigTargetsClientOnlyRenderMixins() throws Exception {
        JsonObject mixinConfig = parseClasspathJson("curios_lantern.mixins.json");
        assertEquals("JAVA_25", mixinConfig.get("compatibilityLevel").getAsString());
        assertEquals(0, mixinConfig.getAsJsonArray("mixins").size(),
                "Server/common mixins array must stay empty so renderer mixins stay client-only");
        JsonArray clientMixins = mixinConfig.getAsJsonArray("client");
        assertTrue(containsString(clientMixins, "client.AvatarRenderStateMixin"));
        assertTrue(containsString(clientMixins, "client.AvatarRendererMixin"));

        Path repoRoot = findRepoRoot();
        JsonObject fabricMixinConfig = parseFileJson(
                repoRoot.resolve("fabric/src/main/resources/curios_lantern.fabric.mixins.json"));
        assertEquals("JAVA_25", fabricMixinConfig.get("compatibilityLevel").getAsString());
        assertEquals(0, fabricMixinConfig.getAsJsonArray("mixins").size(),
                "Fabric server/common mixins array must stay empty so renderer mixins stay client-only");
        assertTrue(containsString(fabricMixinConfig.getAsJsonArray("client"), "client.TrinketRenderLayerMixin"));
    }

    private static void assertReferencesAllTiers(JsonArray values) {
        assertNotNull(values);
        assertTrue(containsString(values, "#curios_lantern:lanterns"));
        assertTrue(containsString(values, "#curios_lantern:medium_lanterns"));
        assertTrue(containsString(values, "#curios_lantern:large_lanterns"));
    }

    private static boolean containsString(JsonArray array, String expected) {
        if (array == null) {
            return false;
        }
        for (JsonElement el : array) {
            if (el.isJsonPrimitive() && expected.equals(el.getAsString())) {
                return true;
            }
        }
        return false;
    }

    private static JsonObject parseClasspathJson(String resourcePath) throws IOException {
        try (InputStream stream = TagResourceIntegrityTest.class.getClassLoader().getResourceAsStream(resourcePath)) {
            assertNotNull(stream, () -> "Missing classpath resource: " + resourcePath);
            String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return JsonParser.parseString(text).getAsJsonObject();
        }
    }

    private static JsonObject parseFileJson(Path path) throws IOException {
        assertTrue(Files.exists(path), () -> "Missing file: " + path);
        return JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Path findRepoRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.exists(current.resolve("settings.gradle"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root containing settings.gradle");
    }
}
