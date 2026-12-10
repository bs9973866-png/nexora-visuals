package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the camera roll caused by damage. */
@Mixin(GameRenderer.class)
public abstract class NoHurtCamMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void nexra$disableHurtTilt(CallbackInfo ci) {
        if (FeatureManager.find("No Hurt Cam").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
