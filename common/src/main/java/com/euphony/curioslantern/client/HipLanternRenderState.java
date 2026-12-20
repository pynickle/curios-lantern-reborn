package com.euphony.curioslantern.client;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public final class HipLanternRenderState {
    public static final class SlotState {
        private BlockModelRenderState blockState;
        private ItemStackRenderState itemState;
        private boolean renderAsBlock;
        private HipMountLayout.HipMountTransform transform;

        public void clear() {
            if (this.blockState != null) {
                this.blockState.clear();
            }
            if (this.itemState != null) {
                this.itemState.clear();
            }
            this.renderAsBlock = false;
            this.transform = null;
        }

        public BlockModelRenderState blockStateOrNull() {
            return this.blockState;
        }

        public BlockModelRenderState getOrCreateBlockState() {
            if (this.blockState == null) {
                this.blockState = new BlockModelRenderState();
            }
            return this.blockState;
        }

        public ItemStackRenderState itemStateOrNull() {
            return this.itemState;
        }

        public ItemStackRenderState getOrCreateItemState() {
            if (this.itemState == null) {
                this.itemState = new ItemStackRenderState();
            }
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

    public void clear() {
        for (int i = 0; i < this.activeCount; i++) {
            if (this.slots[i] != null) {
                this.slots[i].clear();
            }
        }
        this.activeCount = 0;
        this.swing = PendulumSwingMath.SwingAngles.ZERO;
    }

    public SlotState getOrCreateSlot(int index) {
        SlotState slot = this.slots[index];
        if (slot == null) {
            slot = new SlotState();
            this.slots[index] = slot;
        }
        return slot;
    }

    public SlotState slotOrNull(int index) {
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
