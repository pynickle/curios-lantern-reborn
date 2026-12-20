package com.euphony.curioslantern.config;

import com.euphony.curioslantern.model.HipSide;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CuriosLanternConfigTest {

    @Test
    void defaultsEnableSwingRightHipAndHideWhenInvisible() {
        CuriosLanternConfig defaults = CuriosLanternConfig.defaults();

        assertTrue(defaults.lanternSwing());
        assertEquals(HipSide.RIGHT, defaults.hipSide());
        assertTrue(defaults.hideWhenInvisible());
    }

    @Test
    void roundTripsCustomValuesThroughJson() {
        CuriosLanternConfig custom = new CuriosLanternConfig(false, HipSide.LEFT, false);

        CuriosLanternConfig parsed = CuriosLanternConfig.fromJson(custom.toJson());

        assertEquals(custom, parsed);
    }

    @Test
    void normalizesUnknownHipSideAndMalformedJsonToDefaults() {
        CuriosLanternConfig badSide = CuriosLanternConfig.fromJson("""
                {
                  "lanternSwing": false,
                  "hipSide": "CENTER",
                  "hideWhenInvisible": false
                }
                """);
        assertFalse(badSide.lanternSwing());
        assertEquals(HipSide.RIGHT, badSide.hipSide());
        assertFalse(badSide.hideWhenInvisible());

        CuriosLanternConfig lowercaseSide = CuriosLanternConfig.fromJson("""
                {
                  "hipSide": "left"
                }
                """);
        assertEquals(HipSide.LEFT, lowercaseSide.hipSide());
        assertTrue(lowercaseSide.lanternSwing());
        assertTrue(lowercaseSide.hideWhenInvisible());

        assertEquals(CuriosLanternConfig.defaults(), CuriosLanternConfig.fromJson("{not valid json"));
        assertEquals(CuriosLanternConfig.defaults(), CuriosLanternConfig.fromJson(""));
        assertEquals(CuriosLanternConfig.defaults(), CuriosLanternConfig.fromJson("[]"));
    }

    @Test
    void loadOrCreateWritesDefaultsAtomicallyAndReadsBackExistingFile(@TempDir Path tempDir) throws Exception {
        Path configFile = tempDir.resolve("nested/curios_lantern.json");

        CuriosLanternConfig created = CuriosLanternConfig.loadOrCreate(configFile);
        assertEquals(CuriosLanternConfig.defaults(), created);
        assertTrue(Files.exists(configFile));
        assertFalse(Files.exists(configFile.resolveSibling("curios_lantern.json.tmp")));

        Files.writeString(configFile, """
                {
                  "lanternSwing": false,
                  "hipSide": "LEFT",
                  "hideWhenInvisible": false
                }
                """, StandardCharsets.UTF_8);

        CuriosLanternConfig loaded = CuriosLanternConfig.loadOrCreate(configFile);
        assertEquals(new CuriosLanternConfig(false, HipSide.LEFT, false), loaded);
    }
}
