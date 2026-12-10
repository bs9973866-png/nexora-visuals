package dev.nexora.client.feature;

import dev.nexora.client.feature.impl.HudFeature;
import dev.nexora.client.feature.impl.TargetInfoFeature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();
    private static boolean initialized;

    private FeatureManager() {}

    public static void initialize() {
        if (initialized) return;
        FEATURES.add(new HudFeature());
        FEATURES.add(new TargetInfoFeature());
        initialized = true;
    }

    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }

    public static Optional<Feature> find(String name) {
        return FEATURES.stream().filter(feature -> feature.getName().equalsIgnoreCase(name)).findFirst();
    }
}
