package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class WatermarkFeature extends Feature {
 public WatermarkFeature(){super("Watermark","Show the NEXORA brand panel",FeatureCategory.HUD,ClientConfig.watermarkEnabled);}
 @Override protected void onEnable(){ClientConfig.watermarkEnabled=true;ClientConfig.watermark.visible=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.watermarkEnabled=false;ClientConfig.watermark.visible=false;ClientConfig.save();}
}