package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables local timed speech bubble overlays. */
public final class SpeechBubblesFeature extends Feature {
    public SpeechBubblesFeature() {
        super("Speech Bubbles", "Shows temporary local speech bubbles on the HUD", FeatureCategory.HUD, false);
    }
}
