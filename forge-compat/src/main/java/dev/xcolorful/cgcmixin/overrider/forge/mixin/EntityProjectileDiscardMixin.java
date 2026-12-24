package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletBallisticsHandler;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@code Entity#remove} 入口检测枪射物移除：服务端以 {@code DISCARDED} 原因移除时发布
 * {@code ON_BULLET_DISCARD} 并清理运行时状态（对应上游 {@code onDiscard}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Entity.class)
public abstract class EntityProjectileDiscardMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "remove", at = @At("HEAD"))
    private void cgcmoverrider$onRemove(Entity.RemovalReason reason, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof IGunProjectile && !self.level().isClientSide()) {
            BulletBallisticsHandler.onProjectileRemoved(self, reason);
        }
    }
}
