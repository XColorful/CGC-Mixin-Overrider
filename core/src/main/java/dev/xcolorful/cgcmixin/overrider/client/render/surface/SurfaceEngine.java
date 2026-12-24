package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.client.config.RuntimeConfig;
import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudElement;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraUpdate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * F21 屏幕系统渲染线程注册表与刷新调度器；GPU 绘制由 {@link SurfaceRenderer} 负责。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：Feed 注册、帧调度、相机覆盖状态与世界切换清理"})
public final class SurfaceEngine {

    private static final Map<String, SurfaceFeed> FEEDS = new LinkedHashMap<>();
    private static final Map<String, SurfaceCameraOverride> CAMERA_OVERRIDES = new HashMap<>();
    private static Boolean configuredCameraViews;
    private static long frame;
    private static ClientLevel level;

    private SurfaceEngine() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Collection<SurfaceFeed> feeds() {
        return Collections.unmodifiableCollection(FEEDS.values());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Set<String> feedIds() {
        return Collections.unmodifiableSet(FEEDS.keySet());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SurfaceFeed feed(String id) {
        return enabled() ? FEEDS.get(id) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enabled() {
        return RuntimeConfig.getEnableSurfaceSystem();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long frame() {
        return frame;
    }

    /**
     * 可见 HUD 组件会标记对应源已使用，即使目标纹理尚未首次分配。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation hudTexture(String id) {
        if (!enabled()) {
            return null;
        }
        SurfaceFeed feed = FEEDS.get(id);
        if (feed == null || feed == SurfaceRenderer.activeFeed()) {
            return null;
        }
        feed.markSeen(frame);
        if (feed.boneCamera() && feed.cameraPose() == null) {
            return null;
        }
        return feed.getId() < 0 ? null : feed.texture();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void installBackend(SurfaceBackend backend) {
        Objects.requireNonNull(backend);
        if (SurfaceRenderer.isRendering()) {
            throw new IllegalStateException("Cannot replace backend during a surface draw");
        }
        releaseTargets();
        SurfaceRenderer.installBackend(backend);
        configuredCameraViews = null;
        configureViews();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void install(SurfaceConfig config) {
        config.validate();
        Map<String, SurfaceFeed> next = new LinkedHashMap<>();
        int serial = 0;
        for (Map.Entry<String, SurfaceConfig.Feed> entry : config.feeds.entrySet()) {
            next.put(entry.getKey(), new SurfaceFeed(entry.getKey(), entry.getValue(), serial++, config.feeds.size()));
        }
        releaseTargets();
        FEEDS.clear();
        FEEDS.putAll(next);
        CustomHUDOverlay.reindexFeeds();
        FEEDS.forEach((id, feed) -> feed.cameraOverride(CAMERA_OVERRIDES.get(id)));
        configureViews();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void configureViews() {
        boolean enabled = FEEDS.values().stream().anyMatch(SurfaceFeed::hasCamera);
        if (configuredCameraViews == null || configuredCameraViews != enabled) {
            SurfaceRenderer.configureCameraViews(enabled);
            configuredCameraViews = enabled;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void releaseTargets() {
        SurfaceBoneAnchor.clear();
        SurfaceRenderer.releaseViews();
        FEEDS.values().forEach(SurfaceFeed::release);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void leaveWorld() {
        releaseTargets();
        removeCamera(null);
        level = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(float partialTick, long nanos) {
        if (SurfaceRenderer.isRendering() || !enabled()) {
            return;
        }
        frame++;
        Minecraft mc = Minecraft.getInstance();
        synchronizeWorld();
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        long now = System.nanoTime();
        List<SurfaceFeed> scheduled = new ArrayList<>();
        for (SurfaceFeed feed : FEEDS.values()) {
            SurfaceRenderer.prepare(feed, partialTick, now);
            if (feed.due(frame, now)) {
                scheduled.add(feed);
            }
        }
        SurfaceFeed camera = scheduled.stream().filter(SurfaceFeed::readyCamera)
                .min(Comparator.comparingLong(SurfaceFeed::nextUpdate)).orElse(null);
        scheduled.removeIf(feed -> feed.readyCamera() && feed != camera);
        for (SurfaceFeed feed : scheduled) {
            update(feed, partialTick, nanos);
            feed.updated(now);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    static void update(SurfaceFeed feed, float partialTick, long nanos) {
        if (FEEDS.get(feed.id()) != feed) {
            throw new IllegalArgumentException("Feed is not installed: " + feed.id());
        }
        SurfaceRenderer.update(feed, partialTick, nanos, feedIds());
    }

    /**
     * 复制配置；{@code null} 表示显式禁用相机直到 {@code removeCamera} 恢复资源定义。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setCamera(String id, SurfaceConfig.Camera camera) {
        if (camera != null) {
            setCameraUpdate(id, SurfaceCameraOverride.fromConfig(camera));
            return;
        }
        synchronizeWorld();
        putCamera(id, new SurfaceCameraOverride(null, null, System.nanoTime(), 0L));
    }

    /**
     * 未知 ID 会保留覆盖，等待后续客户端资源重载加载对应 Feed。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setCameraUpdate(String id, SurfaceCameraUpdate update) {
        Objects.requireNonNull(update);
        synchronizeWorld();
        SurfaceFeed feed = FEEDS.get(id);
        long now = System.nanoTime();
        SurfaceCameraPose start = null;
        if (feed != null) {
            feed.resolveCamera(Minecraft.getInstance().getFrameTime(), now);
            start = feed.cameraPose();
        }
        SurfaceCameraOverride previous = CAMERA_OVERRIDES.get(id);
        SurfaceCameraUpdate values = update.merge(previous == null ? null : previous.values);
        putCamera(id, new SurfaceCameraOverride(values, start, now,
                update.durationMillis() == null ? 0L : update.durationMillis()));
    }

    /**
     * 重生后紧跟 Packet 到达时，先归一到新世界再应用覆盖。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void synchronizeWorld() {
        ClientLevel current = Minecraft.getInstance().level;
        if (current != level) {
            boolean replacingWorld = level != null;
            level = current;
            releaseTargets();
            if (replacingWorld) {
                removeCamera(null);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void putCamera(String id, SurfaceCameraOverride override) {
        ResourceLocation parsed = id == null ? null : ResourceLocation.tryParse(id);
        if (parsed == null || !parsed.toString().equals(id)) {
            throw new IllegalArgumentException("Invalid surface identifier: " + id);
        }
        CAMERA_OVERRIDES.put(id, override);
        SurfaceFeed feed = FEEDS.get(id);
        if (feed != null) {
            feed.cameraOverride(override);
        }
        configureViews();
    }

    /**
     * {@code null} 移除全部覆盖；每个 Feed 恢复不可变的资源配置相机。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void removeCamera(String id) {
        SurfaceBoneAnchor.forget(id);
        if (id == null) {
            CAMERA_OVERRIDES.clear();
            FEEDS.values().forEach(feed -> feed.cameraOverride(null));
        } else {
            CAMERA_OVERRIDES.remove(id);
            SurfaceFeed feed = FEEDS.get(id);
            if (feed != null) {
                feed.cameraOverride(null);
            }
        }
        configureViews();
    }
}
