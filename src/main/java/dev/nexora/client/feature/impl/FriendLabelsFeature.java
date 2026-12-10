package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles a small badge before names of locally saved friends. */
public final class FriendLabelsFeature extends Feature {
    public FriendLabelsFeature() {
        super("Friend Labels", "Adds a badge to saved friends' name tags", FeatureCategory.RENDER, false);
    }
}
