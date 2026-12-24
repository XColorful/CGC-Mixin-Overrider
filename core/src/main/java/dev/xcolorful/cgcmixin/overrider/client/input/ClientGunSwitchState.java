package dev.xcolorful.cgcmixin.overrider.client.input;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.client.gui.SelectAmmoScreen;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/**
 * 客户端 F03/F04 枪械切换状态：记录服务端下发的下挂/弹种状态，处理切弹后的重切枪动画触发
 * 与下挂动画锁定时间。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientGunSwitchState {

    private static final long PENDING_DRAW_TIMEOUT_MS = 2000L;

    private static boolean lastUsingUnderBarrel = false;
    private static String lastAmmoId = "";
    private static long lockUntilMillis = 0L;
    private static String pendingAmmoDrawId = null;
    private static long pendingAmmoDrawDeadline = 0L;

    private ClientGunSwitchState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLocked() {
        return System.currentTimeMillis() < lockUntilMillis;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getLastUsingUnderBarrel() {
        return lastUsingUnderBarrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getLastAmmoId() {
        return lastAmmoId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageGunSwitchState message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getId() != message.entityId()) {
            return;
        }
        String newAmmoId = message.ammoId() == null ? "" : message.ammoId();
        boolean ammoChanged = !Objects.equals(lastAmmoId, newAmmoId);
        boolean usingChanged = lastUsingUnderBarrel != message.usingUnderBarrel();
        lastUsingUnderBarrel = message.usingUnderBarrel();
        lastAmmoId = newAmmoId;

        if (usingChanged && mc.screen instanceof SelectAmmoScreen) {
            mc.setScreen(null);
        }
        if (message.usingUnderBarrel() && message.animationLockTime() > 0.0f) {
            lockUntilMillis = System.currentTimeMillis() + (long) (message.animationLockTime() * 1000.0f);
        }
        if (ammoChanged && !usingChanged) {
            pendingAmmoDrawId = newAmmoId;
            pendingAmmoDrawDeadline = System.currentTimeMillis() + PENDING_DRAW_TIMEOUT_MS;
        }
    }

    /**
     * 客户端 tick 检查主手枪械 NBT 是否已同步到目标弹种，匹配后再触发 CGC 客户端切枪流程
     * （{@code cgc$clientDraw} 会发送 C2SMessageShooterDraw 并刷新配件修饰缓存/动画状态）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void tick(LocalPlayer player) {
        if (pendingAmmoDrawId == null) {
            return;
        }
        if (player == null || System.currentTimeMillis() > pendingAmmoDrawDeadline) {
            pendingAmmoDrawId = null;
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
        if (iGun == null) {
            pendingAmmoDrawId = null;
            return;
        }
        GunData gunData = GunExtraAmmoResolver.getGunData(mainHand);
        if (gunData == null) {
            pendingAmmoDrawId = null;
            return;
        }
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, mainHand);
        String current = currentAmmoLocation == null ? "" : currentAmmoLocation.toString();
        if (Objects.equals(current, pendingAmmoDrawId)) {
            pendingAmmoDrawId = null;
            ILocalShooterGetter.fromLocalPlayer(player).cgc$clientDraw(ItemStack.EMPTY);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        lastUsingUnderBarrel = false;
        lastAmmoId = "";
        lockUntilMillis = 0L;
        pendingAmmoDrawId = null;
        pendingAmmoDrawDeadline = 0L;
    }
}
