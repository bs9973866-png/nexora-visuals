package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles guide lines to saved friends in the current world. */
public final class FriendMarkersFeature extends Feature {
    public FriendMarkersFeature() {
        super("Friend Markers", "Draws guide lines to saved friends", FeatureCategory.RENDER, false);
    }
}
