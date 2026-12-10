package dev.nexora.client.friend;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** NEXRA friend list management screen. */
public final class NexraFriendsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nameField;

    public NexraFriendsScreen(Screen parent) {
        super(Text.literal("NEXRA · FRIENDS"));
        this.parent = parent;
    }

    @Override protected void init() {
        int center = width / 2;
        nameField = new TextFieldWidget(textRenderer, center - 110, height / 2 - 48, 220, 20, Text.literal("Player name"));
        nameField.setMaxLength(16);
        addDrawableChild(nameField);
        addDrawableChild(ButtonWidget.builder(Text.literal("ADD"), button -> {
            NexraFriendManager.addFromUi(nameField.getText());
            nameField.setText("");
        }).dimensions(center - 110, height / 2 - 18, 105, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("REMOVE"), button ->
                NexraFriendManager.removeFromUi(nameField.getText()))
                .dimensions(center + 5, height / 2 - 18, 105, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), button -> close())
                .dimensions(center - 50, height - 34, 100, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 28, 0xFFE8D9FF);
        context.drawCenteredTextWithShadow(textRenderer, "LOCAL FRIEND LIST", width / 2, height / 2 - 76, 0xFFBFA6E8);
        int y = height / 2 + 12;
        for (String friend : NexraFriendManager.getFriends()) {
            if (y > height - 52) break;
            context.drawCenteredTextWithShadow(textRenderer, "✦  " + friend, width / 2, y, 0xFF79D6AC);
            y += 15;
        }
    }

    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
