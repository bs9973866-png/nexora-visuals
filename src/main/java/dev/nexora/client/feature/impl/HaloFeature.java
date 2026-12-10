package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Original floating NEXRA halo cosmetic, rendered locally above the player. */
public final class HaloFeature extends Feature {
    public HaloFeature() {
        super("Halo", "Displays a floating violet NEXRA halo above your character", FeatureCategory.COSMETICS, false);
    }
}
