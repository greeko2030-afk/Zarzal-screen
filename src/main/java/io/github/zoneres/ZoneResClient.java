package io.github.zoneres;

import net.fabricmc.api.ClientModInitializer;

public class ZoneResClient implements ClientModInitializer {
    public static final String MOD_ID = "zoneres";

    @Override
    public void onInitializeClient() {
        // Touching ZoneResState loads the config. The real work happens in the mixins.
        ZoneResState.LOG.info("ZoneRes loaded (fixed render height {}p)", ZoneResState.CONFIG.fixedHeight);
    }
}
