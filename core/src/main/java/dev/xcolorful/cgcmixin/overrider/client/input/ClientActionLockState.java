package dev.xcolorful.cgcmixin.overrider.client.input;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * F15 客户端动作锁状态（对应上游 {@code KeyInputs} 中的 synchronizedActionLocks/revision）。
 * <p>
 * 由 {@code _S2CMessageActionLockState} 更新，退出世界时重置；锁刚生效时立即取消本地瞄准/换弹。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientActionLockState {

    private static Set<ActionLockAction> lockedActions = EnumSet.noneOf(ActionLockAction.class);
    private static long revision = -1L;

    private ClientActionLockState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLocked(ActionLockAction action) {
        return lockedActions.contains(action);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Set<ActionLockAction> getLockedActions() {
        return Collections.unmodifiableSet(lockedActions);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getRevision() {
        return revision;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(Set<ActionLockAction> actions, long newRevision) {
        if (newRevision <= revision) {
            return;
        }
        Set<ActionLockAction> old = lockedActions;
        revision = newRevision;
        lockedActions = actions.isEmpty()
                ? EnumSet.noneOf(ActionLockAction.class)
                : EnumSet.copyOf(actions);

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (!old.contains(ActionLockAction.AIM) && lockedActions.contains(ActionLockAction.AIM)) {
            ILocalShooterGetter.fromLocalPlayer(player).cgc$aim(false);
        }
        if (!old.contains(ActionLockAction.RELOAD) && lockedActions.contains(ActionLockAction.RELOAD)) {
            cancelActiveReload(player);
        }
        if (lockedActions.contains(ActionLockAction.SPRINT)) {
            player.setSprinting(false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        lockedActions = EnumSet.noneOf(ActionLockAction.class);
        revision = -1L;
    }

    private static void cancelActiveReload(LocalPlayer player) {
        try {
            Field field = LocalPlayer.class.getDeclaredField("cgc$localReload");
            field.setAccessible(true);
            Object value = field.get(player);
            if (value instanceof LocalShooterReload localReload) {
                localReload.cancelReload();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            CgcmOverrider.LOGGER.debug("Failed to access CGC LocalPlayer reload state for action lock", e);
        }
    }
}
