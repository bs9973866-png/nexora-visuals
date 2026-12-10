package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Adds the NEXRA monogram to player name tags. */
public final class NexraNameTagFeature extends Feature {
    public NexraNameTagFeature() {
        super("Nexra Name Tags", "Show the NEXRA monogram beside player names", FeatureCategory.COSMETICS, true);
    }
}
