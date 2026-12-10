package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables the local persistent NEXRA events list. */
public final class EventsFeature extends Feature {
    public EventsFeature() {
        super("Events", "Shows your saved local events in the NEXRA HUD", FeatureCategory.HUD, false);
    }
}
