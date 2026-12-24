package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.Set;

/**
 * F21 HUD 元素路由：{@code surface:<feedId>/<component>} 归属最长匹配的已注册 Feed。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：surface: 前缀 HUD 元素归属 Feed 路由"})
public final class HudRouting {

    private HudRouting() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String owner(String identifier, Set<String> feedIds) {
        if (identifier == null || !identifier.startsWith("surface:")) {
            return null;
        }
        String path = identifier.substring("surface:".length());
        for (int slash = path.lastIndexOf('/'); slash >= 0; slash = path.lastIndexOf('/', slash - 1)) {
            String candidate = path.substring(0, slash);
            if (feedIds.contains(candidate)) {
                return candidate;
            }
        }
        return null;
    }
}
