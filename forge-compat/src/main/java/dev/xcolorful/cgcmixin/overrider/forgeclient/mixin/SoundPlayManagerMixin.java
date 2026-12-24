package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.sound.SoundReplacementHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.sound.gun.GunSoundType;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F25 声音播放钩子（对应上游 {@code MixinSoundPlayManager}）。
 * <p>
 * CGC 的射击/动画/枪械声音均统一经由 {@code SoundPlayManager#playClientSound} 播放，
 * 在该方法入口用 {@link SoundReplacementHooks} 解析下挂枪声音与自定义替换；
 * {@code stopMainTrackSound} 比较主轨道声音位置时使用同样的解析结果。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = SoundPlayManager.class, remap = false)
public abstract class SoundPlayManagerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @ModifyVariable(method = "playClientSound", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private ResourceLocation cgcmoverrider$replaceSoundLocation(
            ResourceLocation soundLocation,
            @Nullable ResourceLocation originalSoundLocation,
            float volume, float pitch,
            @NotNull Entity entity, boolean relative, float soundDistance,
            boolean trackEntity, int concurrencyLimit, boolean isMainTrackSound) {
        return SoundReplacementHooks.resolveSoundLocation(originalSoundLocation, entity);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "stopMainTrackSound",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/instance/assets/GunDisplayInstance;getGunSound(Ldev/xcolorful/customgun/client/api/sound/gun/GunSoundType;)Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation cgcmoverrider$resolveMainTrackSound(GunDisplayInstance instance, GunSoundType animationName) {
        ResourceLocation original = instance.getGunSound(animationName);
        return SoundReplacementHooks.resolveSoundLocation(original, Minecraft.getInstance().player);
    }
}
