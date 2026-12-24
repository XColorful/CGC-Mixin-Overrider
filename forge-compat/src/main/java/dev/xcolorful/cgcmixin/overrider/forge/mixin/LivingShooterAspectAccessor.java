package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAspect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问 CGC {@link LivingShooterAspect} 的 {@code livingShooter} 受保护字段。
 * <p>
 * 子类 Mixin 无法通过 {@code @Shadow} 定位父类字段（Mixin AP 不会解析继承字段），故使用访问器 Mixin。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterAspect.class, remap = false)
public interface LivingShooterAspectAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("livingShooter")
    LivingEntity cgcmoverrider$getLivingShooter();

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("shooterProperty")
    ShooterProperty cgcmoverrider$getShooterProperty();
}
