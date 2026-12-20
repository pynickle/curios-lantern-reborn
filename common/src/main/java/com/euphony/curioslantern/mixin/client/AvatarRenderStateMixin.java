package com.euphony.curioslantern.mixin.client;

import com.euphony.curioslantern.client.HipLanternRenderState;
import com.euphony.curioslantern.client.HipLanternRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements HipLanternRenderStateAccessor {
    @Unique
    private HipLanternRenderState curiosLantern$hipLanternState;

    @Override
    public HipLanternRenderState curiosLantern$getHipLanternStateOrNull() {
        return this.curiosLantern$hipLanternState;
    }

    @Override
    public HipLanternRenderState curiosLantern$getOrCreateHipLanternState() {
        if (this.curiosLantern$hipLanternState == null) {
            this.curiosLantern$hipLanternState = new HipLanternRenderState();
        }
        return this.curiosLantern$hipLanternState;
    }
}
