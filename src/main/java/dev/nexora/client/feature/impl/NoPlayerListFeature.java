package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Hides the player-list overlay locally while preserving the server list. */
public final class NoPlayerListFeature extends Feature {
    public NoPlayerListFeature() {
        super("No Player List", "Hides the tab player-list overlay", FeatureCategory.HUD, false);
    }
}
