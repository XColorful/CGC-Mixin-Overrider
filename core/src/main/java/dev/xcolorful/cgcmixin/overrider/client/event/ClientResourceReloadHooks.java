package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.model.CoplanarFaceSeparation;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceResources;
import dev.xcolorful.cgcmixin.overrider.client.sound.DynamicSoundManager;
import dev.xcolorful.cgcmixin.overrider.client.texture.TextureOverrideResolver;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * F25 客户端资源重载监听：清空动态音效资源存在性缓存与静态贴图覆盖缓存，
 * 使资源包变更后的下一次播放/渲染重新探测资源。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientResourceReloadHooks extends SimplePreparableReloadListener<Void> {

    public static final ClientResourceReloadHooks INSTANCE = new ClientResourceReloadHooks();

    private ClientResourceReloadHooks() {
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        return null;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void apply(Void unused, ResourceManager resourceManager, ProfilerFiller profiler) {
        DynamicSoundManager.clearSoundResourceCache();
        TextureOverrideResolver.clearCache();
        CoplanarFaceSeparation.clearCache();
        SurfaceResources.reload();
    }
}
