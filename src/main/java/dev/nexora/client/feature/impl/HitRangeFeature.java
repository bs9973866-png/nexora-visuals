package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Displays the distance from the player's eyes to the current crosshair hit. */
public final class HitRangeFeature extends Feature {
    public HitRangeFeature() {
        super("Hit Range", "Shows the distance to the current crosshair target", FeatureCategory.HUD, false);
    }
}
