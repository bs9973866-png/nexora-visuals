package dev.nexora.client.theme;

/**
 * Central visual identity for the Nexra Visuals client.
 * Keep UI colors and branding references in one place.
 */
public final class NexraTheme {
    public static final String BRAND = "NEXRA";
    public static final String PRODUCT = "NEXRA VISUALS";

    public static final int VIOLET_950 = 0xFF160D2B;
    public static final int VIOLET_900 = 0xFF21113F;
    public static final int VIOLET_800 = 0xFF32185F;
    public static final int VIOLET_700 = 0xFF4B238B;
    public static final int VIOLET_600 = 0xFF6735B5;
    public static final int VIOLET_500 = 0xFF8755E8;
    public static final int VIOLET_400 = 0xFFA77CFF;
    public static final int LAVENDER_300 = 0xFFC6A9FF;
    public static final int LAVENDER_200 = 0xFFDDCCFF;
    public static final int WHITE = 0xFFFFFFFF;

    public static final int SURFACE = 0xFF24163B;
    public static final int SURFACE_RAISED = 0xFF30204B;
    public static final int SURFACE_HOVER = 0xFF422B63;
    public static final int OUTLINE = 0xFF694A91;
    public static final int TEXT_PRIMARY = 0xFFF7F1FF;
    public static final int TEXT_SECONDARY = 0xFFD0C1E8;
    public static final int ACCENT = VIOLET_500;
    public static final int ACCENT_BRIGHT = VIOLET_400;

    private NexraTheme() {
        throw new AssertionError("No instances");
    }

    public static int withAlpha(int argb, int alpha) {
        return (argb & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
