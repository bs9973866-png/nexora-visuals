package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the underwater screen tint without changing water physics. */
public final class NoUnderwaterOverlayFeature extends Feature {
    public NoUnderwaterOverlayFeature() {
        super("No Underwater Overlay", "Hides the underwater screen tint", FeatureCategory.RENDER, false);
    }
}
