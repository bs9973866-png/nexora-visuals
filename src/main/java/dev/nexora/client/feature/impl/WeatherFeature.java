package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.particle.ParticleTypes;

public final class WeatherFeature extends Feature {
    private int ticks;
    public WeatherFeature() {
        super("Weather FX", "Client-only ambient snowfall around the player",
                FeatureCategory.VISUALS, ClientConfig.weatherEnabled);
    }
    @Override protected void onEnable() { ClientConfig.weatherEnabled = true; ClientConfig.save(); }
    @Override protected void onDisable() { ClientConfig.weatherEnabled = false; ClientConfig.save(); }

    public void tick() {
        if (!isEnabled() || ++ticks % 3 != 0) return;
        var client = net.minecraft.client.MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        var player = client.player;
        for (int i = 0; i < 2; i++) {
            double x = player.getX() + (client.world.random.nextDouble() - 0.5) * 18.0;
            double y = player.getY() + 5.0 + client.world.random.nextDouble() * 8.0;
            double z = player.getZ() + (client.world.random.nextDouble() - 0.5) * 18.0;
            client.particleManager.addParticle(ParticleTypes.SNOWFLAKE, x, y, z,
                    (client.world.random.nextDouble() - 0.5) * 0.015, -0.025,
                    (client.world.random.nextDouble() - 0.5) * 0.015);
        }
    }
}
