package dev.xcolorful.cgcmixin.overrider.client.compat;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.ModInfoProvider;

/**
 * F32 渲染相关模组存在性探测（对应上游 {@code RendererPresence}）。
 * <p>
 * 模组加载检测统一走 CGC {@link ModInfoProvider}（底层为 CGC {@code IMcRegistry.isModLoaded}，
 * 平台适配器注册后带版本信息），不引用任何 Iris/Oculus/Embeddium 类，未安装时返回 false。
 * 1.20.1 对应 Oculus（内部包 {@code net.irisshaders.iris} 或旧版 {@code net.coderbot.iris}）；
 * 1.21.1+ 对应 Iris 本体，沿用同一套 {@code net.irisshaders.iris} 内部包结构。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：渲染能力探测用模组存在性判断"})
public final class RendererCapabilitiesPresence {

    public static final String OCULUS_MOD_ID = "oculus";
    public static final String IRIS_MOD_ID = "iris";
    public static final String EMBEDDIUM_MOD_ID = "embeddium";
    public static final String SODIUM_MOD_ID = "sodium";
    public static final String SIMPLE_BEDROCK_MODEL_MOD_ID = "simplebedrockmodel";

    private RendererCapabilitiesPresence() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean oculusPresent() {
        return ModInfoProvider.isModLoaded(OCULUS_MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean irisPresent() {
        return ModInfoProvider.isModLoaded(IRIS_MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shaderModPresent() {
        return oculusPresent() || irisPresent();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String shaderModId() {
        if (oculusPresent()) {
            return OCULUS_MOD_ID;
        }
        return irisPresent() ? IRIS_MOD_ID : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String shaderModVersion() {
        String modId = shaderModId();
        return modId == null ? null : ModInfoProvider.getModVersion(modId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean embeddiumPresent() {
        return ModInfoProvider.isModLoaded(EMBEDDIUM_MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean sodiumPresent() {
        return ModInfoProvider.isModLoaded(SODIUM_MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean sodiumFamilyPresent() {
        return embeddiumPresent() || sodiumPresent();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean simpleBedrockModelPresent() {
        return ModInfoProvider.isModLoaded(SIMPLE_BEDROCK_MODEL_MOD_ID);
    }
}
