package com.euphony.curioslantern.mixin.client;

import com.euphony.curioslantern.client.HipLanternRenderState;
import com.euphony.curioslantern.client.HipLanternRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public final class AvatarRenderStateMixin implements HipLanternRenderStateAccessor {
    @Unique
    private final HipLanternRenderState curiosLantern$hipLanternState = new HipLanternRenderState();

    @Override
    public HipLanternRenderState curiosLantern$getHipLanternState() {
        return this.curiosLantern$hipLanternState;
    }
}
