package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 330;
    private static final int PANEL_HEIGHT = 250;

    public ClickGuiScreen() {
        super(Text.literal("NEXORA VISUALS"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        // Layered charcoal surfaces and restrained white borders.
        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF20B0B0D);
        context.fill(left, top, left + PANEL_WIDTH, top + 34, 0xFF17171A);
        context.fill(left, top + 33, left + PANEL_WIDTH, top + 34, 0x55FFFFFF);

        context.drawText(textRenderer, "NEXORA", left + 16, top + 12, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "VISUALS  /  CLIENT", left + 91, top + 13, 0xFF85858B, false);

        int y = top + 52;
        for (Feature feature : FeatureManager.all()) {
            int color = feature.isEnabled() ? 0xFFFFFFFF : 0xFF77777D;
            context.fill(left + 12, y - 5, left + PANEL_WIDTH - 12, y + 22,
                    feature.isEnabled() ? 0xFF242428 : 0xFF141417);
            context.drawText(textRenderer, feature.getName(), left + 22, y + 3, color, false);
            context.drawText(textRenderer, feature.isEnabled() ? "ON" : "OFF",
                    left + PANEL_WIDTH - 48, y + 3, color, false);
            y += 34;
        }

        context.drawText(textRenderer, "RIGHT SHIFT  ·  CLOSE", left + 16,
                top + PANEL_HEIGHT - 20, 0xFF77777D, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = (width - PANEL_WIDTH) / 2;
            int top = (height - PANEL_HEIGHT) / 2;
            int y = top + 52;
            for (Feature feature : FeatureManager.all()) {
                if (mouseX >= left + 12 && mouseX <= left + PANEL_WIDTH - 12
                        && mouseY >= y - 5 && mouseY <= y + 22) {
                    feature.toggle();
                    return true;
                }
                y += 34;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void close() {
        ClientConfig.save();
        super.close();
    }
}
