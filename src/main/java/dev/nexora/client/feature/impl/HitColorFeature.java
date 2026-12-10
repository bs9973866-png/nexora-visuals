package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables the entity-target accent on the NEXRA custom crosshair. */
public final class HitColorFeature extends Feature {
    public HitColorFeature() {
        super("Hit Color", "Highlights the custom crosshair while targeting an entity", FeatureCategory.RENDER, false);
    }
}
