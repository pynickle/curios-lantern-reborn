package com.euphony.curioslantern.client;

import com.euphony.curioslantern.model.HipSide;
import com.euphony.curioslantern.model.SizeTier;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HipMountLayoutTest {
    private static final double EPS = 1e-6;

    @Test
    void returnsEmptyLayoutWhenNoLanternsEquipped() {
        assertTrue(HipMountLayout.computeMounts(List.of(), HipSide.RIGHT, false).isEmpty());
    }

    @Test
    void mountsSingleLanternOnPrimaryHipSide() {
        List<HipMountLayout.HipMount> rightMounts = HipMountLayout.computeMounts(
                List.of(SizeTier.STANDARD), HipSide.RIGHT, false);
        assertEquals(1, rightMounts.size());
        assertEquals(HipSide.RIGHT, rightMounts.get(0).side());
        assertEquals(-0.23, rightMounts.get(0).transform().x(), EPS);
        assertEquals(0.69, rightMounts.get(0).transform().y(), EPS);
        assertEquals(0.133, rightMounts.get(0).transform().z(), EPS);
        assertEquals(0.5f, rightMounts.get(0).transform().scale(), 1e-6f);

        List<HipMountLayout.HipMount> leftMounts = HipMountLayout.computeMounts(
                List.of(SizeTier.STANDARD), HipSide.LEFT, false);
        assertEquals(1, leftMounts.size());
        assertEquals(HipSide.LEFT, leftMounts.get(0).side());
        assertEquals(0.23, leftMounts.get(0).transform().x(), EPS);
    }

    @Test
    void alternatesSecondLanternToOppositeHipAndCapsAtTwo() {
        List<HipMountLayout.HipMount> mounts = HipMountLayout.computeMounts(
                List.of(SizeTier.STANDARD, SizeTier.MEDIUM, SizeTier.LARGE),
                HipSide.RIGHT,
                false
        );

        assertEquals(2, mounts.size());
        assertEquals(HipSide.RIGHT, mounts.get(0).side());
        assertEquals(SizeTier.STANDARD, mounts.get(0).tier());
        assertEquals(-0.23, mounts.get(0).transform().x(), EPS);

        assertEquals(HipSide.LEFT, mounts.get(1).side());
        assertEquals(SizeTier.MEDIUM, mounts.get(1).tier());
        assertEquals(0.23, mounts.get(1).transform().x(), EPS);
        assertEquals(0.78, mounts.get(1).transform().y(), EPS);
        assertEquals(0.133, mounts.get(1).transform().z(), EPS);
        assertEquals(0.33f, mounts.get(1).transform().scale(), 1e-6f);
    }

    @Test
    void appliesCrouchOffsetsForAllThreeSizeTiers() {
        HipMountLayout.HipMountTransform standard = HipMountLayout.computeTransform(SizeTier.STANDARD, HipSide.RIGHT, true);
        assertEquals(-0.23, standard.x(), EPS);
        assertEquals(0.83, standard.y(), EPS);
        assertEquals(0.433, standard.z(), EPS);
        assertEquals(0.5f, standard.scale(), 1e-6f);

        HipMountLayout.HipMountTransform medium = HipMountLayout.computeTransform(SizeTier.MEDIUM, HipSide.LEFT, true);
        assertEquals(0.23, medium.x(), EPS);
        assertEquals(0.96, medium.y(), EPS);
        assertEquals(0.433, medium.z(), EPS);
        assertEquals(0.33f, medium.scale(), 1e-6f);

        HipMountLayout.HipMountTransform large = HipMountLayout.computeTransform(SizeTier.LARGE, HipSide.RIGHT, true);
        assertEquals(-0.23, large.x(), EPS);
        assertEquals(0.95, large.y(), EPS);
        assertEquals(0.443, large.z(), EPS);
        assertEquals(0.25f, large.scale(), 1e-6f);
    }
}
