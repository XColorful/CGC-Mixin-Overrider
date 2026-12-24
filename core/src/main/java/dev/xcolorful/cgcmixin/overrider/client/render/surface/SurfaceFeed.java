package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.pipeline.TextureTarget;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraUpdate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * F21 单个屏幕画面的不可变定义、GPU 离屏目标、相机覆盖与更新统计；
 * 所有访问都在渲染线程上进行。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：Feed 纹理目标、相机解析与更新调度统计"})
public final class SurfaceFeed extends AbstractTexture {

    private final String id;
    private final SurfaceDefinition definition;
    private final List<dev.xcolorful.cgcmixin.overrider.core.hud.HudElement> staticHud;
    private final ResourceLocation texture;
    private final RenderType renderType;
    private final RenderType shaderRenderType;
    private final long interval;
    private final long phase;
    private @Nullable TextureTarget target;
    private @Nullable TextureTarget viewTarget;
    private @Nullable String cameraFailure;
    private @Nullable SurfaceCameraOverride cameraOverride;
    private @Nullable SurfaceDefinition.Camera cameraSpec;
    private @Nullable SurfaceCameraPose cameraPose;
    private boolean visionFallbackLogged;
    private long seenFrame = -100;
    private long lastUpdate;
    private long updates;
    private long renderNanos;

    SurfaceFeed(String id, SurfaceConfig.Feed spec, int serial, int count) {
        this.id = id;
        this.definition = SurfaceDefinition.fromConfig(id, spec);
        this.cameraSpec = this.definition.camera();
        this.interval = 1_000_000_000L / this.definition.fps();
        this.phase = this.interval * serial / count;
        this.lastUpdate = System.nanoTime() - this.interval + this.phase;
        this.staticHud = SurfaceHud.compile(this.definition.hud());
        this.texture = new ResourceLocation("cgcmoverrider", "surface/" + serial);
        this.renderType = SurfaceMaterial.create(this.texture);
        this.shaderRenderType = RenderType.entityCutoutNoCull(this.texture);
    }

    @NeedHumanReview
    @PureAiGenerated
    public String id() {
        return this.id;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SurfaceDefinition definition() {
        return this.definition;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable SurfaceDefinition.Camera cameraSpec() {
        return this.cameraSpec;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable SurfaceCameraPose cameraPose() {
        return this.cameraPose;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean boneCamera() {
        SurfaceDefinition.Camera spec = this.cameraSpec();
        return spec != null && "bone".equals(spec.space());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable String boneName() {
        return this.cameraOverride == null || this.cameraOverride.values == null
                ? null : this.cameraOverride.values.bone();
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean hasCamera() {
        return this.cameraSpec != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    void cameraOverride(@Nullable SurfaceCameraOverride value) {
        this.cameraOverride = value;
        this.cameraSpec = value == null ? this.definition.camera()
                : value.enabled() ? SurfaceCameraOverride.settings(value.values, this.definition.camera()) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    void resolveCamera(float partialTick, long now) {
        SurfaceDefinition.Camera spec = this.cameraSpec();
        if (spec == null) {
            this.cameraPose = null;
            this.cameraFailure = null;
            return;
        }
        this.cameraPose = this.boneCamera()
                ? SurfaceBoneAnchor.pose(this.id, this.boneName(), spec)
                : SurfaceCamera.resolve(spec,
                this.cameraOverride == null || this.cameraOverride.values == null
                        ? null : this.cameraOverride.values.anchor(), partialTick);
        if (this.cameraOverride != null) {
            this.cameraPose = this.cameraOverride.interpolate(this.cameraPose, now);
        }
        this.cameraFailure = this.cameraPose == null ? "Camera anchor is unavailable" : null;
        if (this.cameraPose != null && !"normal".equals(this.cameraPose.vision()) && !this.visionFallbackLogged) {
            this.visionFallbackLogged = true;
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider-debug] surface={} vision={} using HUD tint fallback; real post-process vision is not available in F21 1.20.1",
                    this.id, this.cameraPose.vision());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String cameraFailure() {
        return this.cameraFailure;
    }

    @NeedHumanReview
    @PureAiGenerated
    void cameraFailure(@Nullable String reason) {
        this.cameraFailure = reason;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long updates() {
        return this.updates;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long renderNanos() {
        return this.renderNanos;
    }

    @NeedHumanReview
    @PureAiGenerated
    List<dev.xcolorful.cgcmixin.overrider.core.hud.HudElement> staticHud() {
        return this.staticHud;
    }

    @NeedHumanReview
    @PureAiGenerated
    RenderType renderType() {
        return SurfaceBackend.shaderPackActive() ? this.shaderRenderType : this.renderType;
    }

    @NeedHumanReview
    @PureAiGenerated
    ResourceLocation texture() {
        return this.texture;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable TextureTarget target() {
        return this.target;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable TextureTarget viewTarget() {
        return this.viewTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    long seenFrame() {
        return this.seenFrame;
    }

    @NeedHumanReview
    @PureAiGenerated
    void markSeen(long frame) {
        this.seenFrame = frame;
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean readyCamera() {
        return this.cameraPose != null && this.cameraFailure == null;
    }

    @NeedHumanReview
    @PureAiGenerated
    long nextUpdate() {
        return this.lastUpdate + this.interval;
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean due(long frame, long now) {
        return frame - this.seenFrame <= 2 && now >= this.nextUpdate();
    }

    @NeedHumanReview
    @PureAiGenerated
    void updated(long now) {
        this.lastUpdate = now;
    }

    @NeedHumanReview
    @PureAiGenerated
    void recordUpdate() {
        this.updates++;
    }

    @NeedHumanReview
    @PureAiGenerated
    void recordRenderTime(long nanos) {
        this.renderNanos += nanos;
    }

    @NeedHumanReview
    @PureAiGenerated
    void allocate() {
        if (this.target != null) {
            return;
        }
        this.target = new TextureTarget(this.definition.width(), this.definition.height(), true, Minecraft.ON_OSX);
        this.target.setFilterMode(GL11.GL_LINEAR);
        this.target.setClearColor(0.0f, 0.0f, 0.0f, this.hasCamera() ? 1.0f : 0.0f);
        this.target.clear(Minecraft.ON_OSX);
        Minecraft.getInstance().getTextureManager().register(this.texture, this);
        if (SurfaceBackend.shaderPackActive()) {
            SurfaceIrisPbr.track(this);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    TextureTarget allocateView() {
        if (this.viewTarget == null) {
            this.viewTarget = new TextureTarget(this.definition.width(), this.definition.height(), true, Minecraft.ON_OSX);
        }
        return this.viewTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    void release() {
        if (this.target != null) {
            Minecraft.getInstance().getTextureManager().release(this.texture);
            this.close();
        }
        this.seenFrame = -100;
        this.lastUpdate = System.nanoTime() - this.interval + this.phase;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public int getId() {
        return this.target == null ? -1 : this.target.getColorTextureId();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void load(ResourceManager resources) {
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void close() {
        if (this.viewTarget != null) {
            this.viewTarget.destroyBuffers();
            this.viewTarget = null;
        }
        if (this.target != null) {
            this.target.destroyBuffers();
            this.target = null;
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void releaseId() {
        this.close();
    }
}
