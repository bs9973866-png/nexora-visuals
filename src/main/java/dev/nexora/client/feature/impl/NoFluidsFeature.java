package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Hides rendered fluid surfaces locally without modifying world or server state. */
public final class NoFluidsFeature extends Feature {
    public NoFluidsFeature() {
        super("No Fluids", "Hides water and lava surface rendering on this client", FeatureCategory.RENDER, false);
    }
}
