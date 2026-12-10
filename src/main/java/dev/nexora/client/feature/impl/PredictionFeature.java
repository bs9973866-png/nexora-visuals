package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles a local trajectory preview for projectiles owned by the player. */
public final class PredictionFeature extends Feature {
    public PredictionFeature() {
        super("Prediction", "Shows a local trajectory preview for your projectiles", FeatureCategory.RENDER, false);
    }
}
