package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** First-person hand/item transform settings consumed by the renderer mixin. */
public final class ViewModelFeature extends Feature {
    public static boolean active;
    public static float offsetX = 0.0f;
    public static float offsetY = 0.0f;
    public static float offsetZ = 0.0f;
    public static float scale = 1.0f;

    public ViewModelFeature() {
        super("View Model", "First-person item position and scale",
                FeatureCategory.RENDER, false);
    }

    @Override protected void onEnable() { active = true; }
    @Override protected void onDisable() { active = false; }

    public static void reset() {
        offsetX = 0.0f;
        offsetY = 0.0f;
        offsetZ = 0.0f;
        scale = 1.0f;
    }
}
