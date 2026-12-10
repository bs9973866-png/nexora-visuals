package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Subtle first-person hand motion, applied by HeldItemRendererMixin. */
public final class SwingAnimationFeature extends Feature {
    public static float strength = 1.0f;
    public SwingAnimationFeature() {
        super("Swing Animation", "Smooth first-person hand sway and equip motion", FeatureCategory.RENDER, true);
    }
}
