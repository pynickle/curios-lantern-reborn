package com.euphony.curioslantern.mixin.client;

import com.euphony.curioslantern.client.LanternHipRenderLayer;
import com.euphony.curioslantern.client.LanternHipRenderer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<AvatarlikeEntity extends Avatar & ClientAvatarEntity>
        extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    @Unique
    private BlockModelResolver curiosLantern$blockModelResolver;

    protected AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void curiosLantern$onInit(EntityRendererProvider.Context context, boolean slimSteve, CallbackInfo ci) {
        this.curiosLantern$blockModelResolver = context.getBlockModelResolver();
        this.addLayer(new LanternHipRenderLayer(this));
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void curiosLantern$extractRenderState(
            AvatarlikeEntity entity,
            AvatarRenderState state,
            float partialTicks,
            CallbackInfo ci
    ) {
        LanternHipRenderer.extractRenderState(
                entity,
                entity.avatarState(),
                state,
                partialTicks,
                this.curiosLantern$blockModelResolver,
                this.itemModelResolver
        );
    }
}
