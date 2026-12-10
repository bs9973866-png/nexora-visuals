package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.FreelookFeature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures local mouse look deltas for the independent freelook camera. */
@Mixin(Entity.class)
public abstract class FreelookEntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void nexra$separatePlayerLook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if ((Object)this != MinecraftClient.getInstance().player
                || !FeatureManager.find("Freelook").map(Feature::isEnabled).orElse(false)
                || !FreelookFeature.isActive()) return;
        FreelookFeature.rotate(cursorDeltaX, cursorDeltaY);
        ci.cancel();
    }
}
