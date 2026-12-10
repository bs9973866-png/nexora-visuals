package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Normalizes uppercase chat input to lowercase while enabled. */
public final class NoCapsLockFeature extends Feature {
    public NoCapsLockFeature() {
        super("No CapsLock", "Use lowercase characters in chat even when Caps Lock is active", FeatureCategory.SETTINGS, false);
    }
}
