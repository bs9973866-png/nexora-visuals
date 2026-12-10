package dev.nexora.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the operating-system game window branded as NEXRA. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftWindowTitleMixin {
    @Inject(method = "updateWindowTitle", at = @At("TAIL"))
    private void nexra$setWindowTitle(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        client.getWindow().setTitle("NEXRA VISUALS");
    }
}
