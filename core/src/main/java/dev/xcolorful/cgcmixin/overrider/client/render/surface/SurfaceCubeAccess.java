package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * F21 模型立方体面绑定访问器，由立方体 Mixin 实现。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：立方体面绑定访问接口"})
public interface SurfaceCubeAccess {

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$bindSurfaceFaces(List<SurfaceConfig.Face> faces);

    @NeedHumanReview
    @PureAiGenerated
    @Nullable Map<BedrockPolygon, SurfaceFace> cgcmoverrider$surfaceFaces();
}
