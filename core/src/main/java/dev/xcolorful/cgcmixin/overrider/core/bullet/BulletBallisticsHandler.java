package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.breakprogress.BreakProgressManager;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.projectile.physics.IProjectilePhysicsRuntime;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import dev.xcolorful.customgun.core.util.EntityUtils;
import dev.xcolorful.customgun.core.util.RayTraceUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * F08 子弹扩展弹道与命中效果核心逻辑（对应上游 TaCZ Arcana
 * {@code MixinEntityKineticBullet} 的方块穿透/偏转分支、{@code MixinEntityUtil} 的近炸引信、
 * {@code MixinProjectileExplosion} 的爆炸事件与起爆延迟语义），按 CGC 枪射物流程适配：
 * <ul>
 *     <li>{@link #onProcessTickHead}：在枪射物每 tick 开始初始化运行时状态并发布 {@code ON_BULLET_SPAWN}；</li>
 *     <li>{@link #afterPhysicTick}：在 CGC 物理射线后处理近炸引信与方块抗性（穿透/衰减/破坏/累积进度/偏转）；</li>
 *     <li>{@link #handleExplosionHurt}：爆炸伤害事件与击杀事件；</li>
 *     <li>{@link #onProjectileRemoved}：枪射物移除时发布 {@code ON_BULLET_DISCARD}。</li>
 * </ul>
 * CGC 自身的 {@code pierce}（实体穿透数）保持不变；本类只管理 {@code extras.penetration}（方块穿透）与偏转。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletBallisticsHandler {

    private static final double MIN_VELOCITY_SQUARED = 0.01;

    private BulletBallisticsHandler() {
    }

    /**
     * 枪射物每次流程 tick 开头（CGC {@code GunProjectile#processTick} 头部）调用：
     * 服务端初始化运行时状态、发射首个 tick 发布 {@link BulletTriggerType#ON_BULLET_SPAWN}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onProcessTickHead(IProjectileProcessRuntime.TickContext tickContext,
                                         IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (!tickContext.logicalSide.isServer()) {
            return;
        }
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, iGunProjectile);
        BulletRuntimeState state = BulletRuntimeStates.getOrCreate(gunProjectile, extras.penetration());
        if (!state.spawnEventFired) {
            state.spawnEventFired = true;
            OverriderEventBus.post(new BulletEvent(BulletTriggerType.ON_BULLET_SPAWN, gunProjectile,
                    null, null, getOwner(gunProjectile), null, 0.0f));
        }
        if (state.launchPosition == null) {
            state.launchPosition = gunProjectile.position();
            state.launchTick = gunProjectile.tickCount;
        }
    }

    /**
     * 枪射物移除时调用（服务端，Mixin 注入 {@code Entity#remove}）：仅 {@code DISCARDED} 发布
     * {@link BulletTriggerType#ON_BULLET_DISCARD}，与上游 {@code onDiscard} 一致。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onProjectileRemoved(Entity gunProjectile, Entity.RemovalReason reason) {
        if (gunProjectile.level().isClientSide()) {
            return;
        }
        BulletRuntimeState state = BulletRuntimeStates.get(gunProjectile);
        if (reason == Entity.RemovalReason.DISCARDED && (state == null || !state.discardEventFired)) {
            if (state != null) {
                state.discardEventFired = true;
            }
            OverriderEventBus.post(new BulletEvent(BulletTriggerType.ON_BULLET_DISCARD, gunProjectile,
                    null, null, getOwner(gunProjectile), null, 0.0f));
        }
        BulletRuntimeStates.remove(gunProjectile);
    }

    /**
     * CGC {@code ProjectileHitEntityEvent}（伤害执行前）：标记已命中（用于
     * {@code start_explosion_delay_on_impact}），并按穿透衰减/偏转累积的伤害系数缩放基础伤害。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onEntityHitEvent(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity gunProjectile = event.getGunProjectile();
        if (gunProjectile == null) {
            return;
        }
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, event.getIGunProjectile());
        BulletRuntimeState state = BulletRuntimeStates.getOrCreate(gunProjectile, extras.penetration());
        state.impacted = true;
        if (state.damageFactor != 1.0f && event.context.getBaseDamage() != 0.0f) {
            event.context.setBaseDamage(event.context.getBaseDamage() * state.damageFactor);
        }
    }

    /**
     * CGC {@code ProjectileHitEntityFinishEvent}：只标记已命中（伤害已结算，不再缩放伤害）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onEntityHitFinishEvent(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity gunProjectile = event.getGunProjectile();
        if (gunProjectile == null) {
            return;
        }
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, event.getIGunProjectile());
        BulletRuntimeStates.getOrCreate(gunProjectile, extras.penetration()).impacted = true;
    }

    /**
     * CGC {@code ProjectileHitBlockEvent}：标记已命中方块（用于 {@code start_explosion_delay_on_impact}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onBlockHitEvent(ProjectileHitBlockEvent event) {
        Level level = event.getLevel();
        Entity gunProjectile = event.getGunProjectile();
        if (level == null || level.isClientSide() || gunProjectile == null) {
            return;
        }
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, event.getIGunProjectile());
        BulletRuntimeStates.getOrCreate(gunProjectile, extras.penetration()).impacted = true;
    }

    /**
     * {@code start_explosion_delay_on_impact}：为真且尚未命中时抑制引信超时爆炸，
     * 对应上游 {@code onBulletTick} 的 {@code exploded && (impacted || !startExplosionDelayOnImpact)} 条件。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldSuppressFuseExplosion(IGunProjectile iGunProjectile, Entity gunProjectile) {
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, iGunProjectile);
        if (!extras.startExplosionDelayOnImpact()) {
            return false;
        }
        BulletRuntimeState state = BulletRuntimeStates.get(gunProjectile);
        return state == null || !state.impacted;
    }

    /**
     * 爆炸对单个实体的伤害处理（对应上游 {@code MixinProjectileExplosion}）：发布可取消的
     * {@link BulletTriggerType#ON_BULLET_EXPLOSION_HURT}（可修改伤害），造成伤害后若击杀再发布
     * {@link BulletTriggerType#ON_BULLET_EXPLOSION_KILL}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean handleExplosionHurt(Entity exploder, @Nullable Entity owner, Entity victim,
                                              DamageSource source, float amount) {
        if (!(exploder instanceof IGunProjectile) || victim.level().isClientSide()) {
            return EntityUtils.hurt(victim, source, amount);
        }
        BulletEvent hurtEvent = new BulletEvent(BulletTriggerType.ON_BULLET_EXPLOSION_HURT, exploder,
                null, victim, owner, source, amount);
        OverriderEventBus.post(hurtEvent);
        if (hurtEvent.isCanceled()) {
            return false;
        }
        boolean wasAlive = victim.isAlive();
        boolean hurtResult = EntityUtils.hurt(victim, source, hurtEvent.getDamageAmount());
        if (hurtResult && wasAlive && !victim.isAlive()) {
            OverriderEventBus.post(new BulletEvent(BulletTriggerType.ON_BULLET_EXPLOSION_KILL, exploder,
                    null, victim, owner, source, hurtEvent.getDamageAmount()));
        }
        return hurtResult;
    }

    /**
     * 普通弹孔开关 {@code render_normal_bullet_hole}，供 CGC 默认方块命中弹孔重定向使用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldRenderNormalBulletHole(IGunProjectile iGunProjectile, Entity gunProjectile) {
        return BulletExtrasLookup.getBulletExtras(gunProjectile, iGunProjectile).renderNormalBulletHole();
    }

    /**
     * CGC {@code ProjectilePhysicsManager#physicTick} 尾部调用（服务端）：在 CGC 默认方块/实体射线后
     * 处理近炸引信目标与扩展方块抗性流程。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void afterPhysicTick(IProjectileProcessRuntime.TickContext tickContext,
                                       IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (!tickContext.logicalSide.isServer()) {
            return;
        }
        BulletExtraHolder extras = BulletExtrasLookup.getBulletExtras(gunProjectile, iGunProjectile);
        BulletRuntimeState state = BulletRuntimeStates.getOrCreate(gunProjectile, extras.penetration());
        if (state.launchPosition == null) {
            state.launchPosition = gunProjectile.position();
            state.launchTick = gunProjectile.tickCount;
        }
        addProximityTarget(tickContext, iGunProjectile, gunProjectile, extras, state);
        handleBlockPass(tickContext, iGunProjectile, gunProjectile, extras, state);
    }

    /**
     * 近炸引信：满足起爆距离、已解除保险（arming ticks / arming distance）且速度高于
     * {@code proximity_fuze_min_speed} 时，在 CGC 裁剪后的本 tick 线段附近寻找最近实体并注入
     * {@code entityHitResults}，由 CGC 正常实体命中流程结算伤害与爆炸。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void addProximityTarget(IProjectileProcessRuntime.TickContext tickContext,
                                           IGunProjectile iGunProjectile, Entity gunProjectile,
                                           BulletExtraHolder extras, BulletRuntimeState state) {
        float range = extras.proximityFuzeRange();
        if (range <= 0.0f) {
            return;
        }
        _ExplosionData explosionData = iGunProjectile.getExplosionData(gunProjectile);
        if (explosionData == null || !explosionData.getEnableExplode()) {
            return;
        }
        if (!isProximityFuzeArmed(state, extras, gunProjectile)) {
            return;
        }
        Vec3 movement = gunProjectile.getDeltaMovement();
        float minSpeed = extras.proximityFuzeMinSpeed();
        if (minSpeed > 0.0f && movement.lengthSqr() <= (double) minSpeed * (double) minSpeed) {
            return;
        }
        Level level = gunProjectile.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        Vec3 start = tickContext.startPos != null ? tickContext.startPos : gunProjectile.position();
        Vec3 end = tickContext.endPos != null ? tickContext.endPos : start.add(movement);
        Entity owner = getOwner(gunProjectile);
        AABB searchBox = gunProjectile.getBoundingBox().inflate(range).expandTowards(movement).inflate(1.0);
        List<Entity> candidates = level.getEntities(gunProjectile, searchBox,
                ProjectilePhysicsManager.PROJECTILE_TARGET_ENTITY_FILTER);
        Entity best = null;
        Vec3 bestCenter = null;
        double bestOrder = Double.MAX_VALUE;
        for (Entity candidate : candidates) {
            if (containsEntity(tickContext.entityHitResults, candidate)) {
                continue;
            }
            Vec3 center = EntityUtils.Hitbox.getTracedHitbox(candidate, owner).getCenter();
            double distanceSqr = distanceToSegmentSqr(center, start, end);
            if (distanceSqr > (double) range * (double) range) {
                continue;
            }
            if (ProjectilePhysicsManager.INSTANCE.createWithFilter(candidate, center, false, gunProjectile) == null) {
                continue;
            }
            double order = center.distanceToSqr(start);
            if (order < bestOrder) {
                best = candidate;
                bestCenter = center;
                bestOrder = order;
            }
        }
        if (best == null || bestCenter == null) {
            return;
        }
        if (tickContext.entityHitResults == null) {
            tickContext.entityHitResults = new ArrayList<>();
        }
        tickContext.entityHitResults.add(new IProjectilePhysicsRuntime.EntityHitResult(best, bestCenter, false));
        tickContext.entityHitResults.sort(Comparator.comparingDouble(result ->
                result.hitPos() == null ? Double.MAX_VALUE : result.hitPos().distanceToSqr(start)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isProximityFuzeArmed(BulletRuntimeState state, BulletExtraHolder extras,
                                                Entity gunProjectile) {
        if (state.proximityFuzeArmed) {
            return true;
        }
        Vec3 launchPosition = state.launchPosition != null ? state.launchPosition : gunProjectile.position();
        if (state.launchPosition == null) {
            state.launchPosition = launchPosition;
            state.launchTick = gunProjectile.tickCount;
        }
        int armingTicks = Math.max(0, Math.max(extras.proximityFuzeArmingTicks(),
                extras.missileData().proximityFuzeArmingTicks()));
        float armingDistance = Math.max(0.0f, Math.max(extras.proximityFuzeArmingDistance(),
                extras.missileData().proximityFuzeArmingDistance()));
        int elapsedTicks = Math.max(0, gunProjectile.tickCount - state.launchTick);
        double traveledSqr = gunProjectile.position().distanceToSqr(launchPosition);
        state.proximityFuzeArmed = elapsedTicks >= armingTicks
                && traveledSqr >= (double) armingDistance * (double) armingDistance;
        return state.proximityFuzeArmed;
    }

    /**
     * 方块抗性流程（对应上游 {@code redirectRayTraceBlocks} 中的方块处理分支）：
     * 穿透层数足够时触发穿透事件并扣减穿透值、应用衰减、按需破坏方块/发送穿透弹孔；
     * 穿透不足时按 {@code penetration / resistance} 累积 F29 破坏进度，打满后破坏并按剩余伤害继续穿透；
     * 方块可偏转时按入射角与偏转次数反射速度并触发偏转事件。未处理（无抗性条目或停止）时保留
     * {@code tickContext.blockHitResult} 交由 CGC 默认方块命中流程（爆炸/普通弹孔/移除）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void handleBlockPass(IProjectileProcessRuntime.TickContext tickContext,
                                        IGunProjectile iGunProjectile, Entity gunProjectile,
                                        BulletExtraHolder extras, BulletRuntimeState state) {
        BlockHitResult current = tickContext.blockHitResult;
        if (current == null || current.getType() == HitResult.Type.MISS) {
            return;
        }
        if (state.maxPenetration <= 0 && !extras.deflection()) {
            return;
        }
        Level level = gunProjectile.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 start = tickContext.startPos;
        Vec3 movement = tickContext.deltaMovement != null ? tickContext.deltaMovement : gunProjectile.getDeltaMovement();
        if (start == null || movement == null) {
            return;
        }
        Vec3 end = start.add(movement);
        Entity owner = getOwner(gunProjectile);
        if (state.walkedBlocks.contains(current.getBlockPos().asLong())) {
            current = findNextBlock(serverLevel, start, end, gunProjectile, state);
            if (current == null) {
                tickContext.blockHitResult = missHit(start, end);
                return;
            }
        }
        while (current != null && current.getType() != HitResult.Type.MISS) {
            BlockPos pos = current.getBlockPos();
            BlockState blockState = serverLevel.getBlockState(pos);
            BlockResistanceData resistance = BulletResistanceResolver.resolve(extras, blockState);
            if (resistance == null) {
                tickContext.blockHitResult = current;
                return;
            }
            state.impacted = true;
            if (state.penetration > 0 && state.penetration >= resistance.resistance()) {
                BulletEvent penetrateEvent = new BulletEvent(BulletTriggerType.ON_BULLET_PENETRATE,
                        gunProjectile, current, null, owner, null, 0.0f);
                OverriderEventBus.post(penetrateEvent);
                if (penetrateEvent.isCanceled()) {
                    tickContext.blockHitResult = current;
                    return;
                }
                state.penetration -= resistance.resistance();
                boolean stopped = false;
                if (extras.penetrationDecay() && state.maxPenetration > 0) {
                    float factor = Mth.clamp((float) state.penetration / (float) state.maxPenetration, 0.0f, 1.0f);
                    state.damageFactor *= factor;
                    Vec3 decayed = gunProjectile.getDeltaMovement().scale(factor);
                    gunProjectile.setDeltaMovement(decayed);
                    tickContext.deltaMovement = decayed;
                    stopped = decayed.lengthSqr() < MIN_VELOCITY_SQUARED;
                }
                boolean shouldDestroy = resistance.destroyable()
                        && BreakProgressManager.shouldAllowDestruction(resistance.bypassGlobalDestroyLimit());
                if (shouldDestroy) {
                    serverLevel.levelEvent(2001, pos, Block.getId(blockState));
                    serverLevel.destroyBlock(pos, false, owner);
                    state.walkedBlocks.add(pos.asLong());
                    if (stopped) {
                        tickContext.blockHitResult = current;
                        return;
                    }
                    if (tryDeflect(serverLevel, gunProjectile, iGunProjectile, extras, state, current, resistance)) {
                        tickContext.blockHitResult = missHit(start, end);
                        return;
                    }
                    current = findNextBlock(serverLevel, start, end, gunProjectile, state);
                    if (current == null) {
                        tickContext.blockHitResult = missHit(start, end);
                        return;
                    }
                    continue;
                }
                if (resistance.showParticle()) {
                    serverLevel.levelEvent(2001, pos, Block.getId(blockState));
                }
                state.walkedBlocks.add(pos.asLong());
                if (extras.renderPenetrationBulletHole()) {
                    BulletVisuals.sendBulletHole(serverLevel, current, iGunProjectile, gunProjectile);
                    if (!stopped) {
                        BlockHitResult exitHit = BulletVisuals.findExitHit(serverLevel, current, start, end, gunProjectile);
                        if (exitHit != null) {
                            BulletVisuals.sendBulletHole(serverLevel, exitHit, iGunProjectile, gunProjectile);
                        }
                    }
                }
                if (stopped) {
                    tickContext.blockHitResult = current;
                    return;
                }
                if (tryDeflect(serverLevel, gunProjectile, iGunProjectile, extras, state, current, resistance)) {
                    tickContext.blockHitResult = missHit(start, end);
                    return;
                }
                current = findNextBlock(serverLevel, start, end, gunProjectile, state);
                if (current == null) {
                    tickContext.blockHitResult = missHit(start, end);
                    return;
                }
                continue;
            }
            if (state.penetration > 0
                    && resistance.destroyable()
                    && BreakProgressManager.shouldAllowDestruction(resistance.bypassGlobalDestroyLimit())) {
                float damage = (float) state.penetration / (float) resistance.resistance();
                BreakProgressManager.BreakResult breakResult = BreakProgressManager.updateDamage(serverLevel, pos, damage);
                if (breakResult.broken()) {
                    serverLevel.levelEvent(2001, pos, Block.getId(blockState));
                    serverLevel.destroyBlock(pos, false, owner);
                    state.walkedBlocks.add(pos.asLong());
                    state.penetration = (int) (breakResult.remainingDamage() * (float) resistance.resistance());
                    if (tryDeflect(serverLevel, gunProjectile, iGunProjectile, extras, state, current, resistance)) {
                        tickContext.blockHitResult = missHit(start, end);
                        return;
                    }
                    current = findNextBlock(serverLevel, start, end, gunProjectile, state);
                    if (current == null) {
                        tickContext.blockHitResult = missHit(start, end);
                        return;
                    }
                    continue;
                }
            }
            if (tryDeflect(serverLevel, gunProjectile, iGunProjectile, extras, state, current, resistance)) {
                tickContext.blockHitResult = missHit(start, end);
                return;
            }
            tickContext.blockHitResult = current;
            return;
        }
    }

    /**
     * 尝试偏转（对应上游 {@code tryDeflection}）：方块条目可偏转、子弹启用偏转且未超过
     * {@code max_deflection_count}、入射角不小于 {@code min_incidence_angle}、事件未取消时，
     * 反射速度（乘以 {@code deflection_speed_factor}）、按 {@code deflection_damage_factor} 降低后续伤害，
     * 将子弹移到命中点并发送偏转弹孔。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static boolean tryDeflect(ServerLevel level, Entity gunProjectile, IGunProjectile iGunProjectile,
                                      BulletExtraHolder extras, BulletRuntimeState state,
                                      BlockHitResult hitResult, BlockResistanceData resistance) {
        if (!resistance.deflectable()) {
            return false;
        }
        if (!extras.deflection() || state.deflectionCount >= extras.maxDeflectionCount()) {
            return false;
        }
        Vec3 movement = gunProjectile.getDeltaMovement();
        if (movement.lengthSqr() < 1.0E-12) {
            return false;
        }
        Vec3 bulletDir = movement.normalize();
        Direction face = hitResult.getDirection();
        Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
        double dot = bulletDir.dot(normal);
        double incidenceAngle = Math.toDegrees(Math.acos(Math.min(1.0, Math.abs(dot))));
        if (incidenceAngle < (double) extras.minIncidenceAngle()) {
            return false;
        }
        Vec3 reflectDir = bulletDir.subtract(normal.scale(2.0 * dot));
        BulletEvent deflectEvent = new BulletEvent(BulletTriggerType.ON_BULLET_DEFLECT,
                gunProjectile, hitResult, null, getOwner(gunProjectile), null, 0.0f);
        OverriderEventBus.post(deflectEvent);
        if (deflectEvent.isCanceled()) {
            return false;
        }
        double speed = movement.length() * (double) extras.deflectionSpeedFactor();
        gunProjectile.setDeltaMovement(reflectDir.scale(speed));
        state.damageFactor *= extras.deflectionDamageFactor();
        state.deflectionCount++;
        state.impacted = true;
        gunProjectile.setPos(hitResult.getLocation());
        state.walkedBlocks.add(hitResult.getBlockPos().asLong());
        if (extras.renderDeflectionBulletHole()) {
            BulletVisuals.sendBulletHole(level, hitResult, iGunProjectile, gunProjectile);
        }
        return true;
    }

    /**
     * 在 {@code [start, end]} 线段上重新查找忽略已穿透/已破坏方块后的下一个方块命中
     * （替代上游自定义 {@code BlockRayTrace} 中按 {@code walkedBlocks} 过滤的逻辑）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable BlockHitResult findNextBlock(ServerLevel level, Vec3 start, Vec3 end,
                                                          Entity projectile, BulletRuntimeState state) {
        if (start.equals(end)) {
            return null;
        }
        ClipContext clipContext = new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, projectile);
        Predicate<BlockState> ignoreFilter = ProjectilePhysicsManager.PROJECTILE_TARGET_BLOCK_FILTER;
        BiFunction<Object, BlockPos, @Nullable BlockHitResult> consumer = (context, pos) -> {
            if (state.walkedBlocks.contains(pos.asLong())) {
                return null;
            }
            BlockState blockState = level.getBlockState(pos);
            if (ignoreFilter.test(blockState)) {
                return null;
            }
            FluidState fluidState = level.getFluidState(pos);
            VoxelShape blockShape = clipContext.getBlockShape(blockState, level, pos);
            BlockHitResult blockHit = level.clipWithInteractionOverride(start, end, pos, blockShape, blockState);
            VoxelShape fluidShape = clipContext.getFluidShape(fluidState, level, pos);
            BlockHitResult fluidHit = fluidShape.clip(start, end, pos);
            double blockDistance = blockHit == null ? Double.MAX_VALUE
                    : start.distanceToSqr(blockHit.getLocation());
            double fluidDistance = fluidHit == null ? Double.MAX_VALUE
                    : start.distanceToSqr(fluidHit.getLocation());
            BlockHitResult hit = blockDistance <= fluidDistance ? blockHit : fluidHit;
            if (hit == null || hit.getType() == HitResult.Type.MISS) {
                return null;
            }
            return new BlockHitResult(hit.getLocation(), hit.getDirection(), pos.immutable(), hit.isInside());
        };
        Function<Object, @Nullable BlockHitResult> missFactory = context -> null;
        return RayTraceUtils.BlockTrace.traverseBlocks(start, end, null, consumer, missFactory);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static BlockHitResult missHit(@Nullable Vec3 start, Vec3 end) {
        Vec3 delta = start == null ? Vec3.ZERO : start.subtract(end);
        return BlockHitResult.miss(end, Direction.getNearest(delta.x, delta.y, delta.z), BlockPos.containing(end));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Entity getOwner(Entity gunProjectile) {
        return gunProjectile instanceof Projectile projectile ? projectile.getOwner() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean containsEntity(@Nullable List<IProjectilePhysicsRuntime.EntityHitResult> results,
                                          Entity entity) {
        if (results == null) {
            return false;
        }
        for (IProjectilePhysicsRuntime.EntityHitResult result : results) {
            if (result.entity() == entity) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double distanceToSegmentSqr(Vec3 point, Vec3 start, Vec3 end) {
        double dx = end.x - start.x;
        double dy = end.y - start.y;
        double dz = end.z - start.z;
        double px = point.x - start.x;
        double py = point.y - start.y;
        double pz = point.z - start.z;
        double lengthSqr = dx * dx + dy * dy + dz * dz;
        double t = lengthSqr > 0.0 ? Math.max(0.0, Math.min(1.0, (px * dx + py * dy + pz * dz) / lengthSqr)) : 0.0;
        double x = px - t * dx;
        double y = py - t * dy;
        double z = pz - t * dz;
        return x * x + y * y + z * z;
    }
}
