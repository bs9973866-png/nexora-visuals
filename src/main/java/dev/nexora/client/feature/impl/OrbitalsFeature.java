package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Original orbital ring cosmetic, rendered locally around the player. */
public final class OrbitalsFeature extends Feature {
    public OrbitalsFeature() {
        super("Orbitals", "Displays animated violet orbital rings around your character", FeatureCategory.COSMETICS, false);
    }
}
