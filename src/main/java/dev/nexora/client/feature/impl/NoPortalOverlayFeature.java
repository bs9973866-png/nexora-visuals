package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Hides the first-person nether portal distortion overlay. */
public final class NoPortalOverlayFeature extends Feature {
    public NoPortalOverlayFeature() {
        super("No Portal Overlay", "Hides the nether portal screen distortion", FeatureCategory.RENDER, false);
    }
}
