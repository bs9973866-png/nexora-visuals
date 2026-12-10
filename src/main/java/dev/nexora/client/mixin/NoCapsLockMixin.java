package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lowercases chat input locally; all other text entry remains untouched. */
@Mixin(Keyboard.class)
public abstract class NoCapsLockMixin {
    @Inject(method = "onChar", at = @At("HEAD"), cancellable = true)
    private void nexra$lowercaseChat(long window, int codePoint, int modifiers, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!(client.currentScreen instanceof ChatScreen) || !Character.isUpperCase(codePoint)
                || !FeatureManager.find("No CapsLock").map(Feature::isEnabled).orElse(false)) return;
        client.currentScreen.charTyped((char) Character.toLowerCase(codePoint), modifiers);
        ci.cancel();
    }
}
