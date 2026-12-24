package dev.xcolorful.cgcmixin.overrider;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayManager;
import dev.xcolorful.cgcmixin.overrider.core.init.ModConfig;
import dev.xcolorful.cgcmixin.overrider.core.network.NetworkHandler;
import dev.xcolorful.cgcmixin.overrider.core.script.GunScriptApiServer;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtrasServer;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import org.slf4j.Logger;

@NeedHumanReview
@PureAiGenerated
public class CgcmOverrider {
    public static final String MOD_ID = "cgcmoverrider";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;
    protected static McSide mcSide = McSide.CLIENT;

    public static void init(McSide mcSide,
                            INetworkAdapter networkAdapter) {
        if (initialized) return;

        CgcmOverrider.mcSide = mcSide;

        NetworkHandler.initialize(networkAdapter);
        ModConfig.init();

        PlayerExtrasServer.init();
        GunScriptApiServer.init();
        CustomDisplayManager.init();

        initialized = true;
    }

    public static McSide getMcSide() {
        return mcSide;
    }
}
