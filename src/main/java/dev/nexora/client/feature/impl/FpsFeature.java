package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class FpsFeature extends Feature {
 public FpsFeature(){super("FPS Counter","Show the live frame rate in Dynamic Island",FeatureCategory.HUD,ClientConfig.showFps);}
 @Override protected void onEnable(){ClientConfig.showFps=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.showFps=false;ClientConfig.save();}
}
