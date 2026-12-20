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

    public static void init() {
        config();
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

    public static CuriosLanternConfig reloadConfig() {
        synchronized (CuriosLantern.class) {
            Path configFile = Platform.getConfigDirectory().resolve(CONFIG_FILE_NAME);
            CuriosLanternConfig loaded = CuriosLanternConfig.loadOrCreate(configFile);
            config = loaded;
            return loaded;
        }
    }
}
