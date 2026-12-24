package dev.xcolorful.cgcmixin.overrider;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayManager;
import dev.xcolorful.cgcmixin.overrider.core.script.GunScriptApiServer;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtrasServer;
import org.slf4j.Logger;

public class CgcmOverrider {
    public static final String MOD_ID = "cgcmoverrider";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        PlayerExtrasServer.init();
        GunScriptApiServer.init();
        CustomDisplayManager.init();
        initialized = true;
    }
}
