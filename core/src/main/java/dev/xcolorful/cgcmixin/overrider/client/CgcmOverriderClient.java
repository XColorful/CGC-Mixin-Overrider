package dev.xcolorful.cgcmixin.overrider.client;

public class CgcmOverriderClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
