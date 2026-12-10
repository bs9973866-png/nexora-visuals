package dev.nexora.client.mixin;

import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.SwingAnimationFeature;
import net.minecraft.util.math.RotationAxis;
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
        if (ViewModelFeature.active) {
            matrices.translate(ViewModelFeature.offsetX, ViewModelFeature.offsetY, ViewModelFeature.offsetZ);
            float scale = Math.max(0.35f, Math.min(1.75f, ViewModelFeature.scale));
            matrices.scale(scale, scale, scale);
        }
        if (SwingAnimationFeature.active) {
            float t = (System.nanoTime() % 4_000_000_000L) / 1_000_000_000.0f;
            float wave = (float) Math.sin(t * Math.PI * 2.0f);
            matrices.translate(wave * 0.006f, Math.abs(wave) * 0.008f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wave * 0.65f * SwingAnimationFeature.strength));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.abs(wave) * 0.45f * SwingAnimationFeature.strength));
        }
    }
}
