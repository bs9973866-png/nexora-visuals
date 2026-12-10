package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Changes only the local visibility decision; it does not alter entity state or packets. */
@Mixin(Entity.class)
public abstract class SeeInvisibleMixin {
    @Inject(method = "isInvisibleTo", at = @At("HEAD"), cancellable = true)
    private void nexra$revealInvisible(PlayerEntity viewer, CallbackInfoReturnable<Boolean> cir) {
        if (viewer != null && viewer == net.minecraft.client.MinecraftClient.getInstance().player
                && FeatureManager.find("See Invisible").map(Feature::isEnabled).orElse(false)) {
            cir.setReturnValue(false);
        }
    }
}
