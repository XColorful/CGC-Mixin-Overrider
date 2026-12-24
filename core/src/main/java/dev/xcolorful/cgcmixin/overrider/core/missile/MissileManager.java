package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraViewStateManager;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.FlightProfileType;
import dev.xcolorful.cgcmixin.overrider.core.extras.GuidanceType;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.MissileData;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudManager;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.C2SMessageMissileControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.S2CMessageMissileSync;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * F09 服务端导弹管理器（对应上游 {@code MissileManager}/{@code PlayerListener} 的导弹与锁定部分）：
 * <ul>
 *     <li>每 tick 在 CGC 物理射线前更新导弹速度与朝向（TV/无人机/半主动激光/主动雷达/无制导）；</li>
 *     <li>按飞行剖面（纯追踪/高度偏移/比例导引/攻顶）计算目标点，处理干扰与近炸引信；</li>
 *     <li>维护玩家锁定目标、锁定时间、技能锁定目标/位置接口，以及射击时的必须锁定校验；</li>
 *     <li>通过 F17 远程相机绑定导弹实体，并通过 {@link S2CMessageMissileSync} + F24 {@link HudManager#sendTvOverlay}
 *     同步 TV/无人机视角与覆盖层。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileManager {

    public static final String INTERNAL_MISSILE_CANCEL_IDENTIFIER = "internal_missile_cancel";
    private static final int STALE_CAMERA_DATA_TICKS = 10;

    private static final Map<Entity, MissileRuntimeState> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<UUID, CameraData> TV_GUIDANCE_PLAYERS = new HashMap<>();
    private static final Map<UUID, PlayerState> PLAYER_STATES = new HashMap<>();

    /**
     * TV/无人机引导相机状态（对应上游 {@code CameraData}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    static final class CameraData {
        @Nullable Entity bullet;
        @Nullable Float yaw;
        @Nullable Float pitch;
        Vec3 input = Vec3.ZERO;
        long createdTick;
    }

    /**
     * 玩家导弹锁定状态（对应上游 {@code PlayerListener.PlayerState} 中的锁定相关字段）。
     */
    @NeedHumanReview
    @PureAiGenerated
    static final class PlayerState {
        @Nullable Entity lockingTarget;
        int lockingRemainingTime = 0;
        int lockingTime = 0;
        @Nullable Entity lockingTargetBuffer;
        @Nullable Entity skillLockingTarget;
        @Nullable Vec3 skillLockingPos;
        @Nullable Entity scriptStoredTarget;
        boolean fireStatusLocked = false;
        int currentClientBindingTarget = 0;
        int currentClientBindingLockingTime = 1;
    }

    private MissileManager() {
    }

    // --------Player locking tick / API--------

    @NeedHumanReview
    @PureAiGenerated
    static PlayerState getPlayerState(ServerPlayer player) {
        return PLAYER_STATES.computeIfAbsent(player.getUUID(), ignored -> new PlayerState());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity getLockingTarget(ServerPlayer player) {
        PlayerState state = PLAYER_STATES.get(player.getUUID());
        return state == null ? null : state.lockingTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getLockingTime(ServerPlayer player) {
        PlayerState state = PLAYER_STATES.get(player.getUUID());
        return state == null ? 0 : state.lockingTime;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity getSkillLockingTarget(ServerPlayer player) {
        PlayerState state = PLAYER_STATES.get(player.getUUID());
        return state == null ? null : state.skillLockingTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Vec3 getSkillLockingPosition(ServerPlayer player) {
        PlayerState state = PLAYER_STATES.get(player.getUUID());
        return state == null ? null : state.skillLockingPos;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setSkillLockingTarget(ServerPlayer player, @Nullable Entity target) {
        getPlayerState(player).skillLockingTarget = target;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setSkillLockingPosition(ServerPlayer player, @Nullable Vec3 position) {
        getPlayerState(player).skillLockingPos = position;
    }

    /**
     * 供 F14 GenerateBullet(isTV=true) 使用：校验当前 TV 引导状态并在需要时创建新的相机状态。
     *
     * @return true 表示可以继续生成 TV 导弹；false 表示已有活跃/等待中的 TV 相机，应跳过本次生成
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean beginTvGuidance(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        CameraData existing = TV_GUIDANCE_PLAYERS.get(player.getUUID());
        if (existing != null) {
            if (existing.bullet == null || !existing.bullet.isRemoved()) {
                return false;
            }
            TV_GUIDANCE_PLAYERS.remove(player.getUUID());
        }
        CameraData cameraData = new CameraData();
        cameraData.createdTick = currentTick(player);
        TV_GUIDANCE_PLAYERS.put(player.getUUID(), cameraData);
        return true;
    }

    /**
     * F14 Modify(Locking) 支持：直接写入当前锁定目标（不改变锁定计时以外的客户端绑定流程）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setLockingTargetState(ServerPlayer player, @Nullable Entity target) {
        if (player == null) {
            return;
        }
        getPlayerState(player).lockingTarget = target;
    }

    /**
     * F14 Modify(LockingTime) 支持：写入锁定计时。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setLockingTimeState(ServerPlayer player, int lockingTime) {
        if (player == null) {
            return;
        }
        getPlayerState(player).lockingTime = Math.max(0, lockingTime);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void storeScriptLockingTarget(ServerPlayer player, @Nullable Entity target) {
        getPlayerState(player).scriptStoredTarget = target;
    }

    /**
     * F14 Modify(BulletFlightProfileType)：设置单枚导弹的运行时飞行剖面。
     *
     * @return true 表示索引有效并已写入；false 表示导弹为空或索引越界
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean setBulletFlightProfileType(@Nullable Entity missile, int index) {
        if (missile == null) {
            return false;
        }
        FlightProfileType[] values = FlightProfileType.values();
        if (index < 0 || index >= values.length) {
            return false;
        }
        getOrCreateState(missile).flightProfileType = values[index];
        return true;
    }

    /**
     * F14/F13 表达式变量 BulletFlightProfileType：读取导弹当前运行时飞行剖面索引，未知返回 -1。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getBulletFlightProfileType(@Nullable Entity missile) {
        if (missile == null) {
            return -1;
        }
        MissileRuntimeState state = STATES.get(missile);
        if (state == null || state.flightProfileType == null) {
            return -1;
        }
        return state.flightProfileType.ordinal();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setLockingTargetBuffer(ServerPlayer player, @Nullable Entity target) {
        getPlayerState(player).lockingTargetBuffer = target;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity getPlayerLockingTarget(ServerPlayer player) {
        return LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.SIMPLE, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity getPlayerLockingTarget(ServerPlayer player, boolean bypassAiming) {
        return LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.SIMPLE, !bypassAiming);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable BulletExtraHolder getMainHandBulletExtras(ServerPlayer player) {
        return getGunBulletExtras(player.getMainHandItem());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable BulletExtraHolder getGunBulletExtras(ItemStack gunItem) {
        if (gunItem.isEmpty() || IGunGetter.fromItemStack(gunItem) == null) {
            return null;
        }
        GunData gunData = GunUnderBarrelResolver.getActiveGunData(gunItem);
        if (gunData == null) {
            gunData = GunExtraAmmoResolver.getGunData(gunItem);
        }
        if (gunData == null) {
            return null;
        }
        _BulletData bulletData = GunExtraAmmoResolver.getCurrentBulletData(gunData, gunItem);
        return Extras.getBulletExtras(bulletData);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMainHandMissileGun(ServerPlayer player) {
        BulletExtraHolder extras = getMainHandBulletExtras(player);
        return extras != null && extras.missileData().isMissile();
    }

    /**
     * 服务端玩家 tick：更新锁定目标、锁定时间、必须锁定动作锁与客户端绑定状态。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerTick(ServerPlayer player) {
        PlayerState state = getPlayerState(player);
        BulletExtraHolder extras = getMainHandBulletExtras(player);
        MissileData missileData = extras == null ? null : extras.missileData();
        if (missileData == null || !missileData.isMissile()) {
            setLockingTarget(state, null);
            state.lockingRemainingTime = 0;
            updateFireStatus(player, state, null);
            state.currentClientBindingTarget = 0;
            state.currentClientBindingLockingTime = 1;
            return;
        }
        boolean aiming = isAiming(player);
        if (aiming) {
            updatePlayerTarget(player, state, missileData);
        } else {
            if (state.lockingRemainingTime >= missileData.lockingRemainingTime()) {
                setLockingTarget(state, null);
            } else {
                setLockingTarget(state, state.lockingTarget);
            }
            state.lockingRemainingTime++;
        }
        updateFireStatus(player, state, missileData);
        updateClientLockingStatus(player, state, extras, missileData);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updatePlayerTarget(ServerPlayer player, PlayerState state, MissileData missileData) {
        if (state.lockingTarget != null) {
            if (!isInLockingAngle(player, state.lockingTarget, missileData)) {
                if (state.lockingRemainingTime >= missileData.lockingRemainingTime()) {
                    setLockingTarget(state, null);
                } else {
                    setLockingTarget(state, state.lockingTarget);
                }
                state.lockingRemainingTime++;
            } else {
                setLockingTarget(state, state.lockingTarget);
                state.lockingRemainingTime = 0;
            }
            return;
        }
        Entity target = findTargetInLineOfSight(player, missileData.maxLockingDistance(),
                entity -> matchesTargetable(missileData, player, entity));
        if (target == null) {
            state.lockingTarget = null;
            state.lockingTime = 0;
            return;
        }
        target = resolveDragonPart(target);
        if (!matchesTargetable(missileData, player, target)) {
            setLockingTarget(state, null);
            return;
        }
        setLockingTarget(state, target);
        state.lockingRemainingTime = 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void setLockingTarget(PlayerState state, @Nullable Entity newTarget) {
        Entity oldTarget = state.lockingTarget;
        if (oldTarget != newTarget) {
            state.lockingTime = 0;
        } else if (newTarget != null) {
            state.lockingTime = state.lockingTime < Integer.MAX_VALUE - 1 ? state.lockingTime + 1 : state.lockingTime;
        } else {
            state.lockingTime = 0;
        }
        state.lockingTarget = newTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updateFireStatus(ServerPlayer player, PlayerState state, @Nullable MissileData missileData) {
        boolean shouldLock = false;
        if (missileData != null && missileData.isMissile()) {
            if (missileData.mustLocking()) {
                boolean simple = missileData.isSimpleLocking()
                        || GunExtrasNbt.getEnforcingSimpleLocking(player.getMainHandItem());
                if (simple) {
                    if (state.lockingTarget == null || state.lockingTime < missileData.lockingTime()) {
                        shouldLock = true;
                    }
                } else if (state.skillLockingTarget == null) {
                    shouldLock = true;
                }
            }
            if (!shouldLock && missileData.guidanceType().isRemoteCamera()) {
                CameraData cameraData = TV_GUIDANCE_PLAYERS.get(player.getUUID());
                if (cameraData != null && (cameraData.bullet == null || !cameraData.bullet.isRemoved())) {
                    shouldLock = true;
                }
            }
        }
        if (shouldLock == state.fireStatusLocked) {
            return;
        }
        state.fireStatusLocked = shouldLock;
        if (shouldLock) {
            ActionLockManager.cancelInternalAction(player, ActionLockAction.MISSILE_FIRE,
                    INTERNAL_MISSILE_CANCEL_IDENTIFIER);
        } else {
            ActionLockManager.removeInternalAction(player, ActionLockAction.MISSILE_FIRE,
                    INTERNAL_MISSILE_CANCEL_IDENTIFIER);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updateClientLockingStatus(ServerPlayer player, PlayerState state,
                                                  BulletExtraHolder extras, MissileData missileData) {
        if (missileData.isSimpleLocking() || GunExtrasNbt.getEnforcingSimpleLocking(player.getMainHandItem())) {
            Entity target = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.RAW, false);
            if (target == null) {
                state.currentClientBindingTarget = 0;
                state.currentClientBindingLockingTime = 1;
            } else {
                state.currentClientBindingTarget = target.getId();
                state.currentClientBindingLockingTime = missileData.lockingTime();
            }
        } else {
            Entity target = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.SKILL, false);
            if (target == null) {
                state.currentClientBindingTarget = 0;
                state.currentClientBindingLockingTime = 1;
            } else {
                state.currentClientBindingTarget = target.getId();
                state.currentClientBindingLockingTime = 1;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isAiming(ServerPlayer player) {
        ShooterProperty property = ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getShooterProperty();
        return property != null && property.isAiming;
    }

    // --------Fire event--------

    /**
     * CGC {@code GunFireEvent} 处理：必须锁定校验、取消已存在 TV 引导时的重复射击、
     * 记录锁定目标缓冲并为本次射击创建 TV/无人机相机状态。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onGunFire(ServerPlayer player, ItemStack gunItem, GunFireEvent event) {
        if (ActionLockManager.shouldCancel(player, ActionLockAction.MISSILE_FIRE)) {
            event.setCanceled(true);
            return;
        }
        BulletExtraHolder extras = getGunBulletExtras(gunItem);
        if (extras == null || !extras.missileData().isMissile()) {
            return;
        }
        MissileData missileData = extras.missileData();
        long now = currentTick(player);
        if (missileData.guidanceType().isRemoteCamera()) {
            CameraData cameraData = TV_GUIDANCE_PLAYERS.get(player.getUUID());
            if (cameraData != null) {
                if (cameraData.bullet == null && now - cameraData.createdTick > STALE_CAMERA_DATA_TICKS) {
                    TV_GUIDANCE_PLAYERS.remove(player.getUUID());
                } else if (cameraData.bullet == null || !cameraData.bullet.isRemoved()) {
                    event.setCanceled(true);
                    return;
                } else {
                    TV_GUIDANCE_PLAYERS.remove(player.getUUID());
                }
            }
        }
        PlayerState state = getPlayerState(player);
        state.lockingTargetBuffer = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.EFFECTIVE, false);
        if (state.lockingTargetBuffer == null) {
            state.lockingTargetBuffer = state.scriptStoredTarget;
        }
        if (missileData.mustLocking() && state.lockingTargetBuffer == null) {
            event.setCanceled(true);
        }
        if (!event.isCanceled() && missileData.guidanceType().isRemoteCamera()) {
            CameraData cameraData = new CameraData();
            cameraData.createdTick = now;
            TV_GUIDANCE_PLAYERS.put(player.getUUID(), cameraData);
        }
        state.scriptStoredTarget = null;
    }

    // --------Missile tick--------

    /**
     * 在 CGC {@code ProjectilePhysicsManager#physicTick} 入口调用（服务端）。
     *
     * @return 是否取消了本次 {@code physicTick}（近炸引信起爆并丢弃导弹时为 true）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean onMissilePhysicTickHead(IProjectileProcessRuntime.TickContext tickContext,
                                                  IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (!tickContext.logicalSide.isServer()) {
            return false;
        }
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, iGunProjectile);
        MissileData missileData = extras.missileData();
        if (!missileData.isMissile()) {
            return false;
        }
        Entity ownerEntity = gunProjectile instanceof Projectile projectile ? projectile.getOwner() : null;
        if (!(ownerEntity instanceof ServerPlayer owner)) {
            return false;
        }
        MissileRuntimeState state = getOrCreateState(gunProjectile);
        if (state.needsInit) {
            initMissileState(owner, gunProjectile, extras, missileData, state);
        }
        int tickCount = gunProjectile.tickCount;
        int guidanceDelay = missileData.guidanceDelay();
        int fuel = missileData.fuel();
        if (tickCount < guidanceDelay) {
            return false;
        }
        CameraData tvCamera = TV_GUIDANCE_PLAYERS.get(owner.getUUID());
        if (tickCount > guidanceDelay + fuel) {
            if (missileData.guidanceType().isRemoteCamera() && tvCamera != null && tvCamera.bullet == gunProjectile) {
                sendCameraSync(owner, gunProjectile, tvCamera, missileData, state);
            }
            return false;
        }
        if (missileData.guidanceType() == GuidanceType.NONE) {
            applyPositionGuidance(gunProjectile, null, missileData, state, null, false);
            return false;
        }
        if (missileData.guidanceType().isRemoteCamera()) {
            return handleRemoteCameraGuidance(owner, gunProjectile, extras, missileData, state, tvCamera);
        }
        if (missileData.guidanceType() == GuidanceType.SEMI_ACTIVE_LASER
                || missileData.guidanceType() == GuidanceType.SEMI_ACTIVE_LASER_2
                || missileData.guidanceType() == GuidanceType.ACTIVE_RADAR) {
            return handleLockingGuidance(owner, gunProjectile, iGunProjectile, extras, missileData, state);
        }
        // 理论上不会到达（GuidanceType 已穷举），仍执行无目标制导。
        applyPositionGuidance(gunProjectile, null, missileData, state, null, false);
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void initMissileState(ServerPlayer owner, Entity gunProjectile,
                                         BulletExtraHolder extras, MissileData missileData,
                                         MissileRuntimeState state) {
        state.needsInit = false;
        state.launchPosition = gunProjectile.position();
        state.launchTick = gunProjectile.tickCount;
        ItemStack mainHand = owner.getMainHandItem();
        if (IGunGetter.fromItemStack(mainHand) != null) {
            Integer profileIndex = GunExtrasNbt.getMissileFlightProfileType(mainHand);
            if (profileIndex != null && profileIndex >= 0
                    && profileIndex < FlightProfileType.values().length) {
                state.flightProfileType = FlightProfileType.values()[profileIndex];
            }
            state.enforcingSimpleLocking = GunExtrasNbt.getEnforcingSimpleLocking(mainHand);
        }
        PlayerState playerState = getPlayerState(owner);
        state.target = playerState.lockingTargetBuffer;
        playerState.lockingTargetBuffer = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean handleRemoteCameraGuidance(ServerPlayer owner, Entity gunProjectile,
                                                      BulletExtraHolder extras, MissileData missileData,
                                                      MissileRuntimeState state, @Nullable CameraData cameraData) {
        if (cameraData == null) {
            applyPositionGuidance(gunProjectile, null, missileData, state, null, false);
            return false;
        }
        if (cameraData.yaw == null || cameraData.pitch == null) {
            boolean started = CameraViewStateManager.startRemoteCamera(owner, gunProjectile.getId(),
                    false, false, 0);
            if (!started) {
                TV_GUIDANCE_PLAYERS.remove(owner.getUUID());
                applyPositionGuidance(gunProjectile, null, missileData, state, null, false);
                return false;
            }
            cameraData.bullet = gunProjectile;
            Vec3 velocity = state.guidedVelocity != null ? state.guidedVelocity : gunProjectile.getDeltaMovement();
            Vec3 direction = velocity.lengthSqr() < 0.001
                    ? MissileMath.fixedLookAngle(gunProjectile.getXRot(), gunProjectile.getYRot())
                    : velocity;
            float[] angles = MissileMath.vecToYawPitch(direction);
            cameraData.yaw = angles[0];
            cameraData.pitch = angles[1];
            sendCameraSync(owner, gunProjectile, cameraData, missileData, state);
            return false;
        }
        switch (missileData.guidanceType()) {
            case TV -> {
                Vec3 direction = MissileMath.calculateViewVector(cameraData.pitch, cameraData.yaw);
                applyPositionGuidance(gunProjectile, null, missileData, state, direction, false);
                if (cameraData.bullet == gunProjectile) {
                    sendCameraSync(owner, gunProjectile, cameraData, missileData, state);
                }
            }
            case DRONE -> {
                float yaw = cameraData.yaw;
                Vec3 forwardHorizontal = MissileMath.calculateViewVector(0.0f, yaw);
                Vec3 rightHorizontal = MissileMath.calculateViewVector(0.0f, yaw - 90.0f);
                Vec3 rawInput = cameraData.input;
                if (rawInput.length() < missileData.minInput()) {
                    rawInput = new Vec3(0.0, 0.0, missileData.minInput());
                }
                Vec3 worldInput = forwardHorizontal.scale(rawInput.z)
                        .add(rightHorizontal.scale(rawInput.x))
                        .add(0.0, rawInput.y, 0.0);
                Vec3 targetPos = centerOf(gunProjectile).add(worldInput.normalize());
                applyPositionGuidance(gunProjectile, targetPos, missileData, state, null, true);
                if (cameraData.bullet == gunProjectile) {
                    sendCameraSync(owner, gunProjectile, cameraData, missileData, state);
                }
            }
            default -> applyPositionGuidance(gunProjectile, null, missileData, state, null, false);
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean handleLockingGuidance(ServerPlayer owner, Entity gunProjectile,
                                                 IGunProjectile iGunProjectile, BulletExtraHolder extras,
                                                 MissileData missileData, MissileRuntimeState state) {
        if (!missileData.isSimpleLocking() && !state.enforcingSimpleLocking) {
            PlayerState playerState = getPlayerState(owner);
            state.target = LockingTargetResolver.resolve(owner, LockingTargetResolver.Mode.SKILL, false);
            state.targetPos = playerState.skillLockingPos;
        } else {
            GuidanceType guidanceType = missileData.guidanceType();
            if (guidanceType == GuidanceType.SEMI_ACTIVE_LASER) {
                state.target = getPlayerLockingTarget(owner);
                if (state.target == null && isMainHandMissileGun(owner) && isAiming(owner)) {
                    HitResult result = taczPick(owner, missileData.maxLockingDistance());
                    state.targetPos = result.getType() != HitResult.Type.MISS ? result.getLocation() : null;
                } else {
                    state.targetPos = null;
                }
            } else if (guidanceType == GuidanceType.SEMI_ACTIVE_LASER_2) {
                state.target = getPlayerLockingTarget(owner);
                if (state.target == null && isMainHandMissileGun(owner) && isAiming(owner)) {
                    double maxDistance = missileData.maxLockingDistance();
                    HitResult result = taczPick(owner, maxDistance);
                    if (result.getType() != HitResult.Type.MISS) {
                        state.targetPos = result.getLocation();
                    } else {
                        Vec3 look = owner.getLookAngle();
                        Vec3 eye = owner.getEyePosition();
                        state.targetPos = eye.add(look.x * maxDistance, look.y * maxDistance, look.z * maxDistance);
                    }
                } else {
                    state.targetPos = null;
                }
            }
            if (guidanceType == GuidanceType.ACTIVE_RADAR && state.target == null) {
                if (state.radarCheckTickCount-- <= 0) {
                    state.radarCheckTickCount = ServerConfig.getRadarCheckDelay();
                    Vec3 missilePos = centerOf(gunProjectile);
                    List<Entity> candidates = getEntitiesInConeFromCenter(gunProjectile,
                            missileData.maxLockingDistance(), missileData.maxOffAxisAngleOnLocking());
                    candidates.sort(Comparator.comparingDouble(entity -> centerOf(entity).distanceToSqr(missilePos)));
                    for (Entity candidate : candidates) {
                        Entity newEntity = resolveDragonPart(candidate);
                        if (matchesTargetable(missileData, owner, newEntity)) {
                            state.target = newEntity;
                            break;
                        }
                    }
                }
            }
        }
        return finishLockingTick(owner, gunProjectile, iGunProjectile, extras, missileData, state);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean finishLockingTick(ServerPlayer owner, Entity gunProjectile,
                                             IGunProjectile iGunProjectile, BulletExtraHolder extras,
                                             MissileData missileData, MissileRuntimeState state) {
        Entity target = state.target;
        Entity jammingTarget = state.jammingTarget;
        if (jammingTarget == null && state.jammingCheckTickCount-- <= 0) {
            state.jammingCheckTickCount = ServerConfig.getJammingCheckDelay();
            Vec3 missilePos = centerOf(gunProjectile);
            List<Entity> candidates = getEntitiesInConeFromCenter(gunProjectile,
                    missileData.maxJammableDistance(), missileData.jammableAngle());
            candidates.sort(Comparator.comparingDouble(entity -> centerOf(entity).distanceToSqr(missilePos)));
            List<MissileJammingRules.Rule> rules = MissileJammingRules.resolve(iGunProjectile, gunProjectile);
            boolean jammed = false;
            for (Entity candidate : candidates) {
                Entity entity = resolveDragonPart(candidate);
                for (MissileJammingRules.Rule rule : rules) {
                    if (!rule.matches().test(entity)) {
                        continue;
                    }
                    if (canSee(gunProjectile, entity, missileData.maxJammableDistance())) {
                        continue;
                    }
                    double distance = centerOf(entity).subtract(missilePos).length();
                    double distanceProbability = 1.0 - Mth.clamp(distance / missileData.maxJammableDistance(),
                            0.0, 1.0);
                    double stability = Mth.clamp((double) missileData.guidanceStability(), 0.0, 1.0);
                    double jamProbability = 1.0 - stability;
                    boolean fullOccluded = target == null || isBoundingBoxOccludedBySphere(missilePos, target,
                            centerOf(entity), rule.radius());
                    double probability = Mth.clamp(rule.efficiency() * (fullOccluded ? 2.0 : 1.0)
                            * distanceProbability * jamProbability, 0.0, 1.0);
                    if (gunProjectile.level().getRandom().nextDouble() < probability) {
                        jammingTarget = entity;
                        state.jammingTarget = entity;
                        jammed = true;
                        break;
                    }
                }
                if (jammed) {
                    break;
                }
            }
        }
        if (jammingTarget != null) {
            if (isOutOfMaxGuidanceAngle(gunProjectile, jammingTarget, missileData)) {
                jammingTarget = null;
                state.jammingTarget = null;
            } else {
                target = jammingTarget;
            }
        }
        if (jammingTarget == null && target != null) {
            if (isOutOfMaxGuidanceAngle(gunProjectile, target, missileData)) {
                target = null;
            }
        }
        Vec3 targetPos = state.targetPos;
        if (targetPos != null && isOutOfMaxGuidanceAngle(gunProjectile, targetPos, missileData)) {
            targetPos = null;
        }
        if (target != null) {
            if (missileData.proximityFuzeRange() > 0.0f
                    && state.isProximityFuzeArmed(gunProjectile, extras,
                    missileData.proximityFuzeArmingTicks(), missileData.proximityFuzeArmingDistance())) {
                double distanceToTarget = centerOf(target).subtract(centerOf(gunProjectile)).length();
                if (distanceToTarget <= missileData.proximityFuzeRange()) {
                    triggerExplosion(gunProjectile, iGunProjectile);
                    return true;
                }
            }
            if (state.flightProfileType == null) {
                state.flightProfileType = missileData.flightProfileType();
            }
            FlightProfileType profile = state.flightProfileType;
            if (profile == null) {
                profile = FlightProfileType.PURE_PURSUIT;
            }
            switch (profile) {
                case PURE_PURSUIT -> targetPos = centerOf(target);
                case HEIGHT_OFFSET_PURE_PURSUIT -> targetPos = centerOf(target)
                        .add(0.0, missileData.heightOffset(), 0.0);
                case PROPORTIONAL_NAVIGATION -> {
                    Vec3 targetVelocity = target.getDeltaMovement();
                    double distanceToTarget = centerOf(target).subtract(centerOf(gunProjectile)).length();
                    double missileSpeed = currentGuidedVelocity(gunProjectile, state).length();
                    double timeToIntercept = missileSpeed > 1.0e-6 ? distanceToTarget / missileSpeed : 0.0;
                    targetPos = centerOf(target).add(targetVelocity.scale(
                            timeToIntercept * missileData.navigationGain()));
                }
                case TOP_ATTACK -> targetPos = handleTopAttack(gunProjectile, target, targetPos,
                        missileData, state);
            }
        }
        applyPositionGuidance(gunProjectile, targetPos, missileData, state, null, false);
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Vec3 handleTopAttack(Entity gunProjectile, Entity target,
                                                  @Nullable Vec3 targetPos, MissileData missileData,
                                                  MissileRuntimeState state) {
        double distanceToTarget = centerOf(target).subtract(centerOf(gunProjectile)).length();
        if (!state.isClimbing) {
            if (distanceToTarget > missileData.climbDistance()) {
                targetPos = centerOf(target);
            } else {
                state.isClimbing = true;
            }
        }
        if (state.isClimbing && !state.isStriking) {
            Vec3 missilePos = centerOf(gunProjectile);
            Vec3 targetOffset = centerOf(target).subtract(missilePos);
            double angle = MissileMath.angleBetweenRad(targetOffset, new Vec3(0.0, -1.0, 0.0));
            if (angle <= MissileMath.degToRad(missileData.strikeAngle())) {
                state.isStriking = true;
            } else {
                double ascentAngleRad = MissileMath.degToRad(missileData.ascentAngle());
                Vec3 horizontal = new Vec3(targetOffset.x, 0.0, targetOffset.z);
                double newY = horizontal.length() * Math.tan(ascentAngleRad);
                targetPos = new Vec3(targetOffset.x, newY, targetOffset.z).add(missilePos);
            }
        }
        if (state.isStriking) {
            targetPos = centerOf(target);
        }
        return targetPos;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void triggerExplosion(Entity gunProjectile, IGunProjectile iGunProjectile) {
        Vec3 hitPos = gunProjectile.position();
        boolean exploded = _TempExplode.explode(hitPos, iGunProjectile, gunProjectile);
        if (!exploded && !gunProjectile.isRemoved()) {
            gunProjectile.discard();
        }
        onMissileDiscarded(gunProjectile);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 currentGuidedVelocity(Entity gunProjectile, MissileRuntimeState state) {
        if (state.guidedVelocity == null) {
            state.guidedVelocity = gunProjectile.getDeltaMovement();
        }
        return state.guidedVelocity;
    }

    /**
     * 按目标位置/方向更新导弹速度（对应上游 {@code applyPositionGuidance}）。
     * 制导速度写入 {@link MissileRuntimeState#guidedVelocity} 并同步到实体 deltaMovement，
     * 再由 CGC 的 physicMove 执行位移。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void applyPositionGuidance(Entity missile, @Nullable Vec3 target, MissileData missileData,
                                              MissileRuntimeState state, @Nullable Vec3 direction,
                                              boolean isDrone) {
        Vec3 missilePos = centerOf(missile);
        Vec3 currentVelocity = currentGuidedVelocity(missile, state);
        double currentSpeed = currentVelocity.length();
        Vec3 directionToTarget;
        if (direction != null) {
            directionToTarget = direction.lengthSqr() > 1.0e-9 ? direction.normalize()
                    : MissileMath.fixedLookAngle(missile.getXRot(), missile.getYRot());
        } else if (target != null) {
            Vec3 offset = target.subtract(missilePos);
            directionToTarget = offset.lengthSqr() > 1.0e-9 ? offset.normalize()
                    : MissileMath.fixedLookAngle(missile.getXRot(), missile.getYRot());
        } else if (currentSpeed > 0.001) {
            directionToTarget = currentVelocity.normalize();
        } else {
            directionToTarget = MissileMath.fixedLookAngle(missile.getXRot(), missile.getYRot());
        }
        double targetSpeed = Math.min(currentSpeed + missileData.thrustPerTick(),
                missileData.maxSpeedPerTick());
        if (isDrone && target != null) {
            double distanceToTarget = missilePos.distanceTo(target);
            double slowdownRadius = 1.0;
            if (distanceToTarget < slowdownRadius) {
                targetSpeed *= distanceToTarget / slowdownRadius;
            }
        }
        Vec3 desiredVelocity = directionToTarget.scale(targetSpeed);
        if (currentSpeed <= 0.001) {
            setGuidedVelocity(missile, state, desiredVelocity, missileData.maxSpeedPerTick());
            return;
        }
        double maxTurnRateRadPerTick = missileData.accelerationLimitPerTick() / currentSpeed;
        double turnAngleRad = MissileMath.angleBetweenRad(currentVelocity, desiredVelocity);
        Vec3 finalVelocity;
        if (turnAngleRad > maxTurnRateRadPerTick) {
            Vec3 axis = currentVelocity.cross(desiredVelocity);
            if (axis.lengthSqr() < 1.0e-12) {
                axis = currentVelocity.cross(new Vec3(0.0, 1.0, 0.0));
                if (axis.lengthSqr() < 1.0e-12) {
                    axis = currentVelocity.cross(new Vec3(1.0, 0.0, 0.0));
                }
            }
            axis = axis.normalize();
            double cosAngle = Math.cos(maxTurnRateRadPerTick);
            double sinAngle = Math.sin(maxTurnRateRadPerTick);
            double vx = currentVelocity.x * cosAngle
                    + (axis.y * currentVelocity.z - axis.z * currentVelocity.y) * sinAngle;
            double vy = currentVelocity.y * cosAngle
                    + (axis.z * currentVelocity.x - axis.x * currentVelocity.z) * sinAngle;
            double vz = currentVelocity.z * cosAngle
                    + (axis.x * currentVelocity.y - axis.y * currentVelocity.x) * sinAngle;
            finalVelocity = new Vec3(vx, vy, vz);
        } else {
            finalVelocity = desiredVelocity;
        }
        setGuidedVelocity(missile, state, finalVelocity, missileData.maxSpeedPerTick());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void setGuidedVelocity(Entity missile, MissileRuntimeState state, Vec3 velocity,
                                          float maxSpeedPerTick) {
        double maxSpeedSqr = (double) maxSpeedPerTick * (double) maxSpeedPerTick;
        Vec3 finalVelocity = velocity;
        if (velocity.lengthSqr() > maxSpeedSqr && velocity.lengthSqr() > 0.0) {
            finalVelocity = velocity.normalize().scale(maxSpeedPerTick);
        }
        state.guidedVelocity = finalVelocity;
        missile.setDeltaMovement(finalVelocity);
    }

    // --------Camera state / client sync--------

    @NeedHumanReview
    @PureAiGenerated
    private static void sendCameraSync(ServerPlayer owner, Entity missile, CameraData cameraData,
                                       MissileData missileData, MissileRuntimeState state) {
        Vec3 velocity = currentGuidedVelocity(missile, state);
        float yaw = (float) Math.toDegrees(Math.atan2(velocity.x, velocity.z));
        float pitch = (float) Math.toDegrees(Math.atan2(velocity.y, velocity.horizontalDistance()));
        if (velocity.lengthSqr() < 0.001) {
            yaw = missile.getYRot();
            pitch = missile.getXRot();
        }
        float speed = (float) velocity.length();
        float maxSpeed = missileData.maxSpeedPerTick();
        SendUtils.sendMessageToPlayer(owner, new S2CMessageMissileSync(
                missile.getId(), true,
                missile.getX(), missile.getY(), missile.getZ(),
                yaw, pitch,
                velocity.x, velocity.y, velocity.z,
                missileData.tvRotationLock(), missileData.tvRotationClamp(),
                missileData.tvRotationClampModifier(), missileData.accelerationLimitPerTick(),
                speed, maxSpeed));
        float relativeHeight = computeRelativeHeight(missile);
        float overlayYaw = cameraData.yaw != null ? cameraData.yaw : yaw;
        HudManager.sendTvOverlay(owner, true, overlayYaw, speed * 20.0f, maxSpeed * 20.0f,
                relativeHeight, missileData.tvOverlayTexture());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float computeRelativeHeight(Entity missile) {
        BlockPos pos = missile.blockPosition();
        int topY = missile.level().getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        return (float) (missile.getY() - topY);
    }

    /**
     * 处理客户端 TV/无人机相机控制消息（网络 ID 1024）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void handleControl(ServerPlayer player, C2SMessageMissileControl message) {
        if (player == null || message == null) {
            return;
        }
        if (message.action() == C2SMessageMissileControl.Action.UNBIND) {
            unbindCamera(player);
            return;
        }
        CameraData cameraData = TV_GUIDANCE_PLAYERS.get(player.getUUID());
        if (cameraData == null || cameraData.yaw == null || cameraData.pitch == null) {
            return;
        }
        float yaw = message.yaw();
        float pitch = message.pitch();
        Vec3 input = new Vec3(message.inputX(), message.inputY(), message.inputZ());
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch) || pitch < -90.0f || pitch > 90.0f) {
            return;
        }
        if (!Double.isFinite(input.x) || !Double.isFinite(input.y) || !Double.isFinite(input.z)
                || input.lengthSqr() > 3.000001) {
            return;
        }
        cameraData.yaw = Mth.wrapDegrees(yaw);
        cameraData.pitch = pitch;
        cameraData.input = input;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void unbindCamera(ServerPlayer player) {
        if (player == null) {
            return;
        }
        boolean hadCamera = detachCamera(player);
        if (hadCamera || CameraViewStateManager.getRemoteCameraSession(player) != null) {
            CameraViewStateManager.stopRemoteCamera(player, true);
        }
    }

    /**
     * 由 F17 远程相机控制消息（UNBIND_CAMERA）通知解绑时调用；不重复调用 stopRemoteCamera。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onRemoteCameraUnbound(ServerPlayer player) {
        if (player == null) {
            return;
        }
        detachCamera(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean detachCamera(ServerPlayer player) {
        CameraData cameraData = TV_GUIDANCE_PLAYERS.remove(player.getUUID());
        if (cameraData == null) {
            return false;
        }
        int entityId = cameraData.bullet == null ? -1 : cameraData.bullet.getId();
        SendUtils.sendMessageToPlayer(player, S2CMessageMissileSync.inactive(entityId));
        HudManager.sendTvOverlay(player, false, 0.0f, 0.0f, 0.0f, 0.0f, null);
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearLocking(ServerPlayer player) {
        PlayerState state = getPlayerState(player);
        state.lockingTarget = null;
        state.lockingTime = 0;
        state.lockingRemainingTime = 0;
        state.lockingTargetBuffer = null;
        state.skillLockingTarget = null;
        state.skillLockingPos = null;
        state.scriptStoredTarget = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String describeCamera(ServerPlayer player) {
        CameraData cameraData = TV_GUIDANCE_PLAYERS.get(player.getUUID());
        if (cameraData == null) {
            return null;
        }
        return String.format("bullet=%s yaw=%s pitch=%s input=(%.2f,%.2f,%.2f)",
                cameraData.bullet == null ? "none" : cameraData.bullet.getId(),
                cameraData.yaw, cameraData.pitch,
                cameraData.input.x, cameraData.input.y, cameraData.input.z);
    }

    // --------Lifecycle--------

    @NeedHumanReview
    @PureAiGenerated
    public static void onMissileDiscarded(Entity missile) {
        if (missile == null) {
            return;
        }
        STATES.remove(missile);
        Entity ownerEntity = missile instanceof Projectile projectile ? projectile.getOwner() : null;
        if (!(ownerEntity instanceof ServerPlayer owner)) {
            return;
        }
        CameraData cameraData = TV_GUIDANCE_PLAYERS.get(owner.getUUID());
        if (cameraData == null) {
            return;
        }
        if (cameraData.bullet != null && cameraData.bullet != missile) {
            return;
        }
        boolean remoteCamera = false;
        if (missile instanceof IGunProjectile iGunProjectile) {
            BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(missile, iGunProjectile);
            remoteCamera = extras.missileData().isMissile()
                    && extras.missileData().guidanceType().isRemoteCamera();
        }
        if (cameraData.bullet == null && !remoteCamera) {
            return;
        }
        detachCamera(owner);
        CameraViewStateManager.stopRemoteCamera(owner, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void discardPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        TV_GUIDANCE_PLAYERS.remove(player.getUUID());
        PLAYER_STATES.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        detachCamera(player);
        PLAYER_STATES.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        STATES.clear();
        TV_GUIDANCE_PLAYERS.clear();
        PLAYER_STATES.clear();
    }

    // --------Geometry / visibility helpers--------

    @NeedHumanReview
    @PureAiGenerated
    public static boolean matchesTargetable(MissileData missileData, ServerPlayer player, Entity entity) {
        List<String> types = missileData.targetableEntityTypes();
        if (types == null || types.isEmpty()) {
            return true;
        }
        for (String line : types) {
            if (line == null) {
                continue;
            }
            boolean matched = switch (line) {
                case "any" -> true;
                case "otherteamplayers" -> entity instanceof Player other
                        && other.getTeam() != player.getTeam();
                case "offtheground" -> isOffTheGround(entity);
                case "riding" -> entity.getVehicle() != null;
                case "isnotdragonparts" -> !(entity instanceof EnderDragonPart);
                default -> matchesEntityType(entity, line);
            };
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean matchesEntityType(Entity entity, String line) {
        boolean tag = line.startsWith("#");
        var id = ResourceLocation.tryParse(tag ? line.substring(1) : line);
        if (id == null) {
            return false;
        }
        if (tag) {
            TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, id);
            return entity.getType().is(tagKey);
        }
        EntityType<?> type = CustomGun.getMcRegistry().getEntityType(id);
        return type != null && entity.getType() == type;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isOffTheGround(Entity entity) {
        Level level = entity.level();
        BlockPos base = entity.blockPosition();
        for (int i = 1; i <= 10; i++) {
            if (!level.getBlockState(base.below(i)).isAir()) {
                return false;
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Entity resolveDragonPart(Entity entity) {
        if (entity instanceof EnderDragonPart part && part.parentMob != null) {
            return part.parentMob;
        }
        return entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 centerOf(Entity entity) {
        if (entity instanceof IGunProjectile) {
            return entity.position();
        }
        return entity.getBoundingBox().getCenter();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 fixedLookAngle(Entity entity) {
        if (entity instanceof IGunProjectile) {
            return MissileMath.fixedLookAngle(entity.getXRot(), entity.getYRot());
        }
        return entity.getLookAngle();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isInLockingAngle(ServerPlayer player, Entity target, MissileData missileData) {
        if (target.level() != player.level() || target.isRemoved()) {
            return false;
        }
        Vec3 vecToTarget = centerOf(target).subtract(player.getEyePosition());
        double angle = MissileMath.angleBetweenRad(player.getLookAngle(), vecToTarget);
        if (angle > MissileMath.degToRad(missileData.maxOffAxisAngleOnLocking())) {
            return false;
        }
        return canSee(player, target, missileData.maxLockingDistance());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isOutOfMaxGuidanceAngle(Entity missile, Entity target, MissileData missileData) {
        if (target.level() != missile.level() || target.isRemoved()) {
            return true;
        }
        Vec3 vecToTarget = centerOf(target).subtract(centerOf(missile));
        double angle = MissileMath.angleBetweenRad(fixedLookAngle(missile), vecToTarget);
        return angle > MissileMath.degToRad(missileData.maxOffAxisAngleOnGuidance());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isOutOfMaxGuidanceAngle(Entity missile, Vec3 targetPos, MissileData missileData) {
        Vec3 vecToTarget = targetPos.subtract(centerOf(missile));
        double angle = MissileMath.angleBetweenRad(fixedLookAngle(missile), vecToTarget);
        if (angle > MissileMath.degToRad(missileData.maxOffAxisAngleOnGuidance())) {
            return true;
        }
        return !canSee(missile, targetPos, missileData.maxLockingDistance());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isRayIntersectingSphere(Vec3 rayOrigin, Vec3 rayEnd, Vec3 sphereCenter,
                                                   double sphereRadius) {
        Vec3 rayDelta = rayEnd.subtract(rayOrigin);
        if (rayDelta.lengthSqr() < 1.0e-12) {
            return false;
        }
        Vec3 rayDirection = rayDelta.normalize();
        Vec3 centerToOrigin = rayOrigin.subtract(sphereCenter);
        double a = rayDirection.dot(rayDirection);
        double b = 2.0 * centerToOrigin.dot(rayDirection);
        double c = centerToOrigin.dot(centerToOrigin) - sphereRadius * sphereRadius;
        double discriminant = b * b - 4.0 * a * c;
        return discriminant >= 0.0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isBoundingBoxOccludedBySphere(Vec3 sourcePos, Entity targetEntity,
                                                         Vec3 sphereCenter, double sphereRadius) {
        AABB box = targetEntity.getBoundingBox();
        Vec3[] corners = {
                new Vec3(box.minX, box.minY, box.minZ),
                new Vec3(box.maxX, box.minY, box.minZ),
                new Vec3(box.minX, box.minY, box.maxZ),
                new Vec3(box.maxX, box.minY, box.maxZ),
                new Vec3(box.minX, box.maxY, box.minZ),
                new Vec3(box.maxX, box.maxY, box.minZ),
                new Vec3(box.minX, box.maxY, box.maxZ),
                new Vec3(box.maxX, box.maxY, box.maxZ)
        };
        for (Vec3 corner : corners) {
            if (!isRayIntersectingSphere(sourcePos, corner, sphereCenter, sphereRadius)) {
                return false;
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canSee(Entity viewer, Entity target, double maxDistance) {
        if (viewer.level() != target.level()) {
            return false;
        }
        Vec3 start = centerOf(viewer);
        Vec3 end = centerOf(target);
        if (start.distanceToSqr(end) > maxDistance * maxDistance) {
            return false;
        }
        return viewer.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, viewer)).getType() == HitResult.Type.MISS;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canSee(Entity viewer, Vec3 position, double maxDistance) {
        Vec3 start = centerOf(viewer);
        if (start.distanceToSqr(position) > maxDistance * maxDistance) {
            return false;
        }
        return viewer.level().clip(new ClipContext(start, position, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, viewer)).getType() == HitResult.Type.MISS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Entity findTargetInLineOfSight(Entity viewer, double maxDistance,
                                                            @Nullable Predicate<Entity> predicate) {
        Vec3 startVec = viewer.getEyePosition();
        Vec3 lookVec = fixedLookAngle(viewer);
        Vec3 endVec = startVec.add(lookVec.scale(maxDistance));
        AABB searchBox = viewer.getBoundingBox().expandTowards(lookVec.scale(maxDistance)).inflate(1.0);
        EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                viewer, startVec, endVec, searchBox,
                entity -> entity != viewer && !entity.isSpectator() && entity.isPickable()
                        && (predicate == null || predicate.test(entity))
                        && canSee(viewer, entity, maxDistance),
                maxDistance * maxDistance);
        return hit == null ? null : hit.getEntity();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Entity> getEntitiesInConeFromCenter(Entity sourceEntity, double coneRadius,
                                                            double coneAngleDeg) {
        List<Entity> result = new ArrayList<>();
        Vec3 lookVec = fixedLookAngle(sourceEntity);
        double coneAngleCos = Math.cos(MissileMath.degToRad(coneAngleDeg));
        Vec3 sourcePos = centerOf(sourceEntity);
        AABB searchBox = new AABB(
                sourcePos.x - coneRadius, sourcePos.y - coneRadius, sourcePos.z - coneRadius,
                sourcePos.x + coneRadius, sourcePos.y + coneRadius, sourcePos.z + coneRadius);
        for (Entity target : sourceEntity.level().getEntities(sourceEntity, searchBox,
                entity -> entity != sourceEntity && !entity.isSpectator() && entity.isPickable())) {
            double distanceSqr = sourcePos.distanceToSqr(centerOf(target));
            if (distanceSqr > coneRadius * coneRadius) {
                continue;
            }
            Vec3 offset = centerOf(target).subtract(sourcePos);
            if (offset.lengthSqr() < 1.0e-9) {
                continue;
            }
            if (lookVec.dot(offset.normalize()) > coneAngleCos) {
                result.add(target);
            }
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static HitResult taczPick(ServerPlayer player, double maxDistance) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(maxDistance));
        return player.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
    }

    // --------State helpers--------

    @NeedHumanReview
    @PureAiGenerated
    private static MissileRuntimeState getOrCreateState(Entity missile) {
        synchronized (STATES) {
            MissileRuntimeState state = STATES.get(missile);
            if (state == null) {
                state = new MissileRuntimeState();
                STATES.put(missile, state);
            }
            return state;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static long currentTick(ServerPlayer player) {
        MinecraftServer server = player.server;
        return server == null ? 0L : server.getTickCount();
    }
}
