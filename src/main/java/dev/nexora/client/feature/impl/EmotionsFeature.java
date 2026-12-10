package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables local emote commands with original NEXRA particle feedback. */
public final class EmotionsFeature extends Feature {
    public EmotionsFeature() {
        super("Emotions", "Enables local wave, heart and spark emotes", FeatureCategory.RENDER, false);
    }
}
