package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the NEXRA violet top-hat cosmetic above the local player. */
public final class HatsFeature extends Feature {
    public HatsFeature() {
        super("Hats", "Displays a violet NEXRA hat above your character", FeatureCategory.RENDER, false);
    }
}
