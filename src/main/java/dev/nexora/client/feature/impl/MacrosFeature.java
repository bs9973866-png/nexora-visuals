package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables explicitly user-triggered chat message macros. */
public final class MacrosFeature extends Feature {
    public MacrosFeature() {
        super("Macros", "Enables saved chat messages triggered manually by command", FeatureCategory.SETTINGS, false);
    }
}
