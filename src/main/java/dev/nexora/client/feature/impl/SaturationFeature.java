package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Displays the player's current saturation and food level. */
public final class SaturationFeature extends Feature {
    public SaturationFeature() {
        super("Saturation", "Shows current saturation and hunger values", FeatureCategory.HUD, false);
    }
}
