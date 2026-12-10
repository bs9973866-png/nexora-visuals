package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables an original decorative NEXRA sword model worn on the local player's back. */
public final class CustomSwordFeature extends Feature {
    public CustomSwordFeature() {
        super("Custom Sword", "Displays an original violet/silver decorative sword on your back", FeatureCategory.COSMETICS, false);
    }
}
