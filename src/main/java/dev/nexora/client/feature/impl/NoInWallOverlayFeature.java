package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the screen overlay shown when the camera is inside a block. */
public final class NoInWallOverlayFeature extends Feature {
    public NoInWallOverlayFeature() {
        super("No In-Wall Overlay", "Hides the in-wall screen overlay", FeatureCategory.RENDER, false);
    }
}
