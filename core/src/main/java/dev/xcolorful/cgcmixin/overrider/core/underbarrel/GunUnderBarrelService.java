package dev.xcolorful.cgcmixin.overrider.core.underbarrel;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.UnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageGunSwitchState;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * F04 服务端主枪/下挂枪切换：校验握把下挂、换弹/拉栓状态，写入 {@code UsingUnderBarrel}，
 * 取消瞄准并重置射手动作状态，刷新配件缓存并广播物品 NBT/切换状态。
 * <p>
 * CGC 后续的 {@code IGunOperator} 动作与 {@code GunItem} 属性访问通过覆写的
 * {@code getGunLocation}/{@code getGunDisplayLocation} 自动路由到 {@link GunUnderBarrelState}。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunUnderBarrelService {

    private GunUnderBarrelService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean switchUnderBarrel(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        return setUsingUnderBarrel(player, !GunUnderBarrelResolver.isUsingUnderBarrel(player.getMainHandItem()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean setUsingUnderBarrel(ServerPlayer player, boolean usingUnderBarrel) {
        if (player == null) {
            return false;
        }
        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return false;
        }
        boolean currentlyUsing = GunUnderBarrelResolver.isUsingUnderBarrel(gunItem);
        if (currentlyUsing == usingUnderBarrel) {
            return false;
        }
        UnderBarrel underBarrel = GunUnderBarrelResolver.getValidUnderBarrel(gunItem);
        if (usingUnderBarrel && underBarrel == null) {
            return false;
        }
        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ShooterProperty shooterProperty = iLivingShooter.cgc$getShooterProperty();
        if (shooterProperty.reloadStateType.isReloading() || shooterProperty.isBolting) {
            return false;
        }
        if (shooterProperty.isAiming) {
            iLivingShooter.cgc$aim(false);
        }
        GunExtrasNbt.setUsingUnderBarrel(gunItem, usingUnderBarrel);
        if (usingUnderBarrel && underBarrel != null) {
            GunUnderBarrelState.ensureInitialized(gunItem, underBarrel);
        }
        shooterProperty.resetProperty();
        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        player.inventoryMenu.broadcastChanges();

        GunData activeGunData = GunUnderBarrelResolver.getActiveGunData(gunItem);
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(activeGunData, gunItem);
        float animationLockTime = usingUnderBarrel && underBarrel != null
                ? Math.max(0.0f, underBarrel.animationLockTime()) : 0.0f;
        SendUtils.sendMessageToPlayer(player, new S2CMessageGunSwitchState(
                player.getId(),
                usingUnderBarrel,
                currentAmmoLocation == null ? "" : currentAmmoLocation.toString(),
                animationLockTime));
        OverriderEventBus.post(new UnderBarrelSwitchEvent(
                player, gunItem, usingUnderBarrel,
                usingUnderBarrel && underBarrel != null ? underBarrel.gunLocation() : null));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] switch underbarrel player={} using={} gun={} underBarrelGun={} animationLockTime={}",
                player.getGameProfile().getName(),
                usingUnderBarrel,
                GunUnderBarrelResolver.getActiveGunLocation(gunItem),
                underBarrel != null ? underBarrel.gunLocation() : null,
                animationLockTime);
        return true;
    }
}
