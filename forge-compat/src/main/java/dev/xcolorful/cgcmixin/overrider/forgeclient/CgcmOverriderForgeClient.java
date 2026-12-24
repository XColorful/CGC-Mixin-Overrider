package dev.xcolorful.cgcmixin.overrider.forgeclient;

import dev.xcolorful.cgcmixin.overrider.client.CgcmOverriderClient;

public class CgcmOverriderForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        CgcmOverriderClient.init();
        initialized = true;
    }
}
