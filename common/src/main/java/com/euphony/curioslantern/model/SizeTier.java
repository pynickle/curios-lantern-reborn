package com.euphony.curioslantern.model;

public enum SizeTier {
    STANDARD(0.5f, 0.69, 0.14f, 0.30f),
    MEDIUM(0.33f, 0.78, 0.18f, 0.30f),
    LARGE(0.25f, 0.81, 0.14f, 0.31f);

    private final float scale;
    private final double yOffset;
    private final float crouchYOffset;
    private final float crouchZOffset;

    SizeTier(float scale, double yOffset, float crouchYOffset, float crouchZOffset) {
        this.scale = scale;
        this.yOffset = yOffset;
        this.crouchYOffset = crouchYOffset;
        this.crouchZOffset = crouchZOffset;
    }

    public float scale() {
        return scale;
    }

    public double yOffset() {
        return yOffset;
    }

    public float crouchYOffset() {
        return crouchYOffset;
    }

    public float crouchZOffset() {
        return crouchZOffset;
    }
}
