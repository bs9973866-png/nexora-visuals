package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles world-space guide lines to saved NEXRA waypoints. */
public final class WorldLinesFeature extends Feature {
    public WorldLinesFeature() {
        super("World Lines", "Draws guide lines to saved local markers", FeatureCategory.RENDER, false);
    }
}
