package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Adds local 16:9 cinematic letterboxing without changing world or server state. */
public final class AspectRatioFeature extends Feature {
    public AspectRatioFeature() {
        super("Aspect Ratio", "Adds optional 16:9 cinematic letterbox bars", FeatureCategory.VISUALS, false);
    }
}
