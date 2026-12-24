package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.projectile.IGunProjectileGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 弹药相关表达式变量（对应上游 {@code AmmoVariables}）：
 * {@code RequestedAmmoId} 读取切弹请求上下文携带的目标弹种，{@code BulletAmmoId} 读取当前弹丸实际弹药 ID。
 */
@NeedHumanReview
@PureAiGenerated
public final class AmmoVariables {

    private AmmoVariables() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue requestedAmmoId(SkillContext context, @Nullable Entity target) {
        var ammoLocation = context.getRequestedAmmoLocation();
        return ExpressionValue.of(ammoLocation == null ? "" : ammoLocation.toString());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue bulletAmmoId(SkillContext context, @Nullable Entity target) {
        Entity bullet = context.getBullet();
        if (bullet == null) {
            return ExpressionValue.of("");
        }
        IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
        if (projectile == null) {
            return ExpressionValue.of("");
        }
        var ammoLocation = projectile.getAmmoLocation(bullet);
        return ExpressionValue.of(ammoLocation == null || ammoLocation.equals(ResourceTag.NULL_LOCATION) ? "" : ammoLocation.toString());
    }
}
