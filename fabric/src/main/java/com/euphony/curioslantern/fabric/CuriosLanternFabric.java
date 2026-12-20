package com.euphony.curioslantern.fabric;

import com.euphony.curioslantern.CuriosLantern;
import net.fabricmc.api.ModInitializer;

public final class CuriosLanternFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CuriosLantern.init();
    }
}
