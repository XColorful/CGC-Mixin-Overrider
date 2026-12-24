package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.MissileData;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 玩家状态变化跟踪器（对应上游 {@code PlayerListener.PlayerState} 的轮询部分）：
 * 处理需要跨 tick 比较的触发：主/副手与快捷栏物品变化、潜行/站立、疾跑/静止、移动/停止、跳跃、
 * 蓄力、锁定目标与 {@code ON_PLAYER_TICK}。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillPlayerTracker {

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, String>> ATTACHMENT_SNAPSHOTS = new ConcurrentHashMap<>();

    private SkillPlayerTracker() {
    }

    private static final class State {
        Vec3 lastPos;
        boolean lastSprinting;
        boolean lastMoving;
        boolean lastJumping;
        boolean lastCrouching;
        boolean lastChargeActive;
        boolean lastAiming;
        @Nullable Entity lockingTarget;
        @Nullable Entity lockedCompleteTarget;
        ItemStack lastMainItem = ItemStack.EMPTY;
        ItemStack lastOffItem = ItemStack.EMPTY;
        ItemStack[] lastHotbar = new ItemStack[9];

        State(ServerPlayer player) {
            this.lastPos = player.position();
            for (int i = 0; i < this.lastHotbar.length; i++) {
                this.lastHotbar[i] = ItemStack.EMPTY;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerLoggedIn(ServerPlayer player) {
        State state = new State(player);
        STATES.put(player.getUUID(), state);
        ATTACHMENT_SNAPSHOTS.remove(player.getUUID());
        snapshotAttachments(player);
        SkillManager.trigger(TriggerType.ON_MAIN_HAND, new SkillContext(player));
        SkillManager.trigger(TriggerType.ON_OFF_HAND, new SkillContext(player));
        for (int i = 0; i < 9; i++) {
            SkillManager.trigger(TriggerType.ON_HOT_BAR, new SkillContext(player), i);
        }
        state.lastMainItem = player.getMainHandItem().copy();
        state.lastOffItem = player.getOffhandItem().copy();
        for (int i = 0; i < 9; i++) {
            state.lastHotbar[i] = player.getInventory().getItem(i).copy();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerLoggedOut(ServerPlayer player) {
        STATES.remove(player.getUUID());
        ATTACHMENT_SNAPSHOTS.remove(player.getUUID());
        SkillManager.onPlayerLoggedOut(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetPlayer(ServerPlayer player) {
        STATES.put(player.getUUID(), new State(player));
        ATTACHMENT_SNAPSHOTS.remove(player.getUUID());
        snapshotAttachments(player);
        SkillManager.resetPlayer(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        STATES.clear();
        ATTACHMENT_SNAPSHOTS.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerTick(ServerPlayer player) {
        State state = STATES.computeIfAbsent(player.getUUID(), key -> new State(player));
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ShooterProperty property = shooter == null ? null : shooter.cgc$getShooterProperty();

        if (property != null) {
            boolean chargeActive = property.chargeProgress > 0.0f;
            if (chargeActive && !state.lastChargeActive) {
                SkillManager.trigger(TriggerType.ON_CHARGE, new SkillContext(player));
            } else if (!chargeActive && state.lastChargeActive) {
                SkillManager.triggerReverse(TriggerType.ON_CHARGE, new SkillContext(player));
            }
            state.lastChargeActive = chargeActive;
        }

        boolean crouching = player.isCrouching();
        if (crouching && !state.lastCrouching) {
            SkillManager.triggerReverse(TriggerType.ON_STAND, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_CROUCH, new SkillContext(player));
        } else if (!crouching && state.lastCrouching) {
            SkillManager.triggerReverse(TriggerType.ON_CROUCH, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_STAND, new SkillContext(player));
        }
        state.lastCrouching = crouching;

        Vec3 pos = player.position();
        boolean moving = pos.distanceToSqr(state.lastPos) > 0.01;
        boolean sprinting = player.isSprinting();
        boolean jumping = !player.onGround() && player.getDeltaMovement().y > 0.0;

        if (jumping && !state.lastJumping) {
            SkillManager.trigger(TriggerType.ON_JUMP, new SkillContext(player));
        }
        state.lastJumping = jumping;

        if (sprinting && !state.lastSprinting) {
            SkillManager.triggerReverse(TriggerType.ON_STOP_SPRINT, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_SPRINT, new SkillContext(player));
        } else if (!sprinting && state.lastSprinting) {
            SkillManager.triggerReverse(TriggerType.ON_SPRINT, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_STOP_SPRINT, new SkillContext(player));
        }
        state.lastSprinting = sprinting;

        if (moving && !state.lastMoving) {
            SkillManager.triggerReverse(TriggerType.ON_STOP_MOVE, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_MOVE, new SkillContext(player));
        } else if (!moving && state.lastMoving) {
            SkillManager.triggerReverse(TriggerType.ON_MOVE, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_STOP_MOVE, new SkillContext(player));
        }
        state.lastMoving = moving;
        state.lastPos = pos;

        updateLocking(player, state);
        updateHands(player, state);

        if (property != null) {
            updateAim(property, state, player);
        }
        SkillManager.trigger(TriggerType.ON_PLAYER_TICK, new SkillContext(player));
    }

    private static void updateAim(ShooterProperty property, State state, ServerPlayer player) {
        boolean aiming = property.isAiming;
        // AIM 状态也由 ShooterSwitchAimEvent 触发；这里仅在事件缺失时兜底，通过状态标记避免重复。
        if (aiming && !state.lastAiming) {
            state.lastAiming = true;
            SkillManager.trigger(TriggerType.ON_AIM, new SkillContext(player));
        } else if (!aiming && state.lastAiming) {
            state.lastAiming = false;
            SkillManager.triggerReverse(TriggerType.ON_AIM, new SkillContext(player));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onAimEvent(ServerPlayer player, boolean aiming) {
        State state = STATES.computeIfAbsent(player.getUUID(), key -> new State(player));
        if (aiming) {
            if (!state.lastAiming) {
                state.lastAiming = true;
                SkillManager.trigger(TriggerType.ON_AIM, new SkillContext(player));
            }
        } else if (state.lastAiming) {
            state.lastAiming = false;
            SkillManager.triggerReverse(TriggerType.ON_AIM, new SkillContext(player));
        }
    }

    private static void updateLocking(ServerPlayer player, State state) {
        Entity current = MissileManager.getLockingTarget(player);
        if (current != state.lockingTarget) {
            Entity previous = state.lockingTarget;
            state.lockingTarget = current;
            state.lockedCompleteTarget = null;
            if (previous != null) {
                SkillManager.triggerReverse(TriggerType.ON_LOCKING_TARGET, new SkillContext(player).setTarget(previous));
            }
            if (current != null) {
                SkillManager.trigger(TriggerType.ON_LOCKING_TARGET, new SkillContext(player).setTarget(current));
            }
        }
        if (current != null && state.lockedCompleteTarget != current) {
            BulletExtraHolder extras = MissileManager.getMainHandBulletExtras(player);
            MissileData missileData = extras == null ? null : extras.missileData();
            if (missileData != null && missileData.isMissile()
                    && MissileManager.getLockingTime(player) >= missileData.lockingTime()) {
                state.lockedCompleteTarget = current;
                SkillManager.trigger(TriggerType.ON_COMPLETE_LOCKING_TARGET,
                        new SkillContext(player).setTarget(current));
            }
        }
    }

    private static void updateHands(ServerPlayer player, State state) {
        ItemStack currentMain = player.getMainHandItem();
        boolean currentMainGun = isGun(currentMain);
        boolean lastMainGun = isGun(state.lastMainItem);
        if (currentMainGun && !sameGun(currentMain, state.lastMainItem)) {
            SkillManager.triggerReverse(TriggerType.ON_MAIN_HAND, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_MAIN_HAND, new SkillContext(player));
            state.lastMainItem = currentMain.copy();
        } else if (!currentMainGun && lastMainGun) {
            SkillManager.triggerReverse(TriggerType.ON_MAIN_HAND, new SkillContext(player));
            state.lastMainItem = currentMain.copy();
        }

        ItemStack currentOff = player.getOffhandItem();
        boolean currentOffGun = isGun(currentOff);
        boolean lastOffGun = isGun(state.lastOffItem);
        if (currentOffGun && !sameGun(currentOff, state.lastOffItem)) {
            SkillManager.triggerReverse(TriggerType.ON_OFF_HAND, new SkillContext(player));
            SkillManager.trigger(TriggerType.ON_OFF_HAND, new SkillContext(player));
            state.lastOffItem = currentOff.copy();
        } else if (!currentOffGun && lastOffGun) {
            SkillManager.triggerReverse(TriggerType.ON_OFF_HAND, new SkillContext(player));
            state.lastOffItem = currentOff.copy();
        }

        for (int i = 0; i < 9; i++) {
            ItemStack current = player.getInventory().getItem(i);
            ItemStack last = state.lastHotbar[i];
            boolean currentGun = isGun(current);
            boolean lastGun = isGun(last);
            if (currentGun && !sameGun(current, last)) {
                SkillManager.triggerReverse(TriggerType.ON_HOT_BAR, new SkillContext(player), i);
                SkillManager.trigger(TriggerType.ON_HOT_BAR, new SkillContext(player), i);
                state.lastHotbar[i] = current.copy();
            } else if (!currentGun && lastGun) {
                SkillManager.triggerReverse(TriggerType.ON_HOT_BAR, new SkillContext(player), i);
                state.lastHotbar[i] = current.copy();
            }
        }
    }

    private static boolean isGun(ItemStack stack) {
        return !stack.isEmpty() && IGunGetter.fromItemStack(stack) != null;
    }

    private static boolean sameGun(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameTags(first, second);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void snapshotAttachments(ServerPlayer player) {
        Map<String, String> snapshot = new LinkedHashMapWrapper().map;
        for (var category : dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory.values()) {
            if (category == dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory.NONE) {
                continue;
            }
            var iGun = IGunGetter.fromItemStack(player.getMainHandItem());
            if (iGun == null) {
                snapshot.put(category.name(), "");
                continue;
            }
            var location = iGun.getAttachmentLocation(player.getMainHandItem(), category);
            snapshot.put(category.name(), location == null
                    ? "" : location.toString());
        }
        ATTACHMENT_SNAPSHOTS.put(player.getUUID(), snapshot);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onAttachmentCacheEvent(ServerPlayer player) {
        Map<String, String> previous = ATTACHMENT_SNAPSHOTS.get(player.getUUID());
        Map<String, String> current = new java.util.LinkedHashMap<>();
        var iGun = IGunGetter.fromItemStack(player.getMainHandItem());
        for (var category : dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory.values()) {
            if (category == dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory.NONE) {
                continue;
            }
            if (iGun == null) {
                current.put(category.name(), "");
                continue;
            }
            var location = iGun.getAttachmentLocation(player.getMainHandItem(), category);
            current.put(category.name(), location == null ? "" : location.toString());
        }
        ATTACHMENT_SNAPSHOTS.put(player.getUUID(), current);
        if (previous == null) {
            return;
        }
        for (Map.Entry<String, String> entry : current.entrySet()) {
            String previousId = previous.getOrDefault(entry.getKey(), "");
            String currentId = entry.getValue();
            if (!previousId.equals(currentId)) {
                SkillManager.trigger(TriggerType.ON_CHANGE_ATTACHMENT,
                        new SkillContext(player).setAttachmentChange(
                                previousId.isEmpty() ? null : previousId,
                                currentId.isEmpty() ? null : currentId));
                return;
            }
        }
    }

    private static final class LinkedHashMapWrapper {
        final Map<String, String> map = new java.util.LinkedHashMap<>();
    }
}
