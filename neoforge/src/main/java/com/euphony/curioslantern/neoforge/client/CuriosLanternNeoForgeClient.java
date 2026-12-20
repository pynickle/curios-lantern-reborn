package com.euphony.curioslantern.neoforge.client;

import com.euphony.curioslantern.CuriosLantern;
import com.euphony.curioslantern.client.LanternHipRenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = CuriosLantern.MOD_ID, dist = Dist.CLIENT)
public final class CuriosLanternNeoForgeClient {
    public CuriosLanternNeoForgeClient(IEventBus modEventBus) {
        CuriosLantern.config();
        modEventBus.addListener(CuriosLanternNeoForgeClient::onAddLayers);
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            var renderer = event.getSkin(skin);
            if (renderer instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new LanternHipRenderLayer<>(playerRenderer));
            }
        }
    }
}
