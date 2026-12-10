package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Adds a subtle violet color wash to the local HUD view. */
public final class AmbienceFeature extends Feature {
    public AmbienceFeature() {
        super("Ambience", "Adds a subtle violet ambience tint", FeatureCategory.RENDER, false);
    }
}
