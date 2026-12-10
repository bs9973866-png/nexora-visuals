package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables a small NEXRA particle effect when an entity dies in the client world. */
public final class KillEffectFeature extends Feature {
    public KillEffectFeature() {
        super("Kill Effect", "Shows a violet particle burst when an entity dies", FeatureCategory.RENDER, false);
    }
}
