package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables temporary world-space pings created with /nexra ping. */
public final class PingMarkerFeature extends Feature {
    public PingMarkerFeature() {
        super("Ping Marker", "Shows a temporary world ping and distance timer", FeatureCategory.RENDER, false);
    }
}
