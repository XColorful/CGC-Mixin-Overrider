package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * F21 屏幕面自发光材质：使用原版实体半透明自发光着色器，使动态面覆盖宿主模型的后续不透明几何。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：动态面 RenderType 创建"})
public final class SurfaceMaterial extends RenderStateShard {

    private SurfaceMaterial() {
        super("cgcmoverrider_surface", () -> {
        }, () -> {
        });
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RenderType create(ResourceLocation texture) {
        return RenderType.create(
                "cgcmoverrider_surface",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                true,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                        .setTextureState(new TextureStateShard(texture, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setWriteMaskState(COLOR_DEPTH_WRITE)
                        .setOverlayState(OVERLAY)
                        .createCompositeState(true));
    }
}
