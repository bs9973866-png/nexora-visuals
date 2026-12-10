package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Shows readable names, amplifier levels and timers for active status effects. */
public final class PotionHighlightFeature extends Feature {
    public PotionHighlightFeature() {
        super("Potion Highlight", "Displays active potion effects and remaining duration", FeatureCategory.HUD, false);
    }
}
