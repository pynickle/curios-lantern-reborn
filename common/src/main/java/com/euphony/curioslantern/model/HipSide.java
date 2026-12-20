package com.euphony.curioslantern.model;

import java.util.Locale;

public enum HipSide {
    LEFT(0.23),
    RIGHT(-0.23);

    private final double xOffset;

    HipSide(double xOffset) {
        this.xOffset = xOffset;
    }

    public double xOffset() {
        return xOffset;
    }

    public HipSide opposite() {
        return this == RIGHT ? LEFT : RIGHT;
    }

    public static HipSide fromName(String raw, HipSide fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return HipSide.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
