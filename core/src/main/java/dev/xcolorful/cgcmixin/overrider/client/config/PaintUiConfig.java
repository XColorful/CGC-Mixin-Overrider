package dev.xcolorful.cgcmixin.overrider.client.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * 涂装编辑器 UI 配置定义（对应上游 PaintUiConfig），消费逻辑随 F20 接入。
 * <p>
 * 枚举使用 CGC 构建器的枚举重载，避免 Forge 配置将枚举写成字符串后触发回写循环。
 */
@NeedHumanReview
@PureAiGenerated
public final class PaintUiConfig {

    public enum Style {
        WORKSHOP,
        TACZ
    }

    public enum Layout {
        LEFT,
        RIGHT
    }

    private static IModConfigSpec<Style> STYLE;
    private static IModConfigSpec<Layout> LAYOUT;

    private PaintUiConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        if (STYLE != null) {
            throw new IllegalStateException("Paint editor settings registered twice");
        }
        builder.startBuild("Paint Editor Settings");

        builder.addComments(
                "Paint editor look: WORKSHOP is dark slate with amber accents; TACZ matches TacZ's translucent cream buttons.",
                "Allowed Values: WORKSHOP, TACZ"
        );
        STYLE = builder.addConfig("paintEditorStyle", Style.WORKSHOP);

        builder.addComments(
                "Paint editor position: LEFT takes over TacZ's property-diagram column while painting;",
                "RIGHT keeps the diagrams and docks beside the attachment lists.",
                "Allowed Values: LEFT, RIGHT"
        );
        LAYOUT = builder.addConfig("paintEditorLayout", Layout.LEFT);

        builder.finishBuild();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Style style() {
        if (STYLE == null) {
            return Style.WORKSHOP;
        }
        try {
            return STYLE.get();
        } catch (IllegalStateException notLoaded) {
            return Style.WORKSHOP;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Layout layout() {
        if (LAYOUT == null) {
            return Layout.LEFT;
        }
        try {
            return LAYOUT.get();
        } catch (IllegalStateException notLoaded) {
            return Layout.LEFT;
        }
    }
}
