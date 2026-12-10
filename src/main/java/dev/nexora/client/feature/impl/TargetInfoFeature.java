package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class TargetInfoFeature extends Feature {
 public TargetInfoFeature(){super("Target Info","Compact information for the current crosshair target",FeatureCategory.COMBAT,ClientConfig.targetInfoEnabled);}
 @Override protected void onEnable(){ClientConfig.targetInfoEnabled=true;ClientConfig.targetInfo.visible=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.targetInfoEnabled=false;ClientConfig.targetInfo.visible=false;ClientConfig.save();}
}