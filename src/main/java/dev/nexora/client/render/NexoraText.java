package dev.nexora.client.render;

import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** All NEXORA interface labels use the bundled bitmap font. */
public final class NexoraText {
    private static final StyleSpriteSource.Font FONT=new StyleSpriteSource.Font(Identifier.of("nexora","display"));
    private NexoraText(){}
    public static Text of(String value){return Text.literal(value).styled(style->style.withFont(FONT));}
}