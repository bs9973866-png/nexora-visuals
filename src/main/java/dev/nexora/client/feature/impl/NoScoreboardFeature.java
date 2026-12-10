package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Hides the scoreboard sidebar locally without changing scoreboard data. */
public final class NoScoreboardFeature extends Feature {
    public NoScoreboardFeature() {
        super("No Scoreboard", "Hides the scoreboard sidebar on the local HUD", FeatureCategory.HUD, false);
    }
}
