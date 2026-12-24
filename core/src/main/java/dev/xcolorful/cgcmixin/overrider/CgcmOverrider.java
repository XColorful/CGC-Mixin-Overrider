package dev.xcolorful.cgcmixin.overrider;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class CgcmOverrider {
    public static final String MOD_ID = "cgcmoverrider";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
