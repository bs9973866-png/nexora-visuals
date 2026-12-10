package dev.nexora.client.feature;

import dev.nexora.client.feature.impl.ChamParticlesFeature;
import dev.nexora.client.feature.impl.CoordinatesFeature;
import dev.nexora.client.feature.impl.DynamicIslandFeature;
import dev.nexora.client.feature.impl.FpsFeature;
import dev.nexora.client.feature.impl.HudFeature;
import dev.nexora.client.feature.impl.JumpCirclesFeature;
import dev.nexora.client.feature.impl.SwingAnimationFeature;
import dev.nexora.client.feature.impl.PostFxFeature;
import dev.nexora.client.feature.impl.SyncAnimationsFeature;
import dev.nexora.client.feature.impl.KeystrokesFeature;
import dev.nexora.client.feature.impl.PotionStatusFeature;
import dev.nexora.client.feature.impl.ArmorStatusFeature;
import dev.nexora.client.feature.impl.DirectionFeature;
import dev.nexora.client.feature.impl.CustomCrosshairFeature;
import dev.nexora.client.feature.impl.TargetEspFeature;
import dev.nexora.client.feature.impl.TargetInfoFeature;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.WatermarkFeature;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.WorldTweaksFeature;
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
        FEATURES.add(new TargetEspFeature());
        FEATURES.add(new CoordinatesFeature());
        FEATURES.add(new FpsFeature());
        FEATURES.add(new WatermarkFeature());
        FEATURES.add(new DynamicIslandFeature());
        FEATURES.add(new ChamParticlesFeature());
        FEATURES.add(new JumpCirclesFeature());
        FEATURES.add(new SwingAnimationFeature());
        FEATURES.add(new WeatherFeature());
        FEATURES.add(new WorldTweaksFeature());
        FEATURES.add(new ViewModelFeature());
        FEATURES.add(new PostFxFeature());
        FEATURES.add(new SyncAnimationsFeature());
        FEATURES.add(new KeystrokesFeature());
        FEATURES.add(new PotionStatusFeature());
        FEATURES.add(new ArmorStatusFeature());
        FEATURES.add(new DirectionFeature());
        FEATURES.add(new CustomCrosshairFeature());
        initialized = true;
    }

    public static List<Feature> all() { return Collections.unmodifiableList(FEATURES); }

    public static List<Feature> byCategory(FeatureCategory category) {
        return FEATURES.stream().filter(f -> f.getCategory() == category).toList();
    }

    public static Optional<Feature> find(String name) {
        return FEATURES.stream().filter(f -> f.getName().equalsIgnoreCase(name)).findFirst();
    }

    public static void tick() {
        find("ChamParticles").filter(ChamParticlesFeature.class::isInstance)
                .map(ChamParticlesFeature.class::cast).ifPresent(ChamParticlesFeature::tick);
        find("Jump Circles").filter(JumpCirclesFeature.class::isInstance)
                .map(JumpCirclesFeature.class::cast).ifPresent(JumpCirclesFeature::tick);
        find("Weather").filter(WeatherFeature.class::isInstance)
                .map(WeatherFeature.class::cast).ifPresent(WeatherFeature::tick);
        if (find("World Tweaks").map(Feature::isEnabled).orElse(false)) {
            WorldTweaksFeature.apply();
        }
    }
}
