package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles a lightweight wireframe NEXRA monogram cosmetic above the local player. */
public final class CustomModelsFeature extends Feature {
    public CustomModelsFeature() {
        super("Custom Models", "Displays an original NEXRA wireframe monogram model", FeatureCategory.RENDER, false);
    }
}
