package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class DynamicIslandFeature extends Feature {
 public DynamicIslandFeature(){super("Dynamic Island","Compact live status pill",FeatureCategory.HUD,ClientConfig.islandEnabled);}
 @Override protected void onEnable(){ClientConfig.islandEnabled=true;ClientConfig.island.visible=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.islandEnabled=false;ClientConfig.island.visible=false;ClientConfig.save();}
}