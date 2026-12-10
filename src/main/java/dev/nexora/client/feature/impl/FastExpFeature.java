package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Shows the local experience level and progress percentage. */
public final class FastExpFeature extends Feature {
    public FastExpFeature() {
        super("Fast EXP", "Displays experience level and progress on the HUD", FeatureCategory.HUD, false);
    }
}
