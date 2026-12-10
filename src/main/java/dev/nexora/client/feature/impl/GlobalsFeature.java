package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Local world and session information HUD. */
public final class GlobalsFeature extends Feature {
    public GlobalsFeature() {
        super("Globals", "Displays local dimension, coordinates, biome and player count", FeatureCategory.HUD, false);
    }
}
