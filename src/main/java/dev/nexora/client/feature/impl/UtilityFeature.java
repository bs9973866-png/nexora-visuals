package dev.nexora.client.feature.impl;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggle descriptor for NEXORA's built-in HUD utilities. */
public final class UtilityFeature extends Feature {
    public UtilityFeature(String name, String description, FeatureCategory category) {
        this(name, description, category, false);
    }

    public UtilityFeature(String name, String description, FeatureCategory category, boolean enabled) {
        super(name, description, category, enabled);
    }
}
