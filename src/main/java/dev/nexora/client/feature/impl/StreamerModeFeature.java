package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Masks player names in NEXRA-owned HUD elements for streaming privacy. */
public final class StreamerModeFeature extends Feature {
    public StreamerModeFeature() {
        super("Streamer Mode", "Masks player names in NEXRA target and distance overlays", FeatureCategory.HUD, false);
    }
}
