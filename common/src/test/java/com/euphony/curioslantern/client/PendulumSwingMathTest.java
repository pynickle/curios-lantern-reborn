package com.euphony.curioslantern.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PendulumSwingMathTest {
    private static final float EPS = 1e-4f;

    @Test
    void returnsZeroAnglesWhenSwingDisabled() {
        PendulumSwingMath.SwingAngles angles = PendulumSwingMath.compute(false, 1.0, 2.0, -1.0, 45.0f);

        assertEquals(0.0f, angles.pitchXDeg(), EPS);
        assertEquals(0.0f, angles.rollZDeg(), EPS);
    }

    @Test
    void returnsRestingPitchWhenStationary() {
        PendulumSwingMath.SwingAngles angles = PendulumSwingMath.compute(true, 0.0, 0.0, 0.0, 0.0f);

        assertEquals(6.0f, angles.pitchXDeg(), EPS);
        assertEquals(0.0f, angles.rollZDeg(), EPS);
    }

    @Test
    void computesForwardPitchAndClampsBackwardAndHighSpeedMotion() {
        PendulumSwingMath.SwingAngles walkingForward = PendulumSwingMath.compute(true, 0.0, 0.0, -0.2, 0.0f);
        assertEquals(16.0f, walkingForward.pitchXDeg(), EPS);
        assertEquals(0.0f, walkingForward.rollZDeg(), EPS);

        PendulumSwingMath.SwingAngles walkingBackward = PendulumSwingMath.compute(true, 0.0, 0.0, 0.5, 0.0f);
        assertEquals(6.0f, walkingBackward.pitchXDeg(), EPS);
        assertEquals(0.0f, walkingBackward.rollZDeg(), EPS);

        PendulumSwingMath.SwingAngles sprintingFast = PendulumSwingMath.compute(true, 0.0, 0.0, -5.0, 0.0f);
        assertEquals(81.0f, sprintingFast.pitchXDeg(), EPS);
        assertEquals(0.0f, sprintingFast.rollZDeg(), EPS);
    }

    @Test
    void computesAndClampsLateralRoll() {
        PendulumSwingMath.SwingAngles gentleStrafe = PendulumSwingMath.compute(true, 0.1, 0.0, 0.0, 0.0f);
        assertEquals(6.0f, gentleStrafe.pitchXDeg(), EPS);
        assertEquals(5.0f, gentleStrafe.rollZDeg(), EPS);

        PendulumSwingMath.SwingAngles fastRightStrafe = PendulumSwingMath.compute(true, 1.0, 0.0, 0.0, 0.0f);
        assertEquals(10.0f, fastRightStrafe.rollZDeg(), EPS);

        PendulumSwingMath.SwingAngles fastLeftStrafe = PendulumSwingMath.compute(true, -1.0, 0.0, 0.0, 0.0f);
        assertEquals(-10.0f, fastLeftStrafe.rollZDeg(), EPS);
    }

    @Test
    void clampsVerticalMotionAndRotatesWithBodyYaw() {
        PendulumSwingMath.SwingAngles falling = PendulumSwingMath.compute(true, 0.0, 5.0, 0.0, 0.0f);
        assertEquals(38.0f, falling.pitchXDeg(), EPS);

        PendulumSwingMath.SwingAngles rising = PendulumSwingMath.compute(true, 0.0, -2.0, 0.0, 0.0f);
        assertEquals(0.0f, rising.pitchXDeg(), EPS);

        PendulumSwingMath.SwingAngles facingWestMovingWest = PendulumSwingMath.compute(true, 0.3, 0.0, 0.0, 90.0f);
        assertEquals(21.0f, facingWestMovingWest.pitchXDeg(), EPS);
        assertEquals(0.0f, facingWestMovingWest.rollZDeg(), EPS);
    }
}
