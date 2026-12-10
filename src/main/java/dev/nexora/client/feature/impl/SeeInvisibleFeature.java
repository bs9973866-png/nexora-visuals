package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Locally reveals entities otherwise hidden by the invisibility status effect. */
public final class SeeInvisibleFeature extends Feature {
    public SeeInvisibleFeature() {
        super("See Invisible", "Renders invisible entities locally", FeatureCategory.RENDER, false);
    }
}
