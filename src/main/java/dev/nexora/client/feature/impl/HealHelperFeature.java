package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables a non-invasive low-health reminder in the NEXRA HUD. */
public final class HealHelperFeature extends Feature {
    public HealHelperFeature() {
        super("Heal Helper", "Shows a healing reminder and golden-apple count at low health", FeatureCategory.HUD, false);
    }
}
