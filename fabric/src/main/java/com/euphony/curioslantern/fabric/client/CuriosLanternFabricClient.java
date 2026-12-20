package com.euphony.curioslantern.fabric.client;

import com.euphony.curioslantern.CuriosLantern;
import com.euphony.curioslantern.client.LanternHipRenderLayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

public final class CuriosLanternFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CuriosLantern.config();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                        registrationHelper.register(new LanternHipRenderLayer<>(playerRenderer));
                    }
                }
        );
    }
}
