package dev.xcolorful.cgcmixin.overrider.client.network.message.skill;

import dev.xcolorful.cgcmixin.overrider.client.gui.FrostbiteOverlay;
import dev.xcolorful.cgcmixin.overrider.client.shake.ShakeManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSudoAction;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.api.entity.ILocalShooter;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageSudoAction {

    private static ItemStack lastDrawStack = ItemStack.EMPTY;
    private static final Set<String> WARNED = new HashSet<>();

    private _S2CMessageSudoAction() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageSudoAction message) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ILocalShooter localShooter = ILocalShooterGetter.fromLocalPlayer(player);
        switch (message.action()) {
            case REFRESH_CACHE -> ShooterGunModifierManager.postChangeEvent(player, player.getMainHandItem());
            case RELOAD -> localShooter.cgc$reload();
            case DRAW -> handleDraw(player, localShooter, message.signal());
            case STOP_SHAKE -> ShakeManager.stopTriggeredShakes();
            case SAVE_DRAW_STACK -> lastDrawStack = player.getMainHandItem().copy();
            case SHOOT -> localShooter.cgc$localShoot();
            case INSPECT -> localShooter.cgc$inspect();
            case FROSTBITE -> FrostbiteOverlay.setTime(Math.max(0, message.signal()));
            case SET_VELOCITY -> player.setDeltaMovement(message.velocityX(), message.velocityY(), message.velocityZ());
            case FORCE_SHOOT -> localShooter.cgc$localShoot();
            case MELEE_ATTACK -> localShooter.cgc$melee();
            case ROTATE -> handleRotate(player, message);
            case BIND_CAMERA, BIND_TARGET, BIND_LOCKING_TIME, BIND_CURRENT_LOCKING_TIME, HOOK ->
                    warnUnsupported(message.action());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void handleDraw(LocalPlayer player, ILocalShooter localShooter, int signal) {
        if (signal == 0) {
            localShooter.cgc$clientDraw(lastDrawStack);
        } else {
            ShooterGunModifierManager.postChangeEvent(player, player.getMainHandItem());
            GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(player.getMainHandItem());
            if (display != null && display.getAnimStateMachine() != null) {
                display.getAnimStateMachine().processContextIfExist(context ->
                        context.trigger(GunExtrasNbt.getUsingUnderBarrel(player.getMainHandItem())
                                ? "sub_transform" : "transform"));
            }
        }
        lastDrawStack = ItemStack.EMPTY;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void handleRotate(LocalPlayer player, S2CMessageSudoAction message) {
        float yaw = message.signal() == 1 ? player.getYRot() + message.yaw() : message.yaw();
        float pitch = message.signal() == 1 ? player.getXRot() + message.pitch() : message.pitch();
        player.setYRot(yaw);
        player.setXRot(Math.max(-90.0f, Math.min(90.0f, pitch)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void warnUnsupported(S2CMessageSudoAction.Action action) {
        String name = action.name().toLowerCase(Locale.ROOT);
        if (WARNED.add(name)) {
            dev.xcolorful.cgcmixin.overrider.CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider] SudoAction '{}' is not implemented in this CGC port (F14 limitation); ignored",
                    action.name());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        lastDrawStack = ItemStack.EMPTY;
        WARNED.clear();
    }
}
