package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prevents particle batches from being submitted when the local toggle is enabled. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addToBatch", at = @At("HEAD"), cancellable = true)
    private void nexra$hideParticleBatch(CallbackInfo ci) {
        if (FeatureManager.find("No Particles").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
