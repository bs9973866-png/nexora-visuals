package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.render.NexoraParticleSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a local visual burst when a living entity receives its death status. */
@Mixin(LivingEntity.class)
public abstract class KillEffectMixin {
    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void nexra$entityDeathEffect(byte status, CallbackInfo ci) {
        if (status != 3 || !FeatureManager.find("Kill Effect").map(Feature::isEnabled).orElse(false)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        LivingEntity entity = (LivingEntity)(Object)this;
        NexoraParticleSystem.hitBurst(new net.minecraft.util.math.Vec3d(entity.getX(), entity.getY(), entity.getZ()).add(0, entity.getHeight() * 0.5, 0));
    }
}
