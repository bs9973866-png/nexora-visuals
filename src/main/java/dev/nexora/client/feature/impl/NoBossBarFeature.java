package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Hides boss bars locally without changing boss state. */
public final class NoBossBarFeature extends Feature {
    public NoBossBarFeature() {
        super("No Boss Bar", "Hides boss bars on the local HUD", FeatureCategory.HUD, false);
    }
}
