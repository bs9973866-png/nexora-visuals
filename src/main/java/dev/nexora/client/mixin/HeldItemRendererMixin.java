package dev.nexora.client.mixin;

import dev.nexora.client.feature.impl.ViewModelFeature;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "applyEquipOffset", at = @At("HEAD"))
    private void nexora$applyViewModel(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        if (!ViewModelFeature.active) return;
        matrices.translate(ViewModelFeature.offsetX, ViewModelFeature.offsetY, ViewModelFeature.offsetZ);
        float scale = Math.max(0.35f, Math.min(1.75f, ViewModelFeature.scale));
        matrices.scale(scale, scale, scale);
    }
}
