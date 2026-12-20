package com.euphony.curioslantern.client;

import com.euphony.curioslantern.CuriosLantern;
import com.euphony.curioslantern.config.CuriosLanternConfig;
import com.euphony.curioslantern.model.SizeTier;
import com.euphony.curioslantern.model.SizeTierResolver;
import com.euphony.curioslantern.platform.Platform;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class LanternHipRenderer {
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    private LanternHipRenderer() {
    }

    private record EquippedLantern(ItemStack stack, SizeTier tier) {
    }

    public static void extractRenderState(
            Avatar entity,
            ClientAvatarState clientAvatarState,
            AvatarRenderState renderState,
            float partialTicks,
            BlockModelResolver blockModelResolver,
            ItemModelResolver itemModelResolver
    ) {
        HipLanternRenderStateAccessor accessor = (HipLanternRenderStateAccessor) renderState;
        HipLanternRenderState existingState = accessor.curiosLantern$getHipLanternStateOrNull();
        if (existingState != null) {
            existingState.clear();
        }

        CuriosLanternConfig config = CuriosLantern.config();
        if (renderState.isInvisible && config.hideWhenInvisible()) {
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
                renderState.isCrouching
        );

        HipLanternRenderState hipState = accessor.curiosLantern$getOrCreateHipLanternState();
        hipState.setSwing(computeSwing(entity, clientAvatarState, partialTicks, config.lanternSwing()));

        int activeCount = 0;
        for (int i = 0; i < mounts.size(); i++) {
            ItemStack stack = equipped.get(i).stack();
            HipLanternRenderState.SlotState slot = hipState.getOrCreateSlot(activeCount);
            slot.clear();
            slot.setTransform(mounts.get(i).transform());

            Block block = Block.byItem(stack.getItem());
            if (block != Blocks.AIR) {
                BlockState blockState = block.defaultBlockState();
                if (blockState.hasProperty(LanternBlock.HANGING)) {
                    blockState = blockState.setValue(LanternBlock.HANGING, true);
                }
                if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                    BlockModelRenderState blockModelState = slot.getOrCreateBlockState();
                    blockModelResolver.update(blockModelState, blockState, BLOCK_DISPLAY_CONTEXT);
                    if (!blockModelState.isEmpty()) {
                        slot.setRenderAsBlock(true);
                        activeCount++;
                        continue;
                    }
                }
            }

            ItemStackRenderState itemRenderState = slot.getOrCreateItemState();
            itemModelResolver.updateForLiving(itemRenderState, stack, ItemDisplayContext.HEAD, entity);
            if (!itemRenderState.isEmpty()) {
                slot.setRenderAsBlock(false);
                activeCount++;
            } else {
                slot.clear();
            }
        }
        hipState.setActiveCount(activeCount);
    }

    public static void submitEquippedLanterns(
            AvatarRenderState renderState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords
    ) {
        if (renderState.isInvisible && CuriosLantern.config().hideWhenInvisible()) {
            return;
        }

        HipLanternRenderState hipState = ((HipLanternRenderStateAccessor) renderState).curiosLantern$getHipLanternStateOrNull();
        if (hipState == null || hipState.isEmpty()) {
            return;
        }

        PendulumSwingMath.SwingAngles swing = hipState.swing();
        for (int i = 0; i < hipState.activeCount(); i++) {
            HipLanternRenderState.SlotState slot = hipState.slotOrNull(i);
            if (slot == null) {
                continue;
            }
            HipMountLayout.HipMountTransform transform = slot.transform();
            if (transform == null) {
                continue;
            }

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

            if (slot.renderAsBlock()) {
                BlockModelRenderState blockModelState = slot.blockStateOrNull();
                if (blockModelState != null) {
                    poseStack.translate(-0.5f, -0.5f, -0.5f);
                    blockModelState.submit(
                            poseStack,
                            submitNodeCollector,
                            lightCoords,
                            OverlayTexture.NO_OVERLAY,
                            renderState.outlineColor
                    );
                }
            } else {
                ItemStackRenderState itemRenderState = slot.itemStateOrNull();
                if (itemRenderState != null) {
                    itemRenderState.submit(
                            poseStack,
                            submitNodeCollector,
                            lightCoords,
                            OverlayTexture.NO_OVERLAY,
                            renderState.outlineColor
                    );
                }
            }

            poseStack.popPose();
        }
    }

    private static PendulumSwingMath.SwingAngles computeSwing(
            Avatar entity,
            ClientAvatarState clientAvatarState,
            float partialTicks,
            boolean swingEnabled
    ) {
        if (!swingEnabled) {
            return PendulumSwingMath.SwingAngles.ZERO;
        }

        double dx;
        double dy;
        double dz;
        if (clientAvatarState != null) {
            dx = clientAvatarState.getInterpolatedCloakX(partialTicks)
                    - Mth.lerp((double) partialTicks, entity.xo, entity.getX());
            dy = clientAvatarState.getInterpolatedCloakY(partialTicks)
                    - Mth.lerp((double) partialTicks, entity.yo, entity.getY());
            dz = clientAvatarState.getInterpolatedCloakZ(partialTicks)
                    - Mth.lerp((double) partialTicks, entity.zo, entity.getZ());
        } else {
            dx = entity.xo - entity.getX();
            dy = entity.yo - entity.getY();
            dz = entity.zo - entity.getZ();
        }

        float bodyYawDeg = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        return PendulumSwingMath.compute(true, dx, dy, dz, bodyYawDeg);
    }
}
