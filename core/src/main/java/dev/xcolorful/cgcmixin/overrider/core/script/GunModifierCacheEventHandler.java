package dev.xcolorful.cgcmixin.overrider.core.script;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterGunModifierCacheEvent;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAdsModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IRpmModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 在 CGC 枪械属性缓存刷新事件中把 F11 NBT 乘数叠乘进 {@code ShooterGunModifierCache}：
 * RPM 与 ADS（瞄准时间）通过缓存值缩放，供双端脚本与射击/瞄准流程读取。
 * <p>
 * 散布、跳跃散布与后坐力按当前射击状态动态计算，不写入静态缓存，分别由
 * {@code GunAttackManagerMixin} 与 {@code GunCameraHelperMixin} 在消费点叠乘。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunModifierCacheEventHandler implements ICustomEventHandler {

    private static final GunModifierCacheEventHandler INSTANCE = new GunModifierCacheEventHandler();

    private GunModifierCacheEventHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunModifierCacheEventHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-gun-modifier-cache";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType type, ICustomEvent event) {
        if (type != CustomEventType.SHOOTER_GUN_MODIFIER_CACHE_EVENT || !(event instanceof ShooterGunModifierCacheEvent cacheEvent)) {
            onReceiveWrongEvent(type);
            return;
        }
        @Nullable LivingEntity shooter = cacheEvent.getLivingShooter();
        ItemStack gunItem = cacheEvent.getGunItem();
        ShooterGunModifierCache cache = cacheEvent.getCache();

        Integer rpm = IRpmModifier.getValue(cache, AttachmentModifierType.RPM);
        if (rpm != null) {
            float modifier = GunExtrasNbt.getRpmModifier(shooter, gunItem);
            if (modifier != 1.0f && Float.isFinite(modifier) && modifier > 0.0f) {
                int modifiedRpm = (int) (rpm * modifier);
                modifiedRpm = Math.max(1, Math.min(1200, modifiedRpm));
                IRpmModifier.setValue(cache, AttachmentModifierType.RPM, modifiedRpm);
            }
        }

        Float aimTime = IAdsModifier.getValue(cache, AttachmentModifierType.ADS);
        if (aimTime != null) {
            float modifier = GunExtrasNbt.getAimTimeModifier(shooter, gunItem);
            if (modifier != 1.0f && Float.isFinite(modifier) && modifier > 0.0f) {
                IAdsModifier.setValue(cache, AttachmentModifierType.ADS, aimTime * modifier);
            }
        }
    }
}
