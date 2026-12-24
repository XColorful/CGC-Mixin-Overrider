package dev.xcolorful.cgcmixin.overrider.client.gui;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/**
 * F24 客户端 PlaceholderAPI 文本替换入口（对应上游 {@code PapiManager} 客户端调用点）。
 * 实际解析由 F34 {@code PlaceholderAPIForge} 完成，不可用时原样返回。
 */
@NeedHumanReview
@PureAiGenerated
public final class PapiManager {

    private PapiManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String apply(@Nullable String text) {
        return dev.xcolorful.cgcmixin.overrider.core.hud.PapiManager.apply(Minecraft.getInstance().player, text);
    }
}
