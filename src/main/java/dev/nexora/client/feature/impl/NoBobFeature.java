package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles first-person camera bobbing independently from other view effects. */
public final class NoBobFeature extends Feature {
    public NoBobFeature() {
        super("No Bob", "Disables first-person camera bobbing", FeatureCategory.RENDER, false);
    }
}
