package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables the local waypoint list and Nexra marker commands. */
public final class NexraMarkersFeature extends Feature {
    public NexraMarkersFeature() {
        super("Nexra Markers", "Show saved waypoints and their distances", FeatureCategory.VISUALS, true);
    }
}
