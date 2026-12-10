package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.WorldTweaksFeature;
import dev.nexora.client.render.UiDraw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.util.Identifier;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 470;
    private static final int PANEL_HEIGHT = 310;
    private FeatureCategory selected = FeatureCategory.COMBAT;
    private int panelLeft, panelTop, featureStartY;

    public ClickGuiScreen() { super(Text.literal("NEXORA VISUALS")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Do not call renderBackground() here: on 1.21.11 it requests the
        // vanilla blur pass, which can already have run earlier in this frame.
        // A second request crashes with "Can only blur once per frame".
        // Use a lightweight translucent overlay instead; the GUI remains usable
        // and never invokes Minecraft's frame-limited blur pipeline.
        context.fill(0, 0, width, height,
                ClientConfig.clickGuiBlur ? 0xB8101015 : 0x99000000);

        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        int x = panelLeft, y = panelTop;
        UiDraw.rounded(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, 13, 0xF20A0A0D);
        UiDraw.outline(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, 0x38FFFFFF);
        UiDraw.rounded(context, x + 1, y + 1, PANEL_WIDTH - 2, 43, 12, 0xFF151519);
        context.fill(x + 1, y + 34, x + PANEL_WIDTH - 1, y + 44, 0xFF151519);
        context.fill(x + 15, y + 43, x + PANEL_WIDTH - 15, y + 44, 0x24FFFFFF);
        context.drawText(textRenderer, Text.literal("NEXORA").styled(style -> style.withFont(new StyleSpriteSource.Font(Identifier.of("nexora", "display")))), x + 19, y + 15, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "VISUALS", x + 83, y + 15, 0xFF92929A, false);
        context.drawText(textRenderer, "CLIENT  /  1.0", x + PANEL_WIDTH - 104, y + 16, 0xFF777780, false);

        int sideX = x + 13, sideY = y + 57, index = 0;
        for (FeatureCategory category : FeatureCategory.values()) {
            int itemY = sideY + 12 + index * 37;
            boolean active = category == selected;
            if (active) UiDraw.rounded(context, sideX + 7, itemY - 5, 105, 27, 7, 0xFF303035);
            context.drawText(textRenderer, category.title(), sideX + 17, itemY + 4,
                    active ? 0xFFFFFFFF : 0xFF898991, false);
            index++;
        }

        int contentX = x + 150;
        context.drawText(textRenderer, selected.title().toUpperCase(), contentX, y + 60, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "VISUAL CONTROL CENTER", contentX, y + 75, 0xFF777780, false);
        context.drawText(textRenderer, "LMB  ENABLE     RMB  OPTIONS", contentX + 130, y + 75, 0xFF66666E, false);
        featureStartY = y + 103;
        int row = 0;
        for (Feature feature : FeatureManager.byCategory(selected)) {
            int rowY = featureStartY + row * 43;
            if (rowY + 35 > y + PANEL_HEIGHT - 18) break;
            UiDraw.rounded(context, contentX, rowY, PANEL_WIDTH - 170, 35, 7, 0xFF17171B);
            context.drawText(textRenderer, Text.literal(feature.getName()).styled(style -> style.withFont(new StyleSpriteSource.Font(Identifier.of("nexora", "display")))), contentX + 12, rowY + 7, 0xFFF1F1F3, false);
            String detail = feature.getDescription();
            if (feature instanceof WeatherFeature) detail = "Preset: " + WeatherFeature.getWeather() + "  · RMB cycle";
            else if (feature instanceof WorldTweaksFeature) detail = "Time: " + WorldTweaksFeature.getPreset() + "  · RMB cycle";
            else if (feature instanceof ViewModelFeature) detail = "Preset: " + ViewModelFeature.getPreset() + "  · RMB cycle";
            context.drawText(textRenderer, detail, contentX + 12, rowY + 20, 0xFF85858D, false);
            int switchX = x + PANEL_WIDTH - 48;
            UiDraw.rounded(context, switchX, rowY + 10, 25, 14, 7,
                    feature.isEnabled() ? 0xFFE8E8EB : 0xFF414147);
            int knobX = feature.isEnabled() ? switchX + 14 : switchX + 2;
            UiDraw.rounded(context, knobX, rowY + 12, 10, 10, 5,
                    feature.isEnabled() ? 0xFF151519 : 0xFFE5E5E8);
            row++;
        }
        context.drawText(textRenderer, "RIGHT SHIFT  ·  CLOSE", x + 17, y + PANEL_HEIGHT - 19, 0xFF777780, false);
        context.drawText(textRenderer, "MONOCHROME INTERFACE", x + PANEL_WIDTH - 151,
                y + PANEL_HEIGHT - 19, 0xFF66666E, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x(), mouseY = click.y();
        int button = click.button();
        if (button != 0 && button != 1) return super.mouseClicked(click, doubled);

        int sideX = panelLeft + 13, sideY = panelTop + 57, index = 0;
        for (FeatureCategory category : FeatureCategory.values()) {
            int itemY = sideY + 12 + index * 37;
            if (mouseX >= sideX + 5 && mouseX <= sideX + 115
                    && mouseY >= itemY - 7 && mouseY <= itemY + 25) {
                selected = category;
                return true;
            }
            index++;
        }

        int row = 0;
        for (Feature feature : FeatureManager.byCategory(selected)) {
            int rowY = featureStartY + row * 43;
            if (rowY + 35 > panelTop + PANEL_HEIGHT - 18) break;
            if (mouseX >= panelLeft + 150 && mouseX <= panelLeft + PANEL_WIDTH - 16
                    && mouseY >= rowY && mouseY <= rowY + 35) {
                if (button == 0) {
                    feature.toggle();
                } else if (feature instanceof WeatherFeature) {
                    WeatherFeature.cycleWeather();
                } else if (feature instanceof WorldTweaksFeature) {
                    WorldTweaksFeature.cyclePreset();
                } else if (feature instanceof ViewModelFeature) {
                    ViewModelFeature.cyclePreset();
                }
                return true;
            }
            row++;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void close() { ClientConfig.save(); super.close(); }
}
