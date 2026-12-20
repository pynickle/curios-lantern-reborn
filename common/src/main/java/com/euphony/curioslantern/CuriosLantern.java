package com.euphony.curioslantern;

import com.euphony.curioslantern.config.CuriosLanternConfig;
import com.euphony.curioslantern.platform.Platform;

import java.nio.file.Path;

public final class CuriosLantern {
    public static final String MOD_ID = "curios_lantern";
    public static final String CONFIG_FILE_NAME = "curios_lantern.json";

    private static volatile CuriosLanternConfig config;

    private CuriosLantern() {
    }

    public static CuriosLanternConfig config() {
        CuriosLanternConfig current = config;
        if (current == null) {
            synchronized (CuriosLantern.class) {
                current = config;
                if (current == null) {
                    Path configFile = Platform.getConfigDirectory().resolve(CONFIG_FILE_NAME);
                    current = CuriosLanternConfig.loadOrCreate(configFile);
                    config = current;
                }
            }
        }
        return current;
    }
}
