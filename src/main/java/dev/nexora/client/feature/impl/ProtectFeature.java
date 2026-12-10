package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles a compact defensive status panel. */
public final class ProtectFeature extends Feature {
    public ProtectFeature() {
        super("Protect", "Shows health, armor and totem status with a low-health warning", FeatureCategory.HUD, false);
    }
}
