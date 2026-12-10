package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.render.NexoraParticleSystem;
import net.minecraft.client.MinecraftClient;

/** Jump rings are simulated and rendered by NEXORA, never by ParticleManager. */
public final class JumpCirclesFeature extends Feature {
    private boolean wasOnGround = true;
    private int cooldown;

    public JumpCirclesFeature() {
        super("Jump Circles", "NEXORA world-space ring on player take-off", FeatureCategory.VISUALS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            wasOnGround = true;
            return;
        }
        if (cooldown > 0) cooldown--;
        boolean grounded = client.player.isOnGround();
        if (isEnabled() && wasOnGround && !grounded
                && client.player.getVelocity().y > 0.08 && cooldown == 0) {
            NexoraParticleSystem.jumpBurst();
            cooldown = 8;
        }
        wasOnGround = grounded;
    }
}
