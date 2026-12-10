package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the NEXRA status board with player, world and performance information. */
public final class ScoreboardFeature extends Feature {
    public ScoreboardFeature() {
        super("Scoreboard", "Shows a custom NEXRA player and world status board", FeatureCategory.HUD, false);
    }
}
