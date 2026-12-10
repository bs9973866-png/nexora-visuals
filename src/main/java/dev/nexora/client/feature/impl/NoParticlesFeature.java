package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Suppresses particle batches locally while leaving world simulation untouched. */
public final class NoParticlesFeature extends Feature {
    public NoParticlesFeature() {
        super("No Particles", "Hides rendered particles for a cleaner view and better performance", FeatureCategory.RENDER, false);
    }
}
