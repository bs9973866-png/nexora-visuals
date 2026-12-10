package dev.nexora.client.mixin;

import dev.nexora.client.theme.NexraBrand;
import dev.nexora.client.theme.NexraTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Displays the original NEXRA identity on the pause menu. */
@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenNexraBrandMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void nexra$drawBrand(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        int color = NexraTheme.LAVENDER_300;
        NexraBrand.drawMark(context, 16, 16, 18, color);
        context.drawText(client.textRenderer, Text.literal("NEXRA VISUALS"), 42, 21,
                NexraTheme.TEXT_PRIMARY, false);
    }
}
