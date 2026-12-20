package com.euphony.curioslantern.neoforge.client;

import com.euphony.curioslantern.CuriosLantern;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = CuriosLantern.MOD_ID, dist = Dist.CLIENT)
public final class CuriosLanternNeoForgeClient {
    public CuriosLanternNeoForgeClient() {
        CuriosLantern.config();
    }
}
