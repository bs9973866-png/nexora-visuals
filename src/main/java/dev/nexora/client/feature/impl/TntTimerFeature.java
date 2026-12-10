package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Displays the remaining fuse and distance for nearby primed TNT. */
public final class TntTimerFeature extends Feature {
    public TntTimerFeature() {
        super("TNT Timer", "Shows fuse countdowns for nearby primed TNT", FeatureCategory.HUD, false);
    }
}
