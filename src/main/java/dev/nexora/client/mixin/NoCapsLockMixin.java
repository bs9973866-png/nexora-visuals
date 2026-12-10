package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Lowercases chat input locally; all other text entry remains untouched. */
@Mixin(Keyboard.class)
public abstract class NoCapsLockMixin {
    @ModifyVariable(method = "onChar", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int nexra$lowercaseChat(int codePoint) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof ChatScreen
                && FeatureManager.find("No CapsLock").map(Feature::isEnabled).orElse(false)) {
            return Character.toLowerCase(codePoint);
        }
        return codePoint;
    }
}
