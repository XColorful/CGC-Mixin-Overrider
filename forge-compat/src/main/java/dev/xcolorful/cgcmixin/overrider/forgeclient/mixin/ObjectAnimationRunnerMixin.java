package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.animation.AnimationSpeedAccess;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.ObjectAnimationRunner;
import dev.xcolorful.customgun.client.animation.ObjectAnimationSoundChannel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F25 对象动画运行器速度扩展（对应上游 {@code MixinObjectAnimationRunner}）：
 * 缩放动画进度增量，并按同一速度倍率调整动画音效音高。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ObjectAnimationRunner.class, remap = false)
public abstract class ObjectAnimationRunnerMixin implements AnimationSpeedAccess {

    @Unique
    private float cgcmoverrider$animationSpeed = 1.0f;

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$setAnimationSpeed(float speed) {
        this.cgcmoverrider$animationSpeed = speed;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public float cgcmoverrider$getAnimationSpeed() {
        return this.cgcmoverrider$animationSpeed;
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyVariable(method = "update", at = @At("STORE"), name = "alphaProgress", remap = false)
    private long cgcmoverrider$modifyProgress(long alphaProgress) {
        return (long) (alphaProgress * this.cgcmoverrider$animationSpeed);
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyArg(method = "updateSoundOnly",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/animation/ObjectAnimationRunner;updateProgress(J)V"),
            remap = false)
    private long cgcmoverrider$modifySoundOnlyProgress(long progress) {
        return (long) (progress * this.cgcmoverrider$animationSpeed);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "update",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/animation/ObjectAnimationSoundChannel;playSound(DDLnet/minecraft/world/entity/Entity;IFF)V"),
            remap = false)
    private void cgcmoverrider$invokePlaySound(ObjectAnimationSoundChannel instance, double from, double to,
                                               Entity entity, int distance, float volume, float pitch) {
        instance.playSound(from, to, entity, distance, volume, pitch * this.cgcmoverrider$animationSpeed);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "updateSoundOnly",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/animation/ObjectAnimationSoundChannel;playSound(DDLnet/minecraft/world/entity/Entity;IFF)V"),
            remap = false)
    private void cgcmoverrider$invokePlaySoundOnly(ObjectAnimationSoundChannel instance, double from, double to,
                                                   Entity entity, int distance, float volume, float pitch) {
        instance.playSound(from, to, entity, distance, volume, pitch * this.cgcmoverrider$animationSpeed);
    }
}
