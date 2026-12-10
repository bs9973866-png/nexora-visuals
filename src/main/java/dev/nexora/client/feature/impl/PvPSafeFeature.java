package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables a non-invasive low-health proximity warning in multiplayer worlds. */
public final class PvPSafeFeature extends Feature {
    public PvPSafeFeature() {
        super("PvP Safe", "Warns when health is low and other players are nearby", FeatureCategory.HUD, false);
    }
}
