package com.euphony.curioslantern.client;

public final class PendulumSwingMath {
    private PendulumSwingMath() {
    }

    public record SwingAngles(float pitchXDeg, float rollZDeg) {
        public static final SwingAngles ZERO = new SwingAngles(0.0f, 0.0f);
    }

    public static SwingAngles compute(
            boolean enabled,
            double dx,
            double dy,
            double dz,
            float bodyYawDeg
    ) {
        if (!enabled) {
            return SwingAngles.ZERO;
        }
        double yawRad = bodyYawDeg * (Math.PI / 180.0);
        double sinYaw = Math.sin(yawRad);
        double negCosYaw = -Math.cos(yawRad);

        float vertical = clamp((float) (dy * 10.0), -6.0f, 32.0f);
        float forward = clamp((float) ((dx * sinYaw + dz * negCosYaw) * 100.0), 0.0f, 150.0f);
        float lateral = clamp((float) ((dx * negCosYaw - dz * sinYaw) * 100.0), -20.0f, 20.0f);

        float pitchXDeg = 6.0f + forward / 2.0f + vertical;
        float rollZDeg = -lateral / 2.0f;
        return new SwingAngles(pitchXDeg, rollZDeg);
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) {
            return 0.0f;
        }
        return Math.max(min, Math.min(max, value));
    }
}
