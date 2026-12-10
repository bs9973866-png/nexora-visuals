package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/**
 * View-model preferences. Values are exposed for the hand renderer integration.
 * The transform hook is deliberately kept separate from feature state.
 */
public final class ViewModelFeature extends Feature {
    public static float offsetX = 0.0f;
    public static float offsetY = 0.0f;
    public static float offsetZ = 0.0f;
    public static float scale = 1.0f;
    public static float swing = 1.0f;

    public ViewModelFeature() {
        super("View Model", "First-person item transform controls",
                FeatureCategory.RENDER, false);
    }

    public static void reset() {
        offsetX = 0.0f; offsetY = 0.0f; offsetZ = 0.0f;
        scale = 1.0f; swing = 1.0f;
    }
}
