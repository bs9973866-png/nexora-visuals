package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the local camera hurt tilt effect. */
public final class NoHurtCamFeature extends Feature {
    public NoHurtCamFeature() {
        super("No Hurt Cam", "Disables camera tilt when taking damage", FeatureCategory.RENDER, false);
    }
}
