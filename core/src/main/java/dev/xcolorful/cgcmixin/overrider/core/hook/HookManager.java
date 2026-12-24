package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookData;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookType;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hook.S2CMessageHook;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务端钩爪连接管理（对应上游 TaCZ Arcana {@code HookManager}）：维护实体/方块连接，
 * 按 {@code hook.type} 与 {@code hook.force} 拉拽玩家或生物，并在距离超限、失去视线、
 * 目标死亡/消失、接触目标或主动释放时断开连接并同步客户端。
 * <p>
 * 每个服务端 tick 由 {@link HookTickHandler} 推进；连接建立/断开时通过
 * {@link S2CMessageHook} 广播，同时通过 Overrider 事件总线发布 {@link HookEvent}。
 */
@NeedHumanReview
@PureAiGenerated
public final class HookManager {

    private static final double INFLATE_AMOUNT = 2.0;
    private static final double DAMPING_DISTANCE = 6.0;
    private static final double PULL_SMOOTHNESS = 0.25;
    private static final int BOTTOM_CHECK_DELAY = 10;

    private static final List<HookEntity> HOOK_ENTITIES = new ArrayList<>();
    private static final List<HookBlock> HOOK_BLOCKS = new ArrayList<>();

    private HookManager() {
    }

    /**
     * 建立钩爪到生物的连接（对应上游 {@code addHook(EntityKineticBullet, LivingEntity, LivingEntity, HookData)}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void addHook(@Nullable Entity bullet, LivingEntity from, LivingEntity to, HookData hookData) {
        if (from.level().isClientSide() || !from.isAlive() || !to.isAlive()) {
            return;
        }
        HOOK_ENTITIES.add(new HookEntity(from, to, hookData));
        broadcast(from, new HookInstance(HookInstance.Type.ATTACH_ENTITY, from.getId(), to.getId(), Vec3.ZERO, hookData));
        OverriderEventBus.post(new HookEvent(HookTriggerType.ON_HOOK_ATTACH_ENTITY,
                from, to, null, bullet, hookData));
    }

    /**
     * 建立钩爪到方块的连接（对应上游 {@code addHook(EntityKineticBullet, LivingEntity, BlockHitResult, HookData)}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void addHook(@Nullable Entity bullet, LivingEntity from, BlockHitResult hitResult, HookData hookData) {
        if (from.level().isClientSide() || !from.isAlive()) {
            return;
        }
        BlockHitResult immutableHit = new BlockHitResult(hitResult.getLocation(),
                hitResult.getDirection(), hitResult.getBlockPos().immutable(), hitResult.isInside());
        HookBlock hook = new HookBlock(from, immutableHit.getBlockPos(), immutableHit.getLocation(),
                hookData, immutableHit);
        HOOK_BLOCKS.add(hook);
        broadcast(from, new HookInstance(HookInstance.Type.ATTACH_BLOCK, from.getId(), 0,
                immutableHit.getLocation(), hookData));
        OverriderEventBus.post(new HookEvent(HookTriggerType.ON_HOOK_ATTACH_BLOCK,
                from, null, immutableHit, bullet, hookData));
    }

    /**
     * 主动释放指定实体发出的全部钩爪（对应上游 {@code RELEASE_HOOK}）；断开同步与事件在下一服务端 tick 处理。
     *
     * @return 本次标记为释放的连接数量
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int release(LivingEntity from) {
        int released = 0;
        for (HookEntity hook : HOOK_ENTITIES) {
            if (hook.from == from && !hook.removed) {
                hook.removed = true;
                released++;
            }
        }
        for (HookBlock hook : HOOK_BLOCKS) {
            if (hook.from == from && !hook.removed) {
                hook.removed = true;
                released++;
            }
        }
        return released;
    }

    /**
     * 服务端 tick 更新所有钩爪连接，失效连接会被移除、通知客户端并发布断开事件。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        if (HOOK_ENTITIES.isEmpty() && HOOK_BLOCKS.isEmpty()) {
            return;
        }
        for (HookEntity hook : new ArrayList<>(HOOK_ENTITIES)) {
            if (hook.update()) {
                continue;
            }
            HOOK_ENTITIES.remove(hook);
            broadcast(hook.from, new HookInstance(HookInstance.Type.DETACH_ENTITY,
                    hook.from.getId(), hook.to.getId(), Vec3.ZERO, hook.hookData));
            OverriderEventBus.post(new HookEvent(HookTriggerType.ON_HOOK_DETACH_ENTITY,
                    hook.from, hook.to, null, null, hook.hookData));
        }
        for (HookBlock hook : new ArrayList<>(HOOK_BLOCKS)) {
            if (hook.update()) {
                continue;
            }
            HOOK_BLOCKS.remove(hook);
            broadcast(hook.from, new HookInstance(HookInstance.Type.DETACH_BLOCK,
                    hook.from.getId(), 0, hook.to, hook.hookData));
            OverriderEventBus.post(new HookEvent(HookTriggerType.ON_HOOK_DETACH_BLOCK,
                    hook.from, null, hook.blockHitResult, null, hook.hookData));
        }
    }

    /**
     * 服务端停止时清空全部连接（不补发断开包）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        HOOK_ENTITIES.clear();
        HOOK_BLOCKS.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getActiveHookCount() {
        return HOOK_ENTITIES.size() + HOOK_BLOCKS.size();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void broadcast(LivingEntity from, HookInstance hook) {
        SendUtils.sendMessageToNearbyPlayersAndSelf(from, new S2CMessageHook(hook));
    }

    /**
     * 按距离平滑拉拽实体（对应上游 {@code applyScaledPullForce}）：近距离横向阻尼，
     * 否则以 {@code maxForce * clamp(distance / 6, 0, 1)} 为目标速度平滑逼近，并限制纵向力。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void applyScaledPullForce(LivingEntity entity, Vec3 targetPosition, double maxForce) {
        Vec3 deltaVec = targetPosition.subtract(entity.position());
        double distance = deltaVec.length();
        if (distance < INFLATE_AMOUNT) {
            setSyncedMovement(entity, entity.getDeltaMovement().multiply(0.1, 1.0, 0.1));
            return;
        }
        double dampingFactor = Mth.clamp(distance / DAMPING_DISTANCE, 0.0, 1.0);
        Vec3 pullDirection = deltaVec.normalize();
        Vec3 targetVelocity = pullDirection.scale(maxForce * dampingFactor);
        Vec3 requiredChange = targetVelocity.subtract(entity.getDeltaMovement());
        Vec3 pullForce = requiredChange.scale(PULL_SMOOTHNESS);
        double finalForceY = Mth.clamp(pullForce.y, -0.5, 0.5);
        Vec3 newMovement = entity.getDeltaMovement().add(pullForce.x, finalForceY, pullForce.z);
        setSyncedMovement(entity, newMovement);
    }

    /**
     * 写入速度并标记实体速度同步（原版 {@code hurtMarked} 由 {@code ServerEntity} 下发
     * {@code ClientboundSetEntityMotionPacket}，玩家与普通实体均适用）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void setSyncedMovement(LivingEntity entity, Vec3 movement) {
        entity.setDeltaMovement(movement);
        entity.hasImpulse = true;
        entity.hurtMarked = true;
    }

    /**
     * 检查 {@code checkingEntity} 到 {@code targetEntity} 视线（对应上游 {@code checkEntityLineOfSight}）：
     * 前 10 tick 仅检查眼位，之后同时检查脚底位置。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static boolean checkEntityLineOfSight(LivingEntity checkingEntity, LivingEntity targetEntity, int tick) {
        Level level = checkingEntity.level();
        Vec3 startPosEye = checkingEntity.getEyePosition();
        Vec3 startPosBottom = checkingEntity.position();
        Vec3 endPos = targetEntity.getEyePosition();
        BlockHitResult eyeHit = level.clip(new ClipContext(startPosEye, endPos,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, checkingEntity));
        if (eyeHit.getType() == HitResult.Type.BLOCK) {
            return false;
        }
        if (tick > BOTTOM_CHECK_DELAY) {
            BlockHitResult bottomHit = level.clip(new ClipContext(startPosBottom, endPos,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, checkingEntity));
            if (bottomHit.getType() == HitResult.Type.BLOCK) {
                return false;
            }
        }
        return true;
    }

    /**
     * 检查 {@code from} 到方块锚点的视线，忽略锚点方块自身（锚点在射线终点时会被命中）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static boolean checkBlockLineOfSight(LivingEntity from, BlockPos anchor, Vec3 target, int tick) {
        Level level = from.level();
        if (isPathBlocked(level, from, from.getEyePosition(), target, anchor)) {
            return false;
        }
        return tick <= BOTTOM_CHECK_DELAY
                || !isPathBlocked(level, from, from.position(), target, anchor);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isPathBlocked(Level level, LivingEntity from, Vec3 start, Vec3 end, BlockPos anchor) {
        BlockHitResult hit = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, from));
        return hit.getType() == HitResult.Type.BLOCK && !hit.getBlockPos().equals(anchor);
    }

    /**
     * 钩爪到生物的连接（对应上游 {@code HookEntity}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class HookEntity {
        private final LivingEntity from;
        private final LivingEntity to;
        private final HookData hookData;
        private boolean removed;
        private int tick;

        private HookEntity(LivingEntity from, LivingEntity to, HookData hookData) {
            this.from = from;
            this.to = to;
            this.hookData = hookData;
        }

        @NeedHumanReview
        @PureAiGenerated
        private boolean update() {
            if (this.removed) {
                return false;
            }
            this.tick++;
            if (!this.from.isAlive() || this.from.isRemoved()
                    || !this.to.isAlive() || this.to.isRemoved()
                    || this.from.level() != this.to.level()) {
                return false;
            }
            HookType type = this.hookData.type();
            double distance = this.to.position().subtract(this.from.position()).length();
            if (distance > (double) this.hookData.maxLength()) {
                return false;
            }
            boolean lineOfSightPassed = switch (type) {
                case PULLING -> checkEntityLineOfSight(this.to, this.from, this.tick);
                case CHASING -> checkEntityLineOfSight(this.from, this.to, this.tick);
                case CONVERGING -> checkEntityLineOfSight(this.from, this.to, this.tick)
                        && checkEntityLineOfSight(this.to, this.from, this.tick);
            };
            if (!lineOfSightPassed) {
                return false;
            }
            AABB inflatedTargetBox = this.to.getBoundingBox().inflate(INFLATE_AMOUNT);
            if (this.from.getBoundingBox().intersects(inflatedTargetBox)) {
                return false;
            }
            double force = this.hookData.force();
            switch (type) {
                case PULLING -> applyScaledPullForce(this.to, this.from.position(), force);
                case CHASING -> applyScaledPullForce(this.from, this.to.position(), force);
                case CONVERGING -> {
                    applyScaledPullForce(this.from, this.to.position(), force / 2.0);
                    applyScaledPullForce(this.to, this.from.position(), force / 2.0);
                }
            }
            return true;
        }
    }

    /**
     * 钩爪到方块的连接（对应上游 {@code HookBlock}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class HookBlock {
        private final LivingEntity from;
        private final BlockPos blockPos;
        private final Vec3 to;
        private final HookData hookData;
        private final BlockHitResult blockHitResult;
        private boolean removed;
        private int tick;

        private HookBlock(LivingEntity from, BlockPos blockPos, Vec3 to,
                          HookData hookData, BlockHitResult blockHitResult) {
            this.from = from;
            this.blockPos = blockPos;
            this.to = to;
            this.hookData = hookData;
            this.blockHitResult = blockHitResult;
        }

        @NeedHumanReview
        @PureAiGenerated
        private boolean update() {
            if (this.removed) {
                return false;
            }
            this.tick++;
            if (!this.from.isAlive() || this.from.isRemoved()) {
                return false;
            }
            Level level = this.from.level();
            BlockState blockState = level.getBlockState(this.blockPos);
            if (blockState.isAir() || !blockState.getFluidState().isEmpty()) {
                return false;
            }
            HookType type = this.hookData.type();
            if (type == HookType.PULLING) {
                return false;
            }
            double distance = this.to.subtract(this.from.position()).length();
            if (distance > (double) this.hookData.maxLength()) {
                return false;
            }
            if (!checkBlockLineOfSight(this.from, this.blockPos, this.to, this.tick)) {
                return false;
            }
            AABB targetBox = new AABB(this.to.x, this.to.y, this.to.z,
                    this.to.x, this.to.y, this.to.z).inflate(INFLATE_AMOUNT);
            if (this.from.getBoundingBox().intersects(targetBox)) {
                return false;
            }
            if (type == HookType.CHASING || type == HookType.CONVERGING) {
                applyScaledPullForce(this.from, this.to, this.hookData.force());
            }
            return true;
        }
    }
}
