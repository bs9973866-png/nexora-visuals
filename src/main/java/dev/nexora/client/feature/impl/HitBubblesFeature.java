package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables small NEXRA particle bursts when the local player attacks an entity. */
public final class HitBubblesFeature extends Feature {
    public HitBubblesFeature() {
        super("Hit Bubbles", "Shows a small violet particle burst on entity attacks", FeatureCategory.RENDER, false);
    }
}
