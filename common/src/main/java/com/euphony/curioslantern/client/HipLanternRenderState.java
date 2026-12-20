package com.euphony.curioslantern.client;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public final class HipLanternRenderState {
    public static final class SlotState {
        private final BlockModelRenderState blockState = new BlockModelRenderState();
        private final ItemStackRenderState itemState = new ItemStackRenderState();
        private boolean renderAsBlock;
        private HipMountLayout.HipMountTransform transform;

        public void clear() {
            this.blockState.clear();
            this.itemState.clear();
            this.renderAsBlock = false;
            this.transform = null;
        }

        public BlockModelRenderState blockState() {
            return this.blockState;
        }

        public ItemStackRenderState itemState() {
            return this.itemState;
        }

        public boolean renderAsBlock() {
            return this.renderAsBlock;
        }

        public void setRenderAsBlock(boolean renderAsBlock) {
            this.renderAsBlock = renderAsBlock;
        }

        public HipMountLayout.HipMountTransform transform() {
            return this.transform;
        }

        public void setTransform(HipMountLayout.HipMountTransform transform) {
            this.transform = transform;
        }
    }

    private final SlotState[] slots = new SlotState[HipMountLayout.MAX_RENDERED_LANTERNS];
    private int activeCount;
    private PendulumSwingMath.SwingAngles swing = PendulumSwingMath.SwingAngles.ZERO;

    public HipLanternRenderState() {
        for (int i = 0; i < this.slots.length; i++) {
            this.slots[i] = new SlotState();
        }
    }

    public void clear() {
        for (int i = 0; i < this.activeCount; i++) {
            this.slots[i].clear();
        }
        this.activeCount = 0;
        this.swing = PendulumSwingMath.SwingAngles.ZERO;
    }

    public SlotState slot(int index) {
        return this.slots[index];
    }

    public int activeCount() {
        return this.activeCount;
    }

    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    public PendulumSwingMath.SwingAngles swing() {
        return this.swing;
    }

    public void setSwing(PendulumSwingMath.SwingAngles swing) {
        this.swing = swing == null ? PendulumSwingMath.SwingAngles.ZERO : swing;
    }

    public boolean isEmpty() {
        return this.activeCount <= 0;
    }
}
