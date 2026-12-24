package dev.xcolorful.cgcmixin.overrider.client;

import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayClientManager;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintClient;
import dev.xcolorful.cgcmixin.overrider.client.script.GunScriptApiClient;
import dev.xcolorful.cgcmixin.overrider.client.storage.PlayerExtrasClient;

public class CgcmOverriderClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        PlayerExtrasClient.init();
        GunScriptApiClient.init();
        CustomDisplayClientManager.init();
        PaintClient.init();
        initialized = true;
    }
}
