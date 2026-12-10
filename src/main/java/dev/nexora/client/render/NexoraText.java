package dev.nexora.client.render;

import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** NEXORA typography with a vanilla glyph fallback to prevent missing-glyph boxes. */
public final class NexoraText {
    private static final StyleSpriteSource.Font FONT =
            new StyleSpriteSource.Font(Identifier.of("nexora", "display"));
    private NexoraText() {}
    public static Text of(String value) {
        return Text.literal(value).styled(style -> style.withFont(FONT));
    }
}
