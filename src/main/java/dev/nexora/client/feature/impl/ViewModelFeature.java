package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Independent first-person translation, scale and rotation controls. */
public final class ViewModelFeature extends Feature {
    public enum Preset { DEFAULT, COMPACT, LOW, WIDE, CUSTOM }
    public static boolean active;
    public static float offsetX=0, offsetY=0, offsetZ=0, scale=1.0f;
    public static float rotationX=0, rotationY=0, rotationZ=0;
    private static Preset preset=Preset.DEFAULT;

    public ViewModelFeature() { super("View Model","Independent hand/item position, scale and rotation",FeatureCategory.RENDER,false); }
    public static Preset getPreset(){ return preset; }
    public static void setCustom(float x,float y,float z,float s,float rx,float ry,float rz) {
        offsetX=clamp(x,-1.5f,1.5f); offsetY=clamp(y,-1.5f,1.5f); offsetZ=clamp(z,-1.5f,1.5f);
        scale=clamp(s,0.35f,1.75f); rotationX=clamp(rx,-180,180); rotationY=clamp(ry,-180,180); rotationZ=clamp(rz,-180,180);
        preset=Preset.CUSTOM;
    }
    public static void cyclePreset() {
        preset=Preset.values()[(preset.ordinal()+1)%Preset.values().length];
        switch(preset) {
            case DEFAULT -> resetValues();
            case COMPACT -> setCustom(0.04f,-0.03f,-0.04f,0.88f,0,0,4);
            case LOW -> setCustom(0.02f,-0.10f,-0.02f,0.96f,8,0,0);
            case WIDE -> setCustom(0.10f,0.01f,0.02f,1.08f,0,8,-3);
            case CUSTOM -> { }
        }
    }
    @Override protected void onEnable(){ active=true; }
    @Override protected void onDisable(){ active=false; }
    public static void reset(){ preset=Preset.DEFAULT; resetValues(); }
    private static void resetValues(){ offsetX=offsetY=offsetZ=rotationX=rotationY=rotationZ=0; scale=1.0f; }
    private static float clamp(float v,float min,float max){ return Math.max(min,Math.min(max,v)); }
}