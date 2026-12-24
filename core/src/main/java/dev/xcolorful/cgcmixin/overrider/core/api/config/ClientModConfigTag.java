package dev.xcolorful.cgcmixin.overrider.core.api.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class ClientModConfigTag {

    // ClientConfig - Visual Settings
    public static final String visualSettings_path = "Visual Settings";

    public static final String enableRenderFunc_path = "enableRenderFunc";
    public static final String enableRenderFunc_comment = "Enable custom rendering functions";

    public static final String enableAdvancedRenderingByDefault_path = "enableAdvancedRenderingByDefault";
    public static final String enableAdvancedRenderingByDefault_comment = "Enable advanced rendering functions by default (attachment: advanced_rendering)";

    public static final String defaultFovControl_path = "defaultFovControl";
    public static final String defaultFovControl_comment = "Apply model FOV scaling to scopes enabled by the default advanced rendering setting.";

    public static final String hudAmmoFadeOut_path = "hudAmmoFadeOut";
    public static final String hudAmmoFadeOut_comment = "Ammo HUD Fadeout Delay (ms)";

    public static final String enableAdvancedBeamRendering_path = "enableAdvancedBeamRendering";
    public static final String enableAdvancedBeamRendering_comment = "Enable advanced beam rendering function";

    public static final String showOverheatBarByDefault_path = "showOverheatBarByDefault";
    public static final String showOverheatBarByDefault_comment = "Show overheat bar by default (gun: show_overheat_bar)";

    public static final String coplanarFaceSeparation_path = "coplanarFaceSeparation";
    public static final String[] coplanarFaceSeparation_comment = {
            "Depth gap in model pixels lifting overlapping flush faces of gun, attachment and other TacZ models,",
            "so textures such as camouflage do not flicker where parts share a surface. 0 keeps models unchanged.",
            "Takes effect on the next resource reload."
    };

    public static final String coplanarFaceSeparationNamespaces_path = "coplanarFaceSeparationNamespaces";
    public static final String[] coplanarFaceSeparationNamespaces_comment = {
            "Model resource namespaces eligible for coplanar face separation (exact matches, no wildcards).",
            "Only official TacZ models are enabled by default. An empty list disables separation for all models.",
            "Uses the model ID namespace, not the gun ID or pack folder. Takes effect on the next resource reload."
    };

    // ClientConfig - Other Settings
    public static final String otherSettings_path = "Other Settings";

    public static final String enableModsCompatibilityCheck_path = "enableModsCompatibilityCheck";
    public static final String enableModsCompatibilityCheck_comment = "Show compatibility message on join";

    // PreLoadConfig
    public static final String preLoadSettings_path = "PreLoad Settings";

    public static final String enableDefaultStateMachineReplacement_path = "enableDefaultStateMachineReplacement";
    public static final String enableDefaultStateMachineReplacement_comment = "Replace the default pack's default state machine lua script";

    // PaintUiConfig
    public static final String paintEditorSettings_path = "Paint Editor Settings";

    public static final String paintEditorStyle_path = "paintEditorStyle";
    public static final String[] paintEditorStyle_comment = {
            "Paint editor look: WORKSHOP is dark slate with amber accents; TACZ matches TacZ's translucent cream buttons.",
            "Allowed Values: WORKSHOP, TACZ"
    };

    public static final String paintEditorLayout_path = "paintEditorLayout";
    public static final String[] paintEditorLayout_comment = {
            "Paint editor position: LEFT takes over TacZ's property-diagram column while painting;",
            "RIGHT keeps the diagrams and docks beside the attachment lists.",
            "Allowed Values: LEFT, RIGHT"
    };

    // ScopeShaderConfig
    public static final String scopeShaderSettings_path = "Scope Shader Settings";

    public static final String enableScopeShaderFlickerFix_path = "enableScopeShaderFlickerFix";
    public static final String[] enableScopeShaderFlickerFix_comment = {
            "Keep separate shader histories for the main view and magnified scopes to reduce flickering.",
            "Uses additional VRAM. Disable this if you encounter visual glitches or freezes.",
            "Requires a full game restart."
    };

    public static final String preloadScopeShaderResources_path = "preloadScopeShaderResources";
    public static final String[] preloadScopeShaderResources_comment = {
            "Preload scope shaders when entering a world or dimension to reduce stuttering when first aiming.",
            "May increase loading time and uses VRAM earlier. Disable this to defer loading until first use.",
            "Requires a full game restart."
    };

    private ClientModConfigTag() {
    }
}
