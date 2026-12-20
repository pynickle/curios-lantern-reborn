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
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

    private record EquippedLantern(ItemStack stack, SizeTier tier) {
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

        List<EquippedLantern> equipped = new ArrayList<>(HipMountLayout.MAX_RENDERED_LANTERNS);
        for (ItemStack stack : beltItems) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            Optional<SizeTier> tier = SizeTierResolver.resolve(stack);
            if (tier.isPresent()) {
                equipped.add(new EquippedLantern(stack, tier.get()));
                if (equipped.size() >= HipMountLayout.MAX_RENDERED_LANTERNS) {
                    break;
                }
            }
        }

        if (equipped.isEmpty()) {
            return;
        }

        List<SizeTier> tiers = equipped.stream().map(EquippedLantern::tier).toList();
        List<HipMountLayout.HipMount> mounts = HipMountLayout.computeMounts(
                tiers,
                config.hipSide(),
                entity.isCrouching()
        );

        PendulumSwingMath.SwingAngles swing = computeSwing(entity, partialTicks, config.lanternSwing());

        Minecraft minecraft = Minecraft.getInstance();
        ItemRenderer itemRenderer = minecraft.getItemRenderer();
        BlockRenderDispatcher blockRenderer = minecraft.getBlockRenderer();

        for (int i = 0; i < mounts.size(); i++) {
            renderSingleLantern(
                    entity,
                    equipped.get(i).stack(),
                    mounts.get(i).transform(),
                    swing,
                    poseStack,
                    bufferSource,
                    packedLight,
                    itemRenderer,
                    blockRenderer
            );
        }
    }

    private static PendulumSwingMath.SwingAngles computeSwing(
            LivingEntity entity,
            float partialTicks,
            boolean swingEnabled
    ) {
        if (!swingEnabled) {
            return PendulumSwingMath.SwingAngles.ZERO;
        }

        double dx;
        double dy;
        double dz;
        if (entity instanceof Player player) {
            dx = Mth.lerp(partialTicks, player.xCloakO, player.xCloak)
                    - Mth.lerp(partialTicks, player.xo, player.getX());
            dy = Mth.lerp(partialTicks, player.yCloakO, player.yCloak)
                    - Mth.lerp(partialTicks, player.yo, player.getY());
            dz = Mth.lerp(partialTicks, player.zCloakO, player.zCloak)
                    - Mth.lerp(partialTicks, player.zo, player.getZ());
        } else {
            dx = entity.xo - entity.getX();
            dy = entity.yo - entity.getY();
            dz = entity.zo - entity.getZ();
        }

        float bodyYawDeg = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        return PendulumSwingMath.compute(true, dx, dy, dz, bodyYawDeg);
    }

    private static void renderSingleLantern(
            LivingEntity entity,
            ItemStack stack,
            HipMountLayout.HipMountTransform transform,
            PendulumSwingMath.SwingAngles swing,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            ItemRenderer itemRenderer,
            BlockRenderDispatcher blockRenderer
    ) {
        poseStack.pushPose();
        poseStack.translate(transform.x(), transform.y(), transform.z());
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0f));
        if (swing.pitchXDeg() != 0.0f) {
            poseStack.mulPose(Axis.XP.rotationDegrees(swing.pitchXDeg()));
        }
        if (swing.rollZDeg() != 0.0f) {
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
            if (lanternModel instanceof MultiPartBakedModel) {
                poseStack.translate(-0.5f, -0.5f, -0.5f);
                blockRenderer.renderSingleBlock(
                        state,
                        poseStack,
                        bufferSource,
                        packedLight,
                        OverlayTexture.NO_OVERLAY
                );
            } else {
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
            }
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
