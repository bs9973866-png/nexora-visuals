package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Shows custom visual outlines without changing actual entity collision or reach. */
public final class CustomHitBoxFeature extends Feature {
    public CustomHitBoxFeature() {
        super("Custom HitBox", "Draws visual entity hitbox outlines without changing gameplay", FeatureCategory.RENDER, false);
    }
}
