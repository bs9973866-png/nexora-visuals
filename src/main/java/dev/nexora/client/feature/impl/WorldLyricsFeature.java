package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables timed display of user-supplied lyric text. */
public final class WorldLyricsFeature extends Feature {
    public WorldLyricsFeature() {
        super("World Lyrics", "Displays user-supplied lyric lines in a timed HUD overlay", FeatureCategory.HUD, false);
    }
}
