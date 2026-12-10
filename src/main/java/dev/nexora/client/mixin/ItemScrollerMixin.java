package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds a deliberate Shift + scroll quick-move gesture to handled inventory screens. */
@Mixin(HandledScreen.class)
public abstract class ItemScrollerMixin {
    @Shadow private Slot getSlotAt(double mouseX, double mouseY) { return null; }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void nexra$scrollMove(double mouseX, double mouseY, double horizontalAmount, double verticalAmount,
                                  CallbackInfoReturnable<Boolean> cir) {
        if (verticalAmount == 0 || !Screen.hasShiftDown()
                || !FeatureManager.find("Item Scroller").map(Feature::isEnabled).orElse(false)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null) return;
        Slot slot = getSlotAt(mouseX, mouseY);
        if (slot == null || !slot.hasStack()) return;
        client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, slot.id, 0,
                SlotActionType.QUICK_MOVE, client.player);
        cir.setReturnValue(true);
    }
}
