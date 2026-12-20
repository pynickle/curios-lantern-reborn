package com.euphony.curioslantern.fabric.client;

import com.euphony.curioslantern.CuriosLantern;
import net.fabricmc.api.ClientModInitializer;

public final class CuriosLanternFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CuriosLantern.config();
    }
}
