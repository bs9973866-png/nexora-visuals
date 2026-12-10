package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Shared animation clock for NEXORA-owned HUD and render elements. */
public final class SyncAnimationsFeature extends Feature {
    private static long epochNanos = System.nanoTime();
    public SyncAnimationsFeature() {
        super("Sync Animations", "Synchronised client animation timeline",
                FeatureCategory.RENDER, true);
    }
    public static float phase(float periodSeconds) {
        if (periodSeconds <= 0.0f) return 0.0f;
        double elapsed = (System.nanoTime() - epochNanos) / 1_000_000_000.0;
        return (float) ((elapsed % periodSeconds) / periodSeconds);
    }
    public static void restart() { epochNanos = System.nanoTime(); }
}
