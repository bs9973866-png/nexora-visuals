package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the first-person fire overlay independently from fire damage. */
public final class NoFireOverlayFeature extends Feature {
    public NoFireOverlayFeature() {
        super("No Fire Overlay", "Hides the first-person fire overlay", FeatureCategory.RENDER, false);
    }
}
