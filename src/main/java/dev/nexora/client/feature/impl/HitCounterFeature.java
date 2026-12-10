package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.render.NexoraParticleSystem;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;

/** Counts local player attack interactions with living entities. */
public final class HitCounterFeature extends Feature {
    private static int count;

    public HitCounterFeature() {
        super("Hit Counter", "Counts player-initiated attacks on living entities", FeatureCategory.HUD, false);
    }

    public static int getCount() { return count; }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            boolean counterEnabled = FeatureManager.find("Hit Counter").map(Feature::isEnabled).orElse(false);
            boolean bubblesEnabled = FeatureManager.find("Hit Bubbles").map(Feature::isEnabled).orElse(false);
            if (player == MinecraftClient.getInstance().player && entity instanceof LivingEntity
                    && (counterEnabled || bubblesEnabled)) {
                if (counterEnabled) count++;
                if (bubblesEnabled) NexoraParticleSystem.hitBurst(new net.minecraft.util.math.Vec3d(entity.getX(), entity.getY(), entity.getZ()).add(0, entity.getHeight() * 0.5, 0));
            }
            return ActionResult.PASS;
        });
    }

    @Override protected void onDisable() { count = 0; }
}
