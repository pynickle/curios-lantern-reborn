package com.euphony.curioslantern.client;

import com.euphony.curioslantern.model.HipSide;
import com.euphony.curioslantern.model.SizeTier;

import java.util.ArrayList;
import java.util.List;

public final class HipMountLayout {
    public static final int MAX_RENDERED_LANTERNS = 2;
    public static final double BASE_Z_OFFSET = 0.133;

    private HipMountLayout() {
    }

    public record HipMountTransform(double x, double y, double z, float scale) {
    }

    public record HipMount(HipSide side, SizeTier tier, HipMountTransform transform) {
    }

    public static HipMountTransform computeTransform(SizeTier tier, HipSide side, boolean crouching) {
        double x = side.xOffset();
        double y = tier.yOffset() + (crouching ? tier.crouchYOffset() : 0.0);
        double z = BASE_Z_OFFSET + (crouching ? tier.crouchZOffset() : 0.0);
        return new HipMountTransform(x, y, z, tier.scale());
    }

    public static List<HipMount> computeMounts(List<SizeTier> equippedTiers, HipSide primarySide, boolean crouching) {
        if (equippedTiers == null || equippedTiers.isEmpty()) {
            return List.of();
        }
        HipSide primary = primarySide == null ? HipSide.RIGHT : primarySide;
        int count = Math.min(equippedTiers.size(), MAX_RENDERED_LANTERNS);
        List<HipMount> mounts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            SizeTier tier = equippedTiers.get(i);
            HipSide side = (i == 0) ? primary : primary.opposite();
            mounts.add(new HipMount(side, tier, computeTransform(tier, side, crouching)));
        }
        return List.copyOf(mounts);
    }
}
