package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the screen-space fire overlay; fire simulation remains unchanged. */
@Mixin(InGameOverlayRenderer.class)
public abstract class NoFireOverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void nexra$hideFireOverlay(CallbackInfo ci) {
        if (FeatureManager.find("No Fire Overlay").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
