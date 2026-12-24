package dev.xcolorful.cgcmixin.overrider.core.flashlight;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageFlashlightState;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.TriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * F22 服务端手电筒开关（对应上游 {@code C2SActionKey.Action.FLASHLIGHT}）：
 * 写入 {@code Extras.Flashlight}，刷新配件修饰缓存与物品同步，下发 S2C 状态并触发
 * {@code ON_SWITCH_FLASHLIGHT} 技能触发器。服务端不校验配件是否存在手电筒配置，
 * 与上游保持一致；无 flashlight 配件时客户端不渲染。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightService {

    private FlashlightService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean toggleFlashlight(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        return setFlashlight(player, !GunExtrasNbt.getFlashlight(player.getMainHandItem()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean setFlashlight(ServerPlayer player, boolean enabled) {
        if (player == null) {
            return false;
        }
        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return false;
        }
        if (GunExtrasNbt.getFlashlight(gunItem) == enabled) {
            return false;
        }
        GunExtrasNbt.setFlashlight(gunItem, enabled);
        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        player.inventoryMenu.broadcastChanges();
        SendUtils.sendMessageToPlayer(player, new S2CMessageFlashlightState(player.getId(), enabled));
        OverriderEventBus.post(new FlashlightSwitchEvent(player, gunItem, enabled));
        SkillManager.trigger(TriggerType.ON_SWITCH_FLASHLIGHT, new SkillContext(player));
        var attachmentLocation = FlashlightResolver.getFlashlightLocation(gunItem);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] switch flashlight player={} enabled={} gun={} attachment={}",
                player.getGameProfile().getName(), enabled, iGun.getGunLocation(gunItem), attachmentLocation);
        return true;
    }
}
