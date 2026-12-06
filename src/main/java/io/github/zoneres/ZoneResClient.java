package io.github.zoneres;

import net.fabricmc.api.ClientModInitializer;

public class ZoneResClient implements ClientModInitializer {
    public static final String MOD_ID = "zoneres";
    public static final ZoneConfig CONFIG = new ZoneConfig();

    @Override
    public void onInitializeClient() {
        // Step 2: the version-specific render hook (mixin) goes here.
        System.out.println("[ZoneRes] loaded");
    }
}
