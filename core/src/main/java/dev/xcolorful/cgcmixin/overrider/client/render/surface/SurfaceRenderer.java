package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.Objects;
import java.util.Set;

/**
 * F21 屏幕画面渲染器：在渲染线程上为单个 Feed 创建/更新离屏纹理，
 * 用独立相机调用 {@code LevelRenderer.renderLevel} 生成远程相机画面，再通过 framebuffer blit 合成 HUD。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：离屏相机画面渲染、framebuffer 合成与 HUD 合成"})
public final class SurfaceRenderer {

    private static SurfaceFeed active;
    private static boolean worldPass;
    private static boolean cameraView;
    private static boolean shaderView;
    private static SurfaceCameraPose activeCamera;
    private static final SurfaceCamera CAMERA = new SurfaceCamera();
    private static SurfaceBackend backend = SurfaceBackend.VANILLA;

    private SurfaceRenderer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static void installBackend(SurfaceBackend integration) {
        if (active != null) {
            throw new IllegalStateException("Cannot replace backend during a surface draw");
        }
        backend = Objects.requireNonNull(integration);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void configureCameraViews(boolean enabled) {
        backend.configureCameraViews(enabled);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void releaseViews() {
        backend.release();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SurfaceFeed activeFeed() {
        return active;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRendering() {
        return active != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean secondaryPass() {
        return isRendering() || SurfaceIrisPbr.isShadowPass();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isWorldPass() {
        return worldPass;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SurfaceCamera camera() {
        return CAMERA;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RenderTarget target() {
        return active == null ? null : worldPass ? active.viewTarget() : active.target();
    }

    @NeedHumanReview
    @PureAiGenerated
    static void endView() {
        active = null;
        worldPass = false;
        cameraView = false;
        shaderView = false;
        activeCamera = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isCameraView() {
        return cameraView;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isShaderView() {
        return shaderView;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean cameraPass() {
        return cameraView && !SurfaceHud.isDrawing();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shaderPass() {
        return worldPass && shaderView;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float cameraDistance() {
        return activeCamera == null ? 0.0f : activeCamera.distance();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String vision() {
        return cameraPass() && activeCamera != null ? activeCamera.vision() : "normal";
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String activeVision() {
        return activeCamera == null ? "normal" : activeCamera.vision();
    }

    @NeedHumanReview
    @PureAiGenerated
    static void prepare(SurfaceFeed feed, float partialTick, long now) {
        feed.resolveCamera(partialTick, now);
        if (feed.cameraPose() != null) {
            String reason = backend.cameraUnavailableReason();
            if (reason == null && SurfaceBackend.shaderPackActive()) {
                reason = SurfaceIrisPbr.unavailableReason();
            }
            feed.cameraFailure(reason);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    static void updateLight(float partialTick) {
        var light = Minecraft.getInstance().gameRenderer.lightTexture();
        ((LightTextureAccess) light).cgcmoverrider$setUpdateLightTexture();
        light.updateLightTexture(partialTick);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void update(SurfaceFeed feed, float partialTick, long nanos, Set<String> feedIds) {
        if (active != null) {
            throw new IllegalStateException("Nested surface render");
        }
        long start = System.nanoTime();
        prepare(feed, partialTick, start);
        boolean renderCamera = feed.cameraPose() != null && feed.cameraFailure() == null;
        SurfaceBackend passBackend = renderCamera ? backend : SurfaceBackend.VANILLA;
        boolean renderShaders = renderCamera && backend.usesShaders(feed.cameraSpec());
        try (var state = new SurfaceRenderState(renderCamera, partialTick, passBackend)) {
            var modelView = RenderSystem.getModelViewStack();
            modelView.setIdentity();
            RenderSystem.applyModelViewMatrix();
            feed.allocate();
            active = feed;
            activeCamera = renderCamera ? feed.cameraPose() : null;
            cameraView = renderCamera;
            shaderView = renderShaders;
            passBackend.beginView();
            feed.target().setClearColor(0.0f, 0.0f, 0.0f, renderCamera || feed.hasCamera() ? 1.0f : 0.0f);
            feed.target().clear(Minecraft.ON_OSX);
            feed.target().bindWrite(true);
            if (renderCamera) {
                renderWorld(feed, partialTick, nanos);
            }
            composite(feed, renderCamera, feedIds);
            feed.recordUpdate();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Rendering surface '" + feed.id() + "'", exception);
        } finally {
            feed.recordRenderTime(System.nanoTime() - start);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderWorld(SurfaceFeed feed, float partialTick, long nanos) {
        Minecraft mc = Minecraft.getInstance();
        SurfaceCameraPose spec = activeCamera;
        if (mc.level == null || mc.player == null || spec == null) {
            return;
        }
        feed.allocateView();
        worldPass = true;
        feed.viewTarget().bindWrite(true);
        CAMERA.configure(spec, partialTick, feed.boneCamera());
        PoseStack view = new PoseStack();
        view.mulPose(Axis.ZP.rotationDegrees(spec.roll()));
        view.mulPose(Axis.XP.rotationDegrees(CAMERA.getXRot()));
        view.mulPose(Axis.YP.rotationDegrees(CAMERA.getYRot() + 180.0f));
        Matrix4f projection = new Matrix4f().perspective(
                (float) Math.toRadians(spec.fov()),
                (float) feed.definition().width() / feed.definition().height(),
                0.05f,
                spec.distance());
        RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
        updateLight(partialTick);
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.setInverseViewRotationMatrix(new Matrix3f(view.last().normal()).invert());
        mc.getProfiler().push("cgcmoverrider_surface_camera");
        try {
            mc.levelRenderer.prepareCullFrustum(view, CAMERA.getPosition(), projection);
            mc.levelRenderer.renderLevel(
                    view,
                    partialTick,
                    nanos,
                    false,
                    CAMERA,
                    mc.gameRenderer,
                    mc.gameRenderer.lightTexture(),
                    projection);
        } finally {
            mc.getProfiler().pop();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void composite(SurfaceFeed feed, boolean renderCamera, Set<String> feedIds) {
        worldPass = false;
        feed.target().bindWrite(true);
        if (renderCamera && feed.viewTarget() != null) {
            GlStateManagerHelper.blitColor(feed.viewTarget(), feed.target());
            feed.target().bindWrite(true);
            // 世界天空 alpha 为 0；相机画面本身应不透明。
            RenderSystem.colorMask(false, false, false, true);
            RenderSystem.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.colorMask(true, true, true, true);
        }
        RenderSystem.setProjectionMatrix(
                new Matrix4f().setOrtho(0.0f, feed.definition().width(),
                        feed.definition().height(), 0.0f, 1000.0f, 21000.0f),
                VertexSorting.ORTHOGRAPHIC_Z);
        var modelView = RenderSystem.getModelViewStack();
        modelView.setIdentity();
        modelView.translate(0.0f, 0.0f, -11000.0f);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        SurfaceHud.render(feed, feedIds);
    }

    /**
     * 1.20.1 framebuffer blit 辅助，避免把 GL 细节散落在渲染流程中。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class GlStateManagerHelper {
        private GlStateManagerHelper() {
        }

        @NeedHumanReview
        @PureAiGenerated
        private static void blitColor(RenderTarget source, RenderTarget destination) {
            com.mojang.blaze3d.platform.GlStateManager._glBindFramebuffer(
                    GL30.GL_DRAW_FRAMEBUFFER, destination.frameBufferId);
            com.mojang.blaze3d.platform.GlStateManager._glBindFramebuffer(
                    GL30.GL_READ_FRAMEBUFFER, source.frameBufferId);
            com.mojang.blaze3d.platform.GlStateManager._glBlitFrameBuffer(
                    0, 0, source.width, source.height,
                    0, 0, destination.width, destination.height,
                    GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
            com.mojang.blaze3d.platform.GlStateManager._glBindFramebuffer(
                    GL30.GL_FRAMEBUFFER, destination.frameBufferId);
        }
    }
}
