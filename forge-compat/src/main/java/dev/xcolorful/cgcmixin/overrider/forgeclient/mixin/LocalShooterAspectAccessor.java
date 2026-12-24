package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAspect;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问 CGC {@link LocalShooterAspect} 的受保护字段，供客户端 F11/F15 Mixin 读取本地玩家状态。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterAspect.class, remap = false)
public interface LocalShooterAspectAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("localShooter")
    LocalPlayer cgcmoverrider$getLocalShooter();

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("localShooterProperty")
    LocalShooterProperty cgcmoverrider$getLocalShooterProperty();
}
