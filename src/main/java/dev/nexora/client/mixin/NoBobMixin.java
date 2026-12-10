package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes first-person view bobbing when the local toggle is enabled. */
@Mixin(GameRenderer.class)
public abstract class NoBobMixin {
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void nexra$disableViewBob(CallbackInfo ci) {
        if (FeatureManager.find("No Bob").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
