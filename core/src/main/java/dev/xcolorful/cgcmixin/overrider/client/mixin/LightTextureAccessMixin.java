package dev.xcolorful.cgcmixin.overrider.client.mixin;

import dev.xcolorful.cgcmixin.overrider.client.render.surface.LightTextureAccess;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * F21 离屏相机画面需要强制刷新光照贴图时设置 {@code LightTexture.updateLightTexture} 私有标记。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：LightTexture 更新标记访问"})
@Mixin(LightTexture.class)
public abstract class LightTextureAccessMixin implements LightTextureAccess {

    @Shadow
    private boolean updateLightTexture;

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$setUpdateLightTexture() {
        this.updateLightTexture = true;
    }
}
