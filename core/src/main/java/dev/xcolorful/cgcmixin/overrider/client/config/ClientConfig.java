package dev.xcolorful.cgcmixin.overrider.client.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

import java.util.List;

/**
 * 客户端视觉/渲染配置定义。
 * <p>
 * 对应 F20/F22/F23/F26 等渲染功能的配置项先行定义，消费逻辑随对应功能接入。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientConfig {

    public static IModConfigSpec<Boolean> ENABLE_RENDER_FUNC;
    public static IModConfigSpec<Boolean> ENABLE_ADVANCED_RENDERING_BY_DEFAULT;
    public static IModConfigSpec<Boolean> DEFAULT_FOV_CONTROL;
    public static IModConfigSpec<Integer> HUD_AMMO_FADE_OUT;
    public static IModConfigSpec<Boolean> ENABLE_ADVANCED_BEAM_RENDERING;
    public static IModConfigSpec<Boolean> SHOW_OVERHEAT_BAR_BY_DEFAULT;
    public static IModConfigSpec<Double> COPLANAR_FACE_SEPARATION;
    public static IModConfigSpec<List<String>> COPLANAR_FACE_SEPARATION_NAMESPACES;
    public static IModConfigSpec<Boolean> ENABLE_MODS_COMPATIBILITY_CHECK;

    private ClientConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.startBuild("Visual Settings");

        builder.addComment("Enable custom rendering functions");
        ENABLE_RENDER_FUNC = builder.addConfig("enableRenderFunc", true);

        builder.addComment("Enable advanced rendering functions by default (attachment: advanced_rendering)");
        ENABLE_ADVANCED_RENDERING_BY_DEFAULT = builder.addConfig("enableAdvancedRenderingByDefault", false);

        builder.addComment("Apply model FOV scaling to scopes enabled by the default advanced rendering setting.");
        DEFAULT_FOV_CONTROL = builder.addConfig("defaultFovControl", true);

        builder.addComment("Ammo HUD Fadeout Delay (ms)");
        HUD_AMMO_FADE_OUT = builder.addConfig("hudAmmoFadeOut", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);

        builder.addComment("Enable advanced beam rendering function");
        ENABLE_ADVANCED_BEAM_RENDERING = builder.addConfig("enableAdvancedBeamRendering", true);

        builder.addComment("Show overheat bar by default (gun: show_overheat_bar)");
        SHOW_OVERHEAT_BAR_BY_DEFAULT = builder.addConfig("showOverheatBarByDefault", true);

        builder.addComments(
                "Depth gap in model pixels lifting overlapping flush faces of gun, attachment and other TacZ models,",
                "so textures such as camouflage do not flicker where parts share a surface. 0 keeps models unchanged.",
                "Takes effect on the next resource reload."
        );
        COPLANAR_FACE_SEPARATION = builder.addConfig("coplanarFaceSeparation", 0.002, 0.0, 0.1);

        builder.addComments(
                "Model resource namespaces eligible for coplanar face separation (exact matches, no wildcards).",
                "Only official TacZ models are enabled by default. An empty list disables separation for all models.",
                "Uses the model ID namespace, not the gun ID or pack folder. Takes effect on the next resource reload."
        );
        COPLANAR_FACE_SEPARATION_NAMESPACES = builder.addConfig("coplanarFaceSeparationNamespaces", List.of("tacz"));

        builder.finishBuild();

        builder.startBuild("Other Settings");

        builder.addComment("Show compatibility message on join");
        ENABLE_MODS_COMPATIBILITY_CHECK = builder.addConfig("enableModsCompatibilityCheck", true);

        builder.finishBuild();
    }

    /**
     * 与上游一致：启用自定义渲染、默认高级渲染且未开启 defaultFovControl 时跳过默认模型 FOV 缩放。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldSkipDefaultModelFov() {
        return ENABLE_RENDER_FUNC.get()
                && ENABLE_ADVANCED_RENDERING_BY_DEFAULT.get()
                && !DEFAULT_FOV_CONTROL.get();
    }

    /**
     * 安全读取弹药 HUD 淡出延迟（毫秒），配置尚未加载时回退 0（不淡出）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getHudAmmoFadeOut() {
        try {
            return HUD_AMMO_FADE_OUT == null ? 0 : HUD_AMMO_FADE_OUT.get();
        } catch (RuntimeException error) {
            return 0;
        }
    }

    /**
     * 安全读取默认过热条开关，配置尚未加载时回退 true。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getShowOverheatBarByDefault() {
        try {
            return SHOW_OVERHEAT_BAR_BY_DEFAULT == null || SHOW_OVERHEAT_BAR_BY_DEFAULT.get();
        } catch (RuntimeException error) {
            return true;
        }
    }

    /**
     * 安全读取进阶渲染开关，配置尚未加载时回退 true（F25 登录提示使用）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnableRenderFunc() {
        try {
            return ENABLE_RENDER_FUNC == null || ENABLE_RENDER_FUNC.get();
        } catch (RuntimeException error) {
            return true;
        }
    }

    /**
     * 安全读取默认高级渲染开关，配置尚未加载时回退 false（F23 瞄具高级渲染回退值）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnableAdvancedRenderingByDefault() {
        try {
            return ENABLE_ADVANCED_RENDERING_BY_DEFAULT != null && ENABLE_ADVANCED_RENDERING_BY_DEFAULT.get();
        } catch (RuntimeException error) {
            return false;
        }
    }

    /**
     * 安全读取模组兼容性检查开关，配置尚未加载时回退 true（F25 登录提示使用）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnableModsCompatibilityCheck() {
        try {
            return ENABLE_MODS_COMPATIBILITY_CHECK == null || ENABLE_MODS_COMPATIBILITY_CHECK.get();
        } catch (RuntimeException error) {
            return true;
        }
    }

    /**
     * 安全读取高级光束渲染开关（F26），配置尚未加载时回退 true。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnableAdvancedBeamRendering() {
        try {
            return ENABLE_ADVANCED_BEAM_RENDERING == null || ENABLE_ADVANCED_BEAM_RENDERING.get();
        } catch (RuntimeException error) {
            return true;
        }
    }

    /**
     * 安全读取共面分离深度（模型像素，F26），配置尚未加载时回退 0.002。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double getCoplanarFaceSeparation() {
        try {
            return COPLANAR_FACE_SEPARATION == null ? 0.002 : COPLANAR_FACE_SEPARATION.get();
        } catch (RuntimeException error) {
            return 0.002;
        }
    }

    /**
     * 安全读取参与共面分离的模型命名空间列表（F26），配置尚未加载时回退仅启用 {@code tacz}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getCoplanarFaceSeparationNamespaces() {
        try {
            List<String> namespaces = COPLANAR_FACE_SEPARATION_NAMESPACES == null
                    ? null : COPLANAR_FACE_SEPARATION_NAMESPACES.get();
            return namespaces == null ? List.of("tacz") : List.copyOf(namespaces);
        } catch (RuntimeException error) {
            return List.of("tacz");
        }
    }
}
