package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * F21 离屏渲染状态作用域：进入时保存主画面投影/视口/模型视图/混合与深度状态，
 * 退出时先恢复强制状态，再调用可选后端收尾。
 * <p>
 * 1.20.1 无法读取私有 blend 函数，因此只保存混合开关，关闭时以
 * {@code defaultBlendFunc()} 恢复（与上游完整私有 accessor 恢复相比为近似降级）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：离屏渲染状态保存/恢复作用域"})
final class SurfaceRenderState implements AutoCloseable {

    private final RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
    private final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
    private final VertexSorting sorting = RenderSystem.getVertexSorting();
    private final Matrix3f inverseView = new Matrix3f(RenderSystem.getInverseViewRotationMatrix());
    private final int[] viewport = {
            GlStateManager.Viewport.x(), GlStateManager.Viewport.y(),
            GlStateManager.Viewport.width(), GlStateManager.Viewport.height()
    };
    private final boolean blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
    private final boolean depthEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    private final PoseStack modelView = RenderSystem.getModelViewStack();
    private final boolean camera;
    private final SurfaceBackend backend;
    private final float partialTick;

    SurfaceRenderState(boolean camera, float partialTick, SurfaceBackend backend) {
        this.camera = camera;
        this.backend = backend;
        this.partialTick = partialTick;
        this.modelView.pushPose();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void close() {
        SurfaceRenderer.endView();
        this.target.bindWrite(false);
        RenderSystem.viewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
        RenderSystem.setProjectionMatrix(this.projection, this.sorting);
        RenderSystem.setInverseViewRotationMatrix(this.inverseView);
        this.modelView.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.colorMask(true, true, true, true);
        if (this.depthEnabled) {
            RenderSystem.enableDepthTest();
        } else {
            RenderSystem.disableDepthTest();
        }
        try {
            if (this.camera) {
                Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
                SurfaceRenderer.updateLight(this.partialTick);
            }
        } finally {
            try {
                this.backend.endView();
                this.backend.restoreMain();
            } finally {
                RenderSystem.defaultBlendFunc();
                if (this.blendEnabled) {
                    RenderSystem.enableBlend();
                } else {
                    RenderSystem.disableBlend();
                }
            }
        }
    }
}
