package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles cached outlines for nearby item frames. */
public final class FrameEspFeature extends Feature {
    public FrameEspFeature() {
        super("Frame ESP", "Highlights nearby item frames through blocks", FeatureCategory.RENDER, false);
    }
}
