package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the underwater screen overlay. */
@Mixin(InGameOverlayRenderer.class)
public abstract class NoUnderwaterOverlayMixin {
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void nexra$hideUnderwaterOverlay(CallbackInfo ci) {
        if (FeatureManager.find("No Underwater Overlay").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
