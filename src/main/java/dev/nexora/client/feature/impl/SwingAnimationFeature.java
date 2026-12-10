package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Configurable first-person idle sway and hit animation profiles. */
public final class SwingAnimationFeature extends Feature {
    public enum Mode { CLASSIC, SNAP, FLOW, ORBIT, HEAVY }
    public static float strength = 1.0f;
    public static boolean active = true;
    private static Mode mode = Mode.FLOW;
    public static Mode getMode() { return mode; }
    public static void cycleMode() { mode = Mode.values()[(mode.ordinal()+1)%Mode.values().length]; }
    public static float hitX(float p) {
        return switch(mode) {
            case CLASSIC -> (float)Math.sin(Math.sqrt(p)*Math.PI);
            case SNAP -> (float)Math.sin(p*Math.PI)* (1.0f-p*0.25f);
            case FLOW -> (float)Math.sin(p*Math.PI*0.82f);
            case ORBIT -> (float)Math.sin(p*Math.PI*1.35f);
            case HEAVY -> (float)Math.sin(Math.sqrt(p)*Math.PI)*0.72f;
        };
    }
    public static float hitY(float p) {
        return switch(mode) {
            case CLASSIC -> (float)Math.sin(p*Math.PI)*0.55f;
            case SNAP -> (float)Math.sin(p*Math.PI*2.0f)*0.32f;
            case FLOW -> (float)Math.sin(p*Math.PI*2.0f)*0.22f;
            case ORBIT -> (float)Math.cos(p*Math.PI*1.35f)*0.42f;
            case HEAVY -> (float)Math.sin(p*Math.PI)*0.85f;
        };
    }
    @Override protected void onEnable() { active = true; }
    @Override protected void onDisable() { active = false; }
    public SwingAnimationFeature() {
        super("Swing Animation", "Selectable first-person hit animation styles", FeatureCategory.RENDER, true);
    }
}