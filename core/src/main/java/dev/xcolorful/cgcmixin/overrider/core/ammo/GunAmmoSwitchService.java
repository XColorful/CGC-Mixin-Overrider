package dev.xcolorful.cgcmixin.overrider.core.ammo;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmo;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.SwitchAmmoCondition;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.TriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F03 服务端切弹逻辑（对应上游 {@code C2SSwitchAmmoImpl#setAmmoType}）。
 * <p>
 * 与 CGC 换弹/卸弹流程联动：按旧弹种卸载旧弹药（受 {@code returnAmmoAllTypeCreativeAmmoBox}
 * 与全能创造弹药箱控制），写回 {@code Extras.ExtraAmmo}，刷新配件修饰缓存并下发 S2C 状态。
 * CGC 默认创造模式仍消耗弹匣子弹，因此创造模式切弹后按新弹种补满弹匣（需要时补 1 发枪管弹），
 * 与原版上游“创造模式清空弹匣”存在差异，见分支记录。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunAmmoSwitchService {

    private GunAmmoSwitchService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean switchAmmo(ServerPlayer player, ResourceLocation ammoLocation) {
        return switchAmmo(player, ammoLocation, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean switchAmmo(ServerPlayer player, @Nullable ResourceLocation ammoLocation, boolean bypassCondition) {
        if (player == null || ammoLocation == null) {
            return false;
        }
        SkillManager.trigger(TriggerType.REQUEST_CHANGE_AMMO,
                new SkillContext(player).setRequestedAmmoLocation(ammoLocation));
        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return false;
        }
        GunData gunData = GunExtraAmmoResolver.getGunData(gunItem);
        if (gunData == null) {
            return false;
        }
        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ShooterProperty shooterProperty = iLivingShooter.cgc$getShooterProperty();
        if (shooterProperty.reloadStateType.isReloading() || shooterProperty.isBolting) {
            return false;
        }
        var previousAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, gunItem);
        if (previousAmmoLocation != null && previousAmmoLocation.equals(ammoLocation)) {
            return false;
        }
        if (!GunExtraAmmoResolver.isValidAmmoLocation(gunData, gunItem, ammoLocation)) {
            return false;
        }

        int previousMagAmmo = iGun.getMagAmmoCount(gunItem);
        SwitchAmmoCondition switchCondition = GunExtraAmmoResolver.getSwitchAmmoCondition(gunData, gunItem);
        if (!bypassCondition && switchCondition != SwitchAmmoCondition.NONE) {
            if (switchCondition == SwitchAmmoCondition.NOT_FULL) {
                int maxAmmo = iGun.getMagAmmoLimit(gunItem);
                if (previousMagAmmo >= maxAmmo) {
                    return false;
                }
            } else if (switchCondition == SwitchAmmoCondition.EMPTY) {
                if (previousMagAmmo > 0
                        || (gunData.getBoltType() != BoltType.OPEN_BOLT && iGun.hasBarrelAmmo(gunItem))) {
                    return false;
                }
            }
        }

        GunAmmoInventory.Result stock = GunAmmoInventory.countAmmo(player, ammoLocation);
        if (!player.isCreative() && stock.amount() <= 0) {
            return false;
        }
        boolean returnOldAmmo = !stock.allTypeCreative() || ServerConfig.getReturnAmmoAllTypeCreativeAmmoBox();

        if (returnOldAmmo) {
            iGun.unloadAmmo(player, gunItem);
        }
        iGun.setMagAmmoCount(gunItem, 0);

        int oldBarrelAmmo = iGun.getBarrelAmmoCount(gunItem);
        if (oldBarrelAmmo > 0) {
            iGun.setBarrelAmmoCount(gunItem, 0);
            if (returnOldAmmo && !player.isCreative()
                    && previousAmmoLocation != null && !previousAmmoLocation.equals(ResourceTag.NULL_LOCATION)
                    && gunData.getBoltType() != BoltType.OPEN_BOLT) {
                ItemStack ammoItem = AmmoBuilder.create(ModItems.AMMO.get())
                        .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, previousAmmoLocation)
                        .setProperty(AmmoProperty.AMMO_COUNT, Integer.class, 1)
                        .build();
                if (!player.getInventory().add(ammoItem)) {
                    player.drop(ammoItem, false);
                }
            }
        }

        if (ammoLocation.equals(gunData.getAmmoLocation())) {
            GunExtrasNbt.setCurrentExtraAmmoLocation(gunItem, null);
        } else {
            GunExtrasNbt.setCurrentExtraAmmoLocation(gunItem, ammoLocation);
        }

        if (player.isCreative()) {
            int newMagLimit = iGun.getMagAmmoLimit(gunItem);
            if (newMagLimit > 0) {
                iGun.setMagAmmoCount(gunItem, newMagLimit);
            }
            if (gunData.getBoltType().useBarrelAmmo()) {
                iGun.setBarrelAmmoCount(gunItem, 1);
            }
        }

        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        player.inventoryMenu.broadcastChanges();
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, gunItem);
        SendUtils.sendMessageToPlayer(player, new S2CMessageGunSwitchState(
                player.getId(),
                GunExtrasNbt.getUsingUnderBarrel(gunItem),
                currentAmmoLocation == null ? "" : currentAmmoLocation.toString(),
                0.0f));

        GunExtraAmmo targetEntry = GunExtraAmmoResolver.getExtraAmmo(gunData, gunItem, ammoLocation, true);
        OverriderEventBus.post(new GunAmmoSwitchEvent(
                player,
                gunItem,
                previousAmmoLocation,
                ammoLocation,
                targetEntry != null && targetEntry.isAutoModelControl(),
                targetEntry != null ? targetEntry.getChangeModelDelay() : 0.0f));

        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] switch ammo player={} from={} to={} stock={} allTypeCreative={}",
                player.getGameProfile().getName(), previousAmmoLocation, ammoLocation, stock.amount(), stock.allTypeCreative());
        return true;
    }
}
