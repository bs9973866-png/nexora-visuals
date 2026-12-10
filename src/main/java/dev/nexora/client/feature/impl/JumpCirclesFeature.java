package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

/** Emits a lightweight ring of particles at the player's take-off point. */
public final class JumpCirclesFeature extends Feature {
    private boolean wasOnGround = true;
    private int cooldown;

    public JumpCirclesFeature() {
        super("Jump Circles", "Subtle ring effect on every jump", FeatureCategory.VISUALS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            wasOnGround = true;
            return;
        }
        if (cooldown > 0) cooldown--;
        boolean grounded = client.player.isOnGround();
        if (isEnabled() && wasOnGround && !grounded && client.player.getVelocity().y > 0.08 && cooldown == 0) {
            var p = client.player;
            double y = p.getY() + 0.06;
            for (int i = 0; i < 24; i++) {
                double angle = Math.PI * 2.0 * i / 24.0;
                double radius = 0.48;
                client.particleManager.addParticle(ParticleTypes.END_ROD,
                        p.getX() + Math.cos(angle) * radius, y,
                        p.getZ() + Math.sin(angle) * radius,
                        Math.cos(angle) * 0.012, 0.008, Math.sin(angle) * 0.012);
            }
            cooldown = 8;
        }
        wasOnGround = grounded;
    }
}
