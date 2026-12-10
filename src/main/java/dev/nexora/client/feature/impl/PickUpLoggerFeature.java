package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables local item pickup notifications. */
public final class PickUpLoggerFeature extends Feature {
    public PickUpLoggerFeature() {
        super("Pickup Logger", "Shows a toast when you pick up an item", FeatureCategory.HUD, false);
    }
}
