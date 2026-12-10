package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the visual bob offset from dropped item render states. */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemPhysicMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void nexra$stabilizeItem(ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (FeatureManager.find("Item Physic").map(Feature::isEnabled).orElse(false)) state.uniqueOffset = 0.0f;
    }
}
