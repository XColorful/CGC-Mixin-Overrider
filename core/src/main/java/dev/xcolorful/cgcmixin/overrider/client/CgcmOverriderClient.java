package dev.xcolorful.cgcmixin.overrider.client;

import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayClientManager;
import dev.xcolorful.cgcmixin.overrider.client.init.ClientModConfig;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintClient;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceClient;
import dev.xcolorful.cgcmixin.overrider.client.script.GunScriptApiClient;
import dev.xcolorful.cgcmixin.overrider.client.storage.PlayerExtrasClient;

public class CgcmOverriderClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        ClientModConfig.init();
        PlayerExtrasClient.init();
        GunScriptApiClient.init();
        CustomDisplayClientManager.init();
        PaintClient.init();
        SurfaceClient.init();
        initialized = true;
    }
}
