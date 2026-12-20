package com.euphony.curioslantern.client;

import com.euphony.curioslantern.CuriosLantern;
import com.euphony.curioslantern.config.CuriosLanternConfig;
import com.euphony.curioslantern.model.SizeTier;
import com.euphony.curioslantern.model.SizeTierResolver;
import com.euphony.curioslantern.platform.Platform;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class LanternHipRenderer {
    private LanternHipRenderer() {
    }

    public static void renderEquippedLanterns(
            LivingEntity entity,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            float partialTicks
    ) {
        CuriosLanternConfig config = CuriosLantern.config();
        if (entity.isInvisible() && config.hideWhenInvisible()) {
            return;
        }

        List<ItemStack> beltItems = Platform.getVisibleBeltItems(entity);
        if (beltItems.isEmpty()) {
            return;
        }

        List<ItemStack> wearableStacks = new ArrayList<>(HipMountLayout.MAX_RENDERED_LANTERNS);
        List<SizeTier> wearableTiers = new ArrayList<>(HipMountLayout.MAX_RENDERED_LANTERNS);
        for (ItemStack stack : beltItems) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            Optional<SizeTier> tier = SizeTierResolver.resolve(stack);
            if (tier.isPresent()) {
                wearableStacks.add(stack);
                wearableTiers.add(tier.get());
                if (wearableStacks.size() >= HipMountLayout.MAX_RENDERED_LANTERNS) {
                    break;
                }
            }
        }

        if (wearableStacks.isEmpty()) {
            return;
        }

        List<HipMountLayout.HipMount> mounts = HipMountLayout.computeMounts(
                wearableTiers,
                config.hipSide(),
                entity.isCrouching()
        );

        float bodyYawDeg = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        PendulumSwingMath.SwingAngles swing = PendulumSwingMath.compute(
                config.lanternSwing(),
                entity.xo - entity.getX(),
                entity.yo - entity.getY(),
                entity.zo - entity.getZ(),
                bodyYawDeg
        );

        Minecraft minecraft = Minecraft.getInstance();
        ItemRenderer itemRenderer = minecraft.getItemRenderer();
        BlockRenderDispatcher blockRenderer = minecraft.getBlockRenderer();

        for (int i = 0; i < mounts.size(); i++) {
            ItemStack stack = wearableStacks.get(i);
            HipMountLayout.HipMountTransform transform = mounts.get(i).transform();
            renderSingleLantern(
                    entity,
                    stack,
                    transform,
                    swing,
                    config.lanternSwing(),
                    poseStack,
                    bufferSource,
                    packedLight,
                    itemRenderer,
                    blockRenderer
            );
        }
    }

    private static void renderSingleLantern(
            LivingEntity entity,
            ItemStack stack,
            HipMountLayout.HipMountTransform transform,
            PendulumSwingMath.SwingAngles swing,
            boolean swingEnabled,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            ItemRenderer itemRenderer,
            BlockRenderDispatcher blockRenderer
    ) {
        poseStack.pushPose();
        poseStack.translate(transform.x(), transform.y(), transform.z());
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0f));
        if (swingEnabled) {
            poseStack.mulPose(Axis.XP.rotationDegrees(swing.pitchXDeg()));
            poseStack.mulPose(Axis.ZP.rotationDegrees(swing.rollZDeg()));
        }
        poseStack.scale(transform.scale(), transform.scale(), transform.scale());

        Block block = Block.byItem(stack.getItem());
        if (block != Blocks.AIR) {
            BlockState state = block.defaultBlockState();
            if (state.hasProperty(LanternBlock.HANGING)) {
                state = state.setValue(LanternBlock.HANGING, true);
            }
            BakedModel lanternModel = blockRenderer.getBlockModel(state);
            itemRenderer.render(
                    stack,
                    ItemDisplayContext.HEAD,
                    false,
                    poseStack,
                    bufferSource,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    lanternModel
            );
        } else {
            itemRenderer.renderStatic(
                    entity,
                    stack,
                    ItemDisplayContext.HEAD,
                    false,
                    poseStack,
                    bufferSource,
                    entity.level(),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    entity.getId()
            );
        }

        poseStack.popPose();
    }
}
