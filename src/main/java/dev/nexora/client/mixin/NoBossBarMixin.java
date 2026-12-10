package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public abstract class NoBossBarMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void nexra$hideBossBars(CallbackInfo ci) {
        if (FeatureManager.find("No Boss Bar").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
