package dev.xcolorful.cgcmixin.overrider.core.dash;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 单个实体的冲刺运行实例（对应上游 TaCZ Arcana {@code DashInstance}）。
 * <p>
 * 与上游仅支持 {@code ServerPlayer} 且通过 S2C 消息同步速度不同，这里面向任意 {@link LivingEntity}，
 * 每 tick 设置 {@code deltaMovement} 后标记 {@code hurtMarked} 由原版实体追踪/玩家速度同步包下发。
 * 上游在 {@code applyEnvironment=true} 时不设置 {@code hurtMarked}（由技能环境管线同步），
 * Overrider 尚无该管线，因此始终标记同步。
 */
@NeedHumanReview
@PureAiGenerated
public final class DashInstance {

    private static final double MIN_SPEED = 0.1;
    private static final double WALL_JUMP_Y = 0.42;
    private static final double COLLISION_INFLATE = 0.5;

    private final LivingEntity entity;
    private final DashMode mode;
    private final Vec3 direction;
    private final double drag;
    private final int durationTicks;
    private final int cooldownTicks;
    private final boolean applyEnvironment;
    private final ResourceLocation damageType;
    private final float impactDamage;
    private final float selfImpactDamage;
    private double speed;
    private int elapsedTicks;

    public DashInstance(LivingEntity entity, DashMode mode, Vec3 direction, double speed, double drag,
                        int durationTicks, int cooldownTicks, boolean applyEnvironment,
                        ResourceLocation damageType, float impactDamage, float selfImpactDamage) {
        this.entity = entity;
        this.mode = mode;
        this.direction = direction;
        this.speed = speed;
        this.drag = drag;
        this.durationTicks = durationTicks;
        this.cooldownTicks = cooldownTicks;
        this.applyEnvironment = applyEnvironment;
        this.damageType = damageType;
        this.impactDamage = impactDamage;
        this.selfImpactDamage = selfImpactDamage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public DashMode getMode() {
        return this.mode;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vec3 getDirection() {
        return this.direction;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getSpeed() {
        return this.speed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getDurationTicks() {
        return this.durationTicks;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getRemainingTicks() {
        return this.durationTicks > 0 ? Math.max(0, this.durationTicks - this.elapsedTicks) : -1;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getCooldownTicks() {
        return this.cooldownTicks;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isApplyEnvironment() {
        return this.applyEnvironment;
    }

    /**
     * 推进一个服务端 tick；返回 {@code false} 表示冲刺已结束（调用方负责移除并进入冷却）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean tick() {
        if (!this.entity.isAlive() || this.entity.isRemoved() || this.speed < MIN_SPEED
                || (this.durationTicks > 0 && this.elapsedTicks >= this.durationTicks)) {
            this.finish();
            return false;
        }

        this.applyMovement();
        this.handleEntityCollision();

        if (this.checkBlockCollision()) {
            this.finish();
            return false;
        }

        this.speed *= this.drag;
        this.elapsedTicks++;
        return true;
    }

    /**
     * 结束冲刺时恢复 {@code BLINK} 修改的物理状态并清空速度；其他模式保留当前速度交由原版摩擦衰减。
     */
    @NeedHumanReview
    @PureAiGenerated
    public void finish() {
        if (this.mode == DashMode.BLINK) {
            this.entity.noPhysics = false;
            this.setVelocity(Vec3.ZERO);
        }
    }

    private void applyMovement() {
        Vec3 currentVel = this.direction.scale(this.speed);
        switch (this.mode) {
            case BLINK -> {
                this.entity.noPhysics = true;
                this.setVelocity(currentVel);
            }
            case GROUND_FOLLOW -> {
                Level level = this.entity.level();
                BlockPos frontPos = this.entity.blockPosition().relative(this.entity.getDirection());
                BlockState frontState = level.getBlockState(frontPos);
                if (frontState.isRedstoneConductor(level, frontPos)) {
                    BlockPos abovePos = frontPos.above();
                    if (!level.getBlockState(abovePos).isSolidRender(level, abovePos)) {
                        this.setVelocity(new Vec3(currentVel.x, WALL_JUMP_Y, currentVel.z));
                    }
                } else {
                    this.setVelocity(currentVel);
                }
            }
            default -> this.setVelocity(currentVel);
        }
    }

    private void setVelocity(Vec3 velocity) {
        this.entity.setDeltaMovement(velocity);
        this.entity.hurtMarked = true;
    }

    private boolean checkBlockCollision() {
        if (this.mode == DashMode.BLINK) {
            return false;
        }
        if (this.entity.horizontalCollision || this.entity.minorHorizontalCollision) {
            this.applyRecoil();
            return true;
        }
        return false;
    }

    private void handleEntityCollision() {
        if (this.impactDamage <= 0.0f) {
            return;
        }
        List<Entity> targets = this.entity.level().getEntities(this.entity,
                this.entity.getBoundingBox().inflate(COLLISION_INFLATE),
                candidate -> candidate instanceof LivingEntity);
        if (targets.isEmpty()) {
            return;
        }
        DamageSource damageSource = this.createDamageSource();
        for (Entity target : targets) {
            if (target instanceof LivingEntity livingTarget) {
                livingTarget.hurt(damageSource, this.impactDamage);
            }
        }
    }

    private void applyRecoil() {
        if (this.selfImpactDamage <= 0.0f) {
            return;
        }
        this.entity.hurt(this.createDamageSource(), this.selfImpactDamage);
    }

    private DamageSource createDamageSource() {
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, this.damageType);
        Holder<DamageType> holder = this.entity.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(key)
                .orElse(null);
        if (holder == null) {
            return this.entity.damageSources().generic();
        }
        return new DamageSource(holder, this.entity);
    }
}
