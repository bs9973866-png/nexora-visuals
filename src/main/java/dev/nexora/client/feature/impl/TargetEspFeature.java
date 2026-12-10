package dev.nexora.client.feature.impl;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
public final class TargetEspFeature extends Feature {
 public TargetEspFeature(){super("Target ESP","Minimal brackets around the entity under your crosshair",FeatureCategory.COMBAT,ClientConfig.targetEspEnabled);}
 @Override protected void onEnable(){ClientConfig.targetEspEnabled=true;ClientConfig.save();}
 @Override protected void onDisable(){ClientConfig.targetEspEnabled=false;ClientConfig.save();}
}
