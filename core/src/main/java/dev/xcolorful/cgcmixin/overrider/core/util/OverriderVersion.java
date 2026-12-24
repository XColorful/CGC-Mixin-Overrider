package dev.xcolorful.cgcmixin.overrider.core.util;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 本模组版本信息的跨平台持有者，由平台层在加载阶段写入 ModList 中的版本号。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderVersion {

    private static String version = "Unknown";

    private OverriderVersion() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(String version) {
        if (version != null && !version.isBlank()) {
            OverriderVersion.version = version;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getVersion() {
        return version;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getDisplayVersion() {
        return "Unknown".equals(version) ? "Unknown" : "v" + version;
    }
}
