package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.WorldTweaksFeature;
import dev.nexora.client.render.UiDraw;
import dev.nexora.client.render.NexoraText;
import net.minecraft.client.gui.DrawContext;\nimport net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.util.Identifier;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 360;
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
        UiDraw.rounded(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, 15, 0xF20A0A0E);
        UiDraw.outline(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, 0x50FFFFFF);
        UiDraw.rounded(context, x + 1, y + 1, PANEL_WIDTH - 2, 50, 13, 0xFF141419);
        context.fill(x + 1, y + 38, x + PANEL_WIDTH - 1, y + 51, 0xFF141419);
        context.fill(x + 15, y + 50, x + PANEL_WIDTH - 15, y + 51, 0x30FFFFFF);
        context.drawText(textRenderer, Text.literal("NEXORA").styled(style -> style.withFont(new StyleSpriteSource.Font(Identifier.of("nexora", "display")))), x + 19, y + 18, 0xFFFFFFFF, false);
        context.drawText(textRenderer, NexoraText.of("VISUALS"), x + 83, y + 18, 0xFF92929A, false);
        context.drawText(textRenderer, NexoraText.of("CLIENT  /  1.0"), x + PANEL_WIDTH - 116, y + 19, 0xFF777780, false);

        int sideX = x + 13, sideY = y + 66, index = 0;
        for (FeatureCategory category : FeatureCategory.values()) {
            int itemY = sideY + 12 + index * 37;
            boolean active = category == selected;
            if (active) UiDraw.rounded(context, sideX + 7, itemY - 5, 119, 29, 8, 0xFF292930);
            context.drawText(textRenderer, category.title().copy().styled(style -> style.withFont(new StyleSpriteSource.Font(Identifier.of("nexora", "display")))), sideX + 17, itemY + 4,
                    active ? 0xFFFFFFFF : 0xFF898991, false);
            index++;
        }

        int contentX = x + 170;
        context.drawText(textRenderer, NexoraText.of(selected.title().toUpperCase()), contentX, y + 69, 0xFFFFFFFF, false);
        context.drawText(textRenderer, NexoraText.of("VISUAL CONTROL CENTER"), contentX, y + 85, 0xFF777780, false);
        context.drawText(textRenderer, NexoraText.of("LMB  ENABLE     RMB  OPTIONS"), contentX + 175, y + 85, 0xFF66666E, false);
        featureStartY = y + 116;
        int row = 0;
        for (Feature feature : FeatureManager.byCategory(selected)) {
            int rowY = featureStartY + row * 47;
            if (rowY + 35 > y + PANEL_HEIGHT - 18) break;
            UiDraw.rounded(context, contentX, rowY, PANEL_WIDTH - 190, 39, 8, feature.isEnabled() ? 0xFF202027 : 0xFF17171C);
            if (feature.isEnabled()) context.fill(contentX, rowY + 8, contentX + 2, rowY + 31, 0xFFB7A5FF);
            context.drawText(textRenderer, NexoraText.of(feature.getName()), contentX + 14, rowY + 8, 0xFFF1F1F3, false);
            String detail = feature.getDescription();
            if (feature instanceof WeatherFeature) detail = "Preset: " + WeatherFeature.getWeather() + "  · RMB cycle";
            else if (feature instanceof WorldTweaksFeature) detail = "Time: " + WorldTweaksFeature.getPreset() + "  · RMB cycle";
            else if (feature instanceof ViewModelFeature) detail = "Independent XYZ / rotation / scale  · RMB settings";
            context.drawText(textRenderer, NexoraText.of(detail), contentX + 14, rowY + 24, 0xFF85858D, false);
            int switchX = x + PANEL_WIDTH - 53;
            UiDraw.rounded(context, switchX, rowY + 10, 25, 14, 7,
                    feature.isEnabled() ? 0xFFE8E8EB : 0xFF414147);
            int knobX = feature.isEnabled() ? switchX + 14 : switchX + 2;
            UiDraw.rounded(context, knobX, rowY + 12, 10, 10, 5,
                    feature.isEnabled() ? 0xFF151519 : 0xFFE5E5E8);
            row++;
        }
        context.drawText(textRenderer, NexoraText.of("RIGHT SHIFT  ·  CLOSE"), x + 19, y + PANEL_HEIGHT - 20, 0xFF777780, false);
        context.drawText(textRenderer, NexoraText.of("MONOCHROME INTERFACE"), x + PANEL_WIDTH - 170,
                y + PANEL_HEIGHT - 20, 0xFF66666E, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x(), mouseY = click.y();\n        MinecraftClient client = MinecraftClient.getInstance();
        int button = click.button();
        if (button != 0 && button != 1) return super.mouseClicked(click, doubled);

        int sideX = panelLeft + 13, sideY = panelTop + 66, index = 0;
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
            int rowY = featureStartY + row * 47;
            if (rowY + 35 > panelTop + PANEL_HEIGHT - 18) break;
            if (mouseX >= panelLeft + 150 && mouseX <= panelLeft + PANEL_WIDTH - 20
                    && mouseY >= rowY && mouseY <= rowY + 35) {
                if (button == 0) {
                    feature.toggle();
                } else if (feature instanceof WeatherFeature) {
                    WeatherFeature.cycleWeather();
                } else if (feature instanceof WorldTweaksFeature) {
                    WorldTweaksFeature.cyclePreset();
                } else if (feature instanceof ViewModelFeature) {
                    client.setScreen(new ViewModelSettingsScreen());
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
