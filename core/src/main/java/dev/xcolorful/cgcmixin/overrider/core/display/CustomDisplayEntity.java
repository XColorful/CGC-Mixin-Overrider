package dev.xcolorful.cgcmixin.overrider.core.display;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * F18 自定义展示实体（对应上游 {@code 0common/.../entity/CustomDisplayEntity}）。
 * <p>
 * 继承 {@link LivingEntity} 以支持可选最大生命、受伤、死亡与死亡动画委托；默认无碰撞、无重力、
 * 不可推动、不持久化。渲染参数保存在同步的 {@code CompoundTag}（{@link #DATA_ACCESSOR}），
 * 服务端修改后通过实体数据同步到客户端。
 * <p>
 * 注入点（tick/移除/死亡/广播可见性）由 {@link CustomDisplayManager} 初始化为委托；
 * 未注册委托时服务端实体在 tick 中自行 {@link #discard()}，避免泄漏。
 */
@NeedHumanReview
@PureAiGenerated
public class CustomDisplayEntity extends LivingEntity {

    public static final String KEY_MODEL_ID = "modelID";
    public static final String KEY_TEXTURE_ID = "textureID";
    public static final String KEY_ANIMATION_ID = "animationID";
    public static final String KEY_ANIMATION_NAME = "animationName";
    public static final String KEY_ANIMATION_DELAY = "animationDelay";
    public static final String KEY_DEATH_ANIMATION_NAME = "deathAnimationName";
    public static final String KEY_VISIBLE = "visible";
    public static final String KEY_SCALE = "scale";
    public static final String KEY_DIMENSION_WIDTH = "dimensionWidth";
    public static final String KEY_DIMENSION_HEIGHT = "dimensionHeight";
    public static final String KEY_MAX_HEALTH = "maxHealth";

    public static final EntityDataAccessor<CompoundTag> DATA_ACCESSOR = SynchedEntityData.defineId(
            CustomDisplayEntity.class, EntityDataSerializers.COMPOUND_TAG);

    @FunctionalInterface
    public interface EntityDelegate {
        @NeedHumanReview
        @PureAiGenerated
        void accept(CustomDisplayEntity entity);
    }

    @FunctionalInterface
    public interface BroadcastDelegate {
        @NeedHumanReview
        @PureAiGenerated
        @Nullable Boolean test(CustomDisplayEntity entity, Player player);
    }

    private static volatile @Nullable EntityDelegate serverTickDelegate;
    private static volatile @Nullable EntityDelegate clientTickDelegate;
    private static volatile @Nullable EntityDelegate serverRemoveDelegate;
    private static volatile @Nullable EntityDelegate clientRemoveDelegate;
    private static volatile @Nullable EntityDelegate serverDeathDelegate;
    private static volatile @Nullable EntityDelegate clientDeathDelegate;
    private static volatile @Nullable BroadcastDelegate serverBroadcastDelegate;

    private @Nullable List<String> immuneTable;
    private boolean immuneExceptPlayer;

    public CustomDisplayEntity(EntityType<? extends CustomDisplayEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setServerTickDelegate(@Nullable EntityDelegate delegate) {
        serverTickDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setClientTickDelegate(@Nullable EntityDelegate delegate) {
        clientTickDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setServerRemoveDelegate(@Nullable EntityDelegate delegate) {
        serverRemoveDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setClientRemoveDelegate(@Nullable EntityDelegate delegate) {
        clientRemoveDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setServerDeathDelegate(@Nullable EntityDelegate delegate) {
        serverDeathDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setClientDeathDelegate(@Nullable EntityDelegate delegate) {
        clientDeathDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setServerBroadcastDelegate(@Nullable BroadcastDelegate delegate) {
        serverBroadcastDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    @NeedHumanReview
    @PureAiGenerated
    public CompoundTag getRenderData() {
        return this.entityData.get(DATA_ACCESSOR);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setRenderData(CompoundTag renderData) {
        this.entityData.set(DATA_ACCESSOR, renderData == null ? new CompoundTag() : renderData.copy(), true);
        this.refreshDimensions();
    }

    /**
     * 以函数方式更新同步渲染数据（参数更新，例如可见性、缩放或动画名）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public void updateRenderData(java.util.function.UnaryOperator<CompoundTag> updater) {
        CompoundTag updated = this.getRenderData().copy();
        CompoundTag result = updater.apply(updated);
        this.setRenderData(result == null ? updated : result);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setImmuneTable(@Nullable List<String> immuneTable, boolean immuneExceptPlayer) {
        this.immuneTable = immuneTable == null ? null : List.copyOf(immuneTable);
        this.immuneExceptPlayer = immuneExceptPlayer;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable List<String> getImmuneTable() {
        return this.immuneTable == null ? null : Collections.unmodifiableList(this.immuneTable);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isImmuneExceptPlayer() {
        return this.immuneExceptPlayer;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isRenderVisible() {
        CompoundTag data = this.getRenderData();
        return !data.contains(KEY_VISIBLE) || data.getBoolean(KEY_VISIBLE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getRenderScale() {
        CompoundTag data = this.getRenderData();
        float scale = data.contains(KEY_SCALE) ? data.getFloat(KEY_SCALE) : 1.0f;
        return Float.isFinite(scale) && scale > 0.0f ? scale : 1.0f;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            EntityDelegate delegate = clientTickDelegate;
            if (delegate != null) {
                delegate.accept(this);
            }
        } else {
            EntityDelegate delegate = serverTickDelegate;
            if (delegate != null) {
                delegate.accept(this);
            } else {
                this.discard();
            }
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public EntityDimensions getDimensions(Pose pose) {
        CompoundTag data = this.getRenderData();
        if (data.contains(KEY_DIMENSION_WIDTH) && data.contains(KEY_DIMENSION_HEIGHT)) {
            float width = data.getFloat(KEY_DIMENSION_WIDTH);
            float height = data.getFloat(KEY_DIMENSION_HEIGHT);
            if (Float.isFinite(width) && Float.isFinite(height) && width > 0.0f && height > 0.0f) {
                return EntityDimensions.scalable(width, height);
            }
        }
        return super.getDimensions(pose);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isPickable() {
        return this.getRenderData().contains(KEY_MAX_HEALTH);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isInvulnerableTo(DamageSource source) {
        return this.isInvulnerable() || super.isInvulnerableTo(source);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (this.immuneExceptPlayer && !(source.getDirectEntity() instanceof Player) && !(source.getEntity() instanceof Player)) {
            return false;
        }
        List<String> table = this.immuneTable;
        if (table != null) {
            Holder<DamageType> typeHolder = source.typeHolder();
            if (typeHolder instanceof Holder.Reference<DamageType> reference) {
                String damageTypeId = reference.key().location().toString();
                // 上游使用 key().registry().toString()（注册表 ID），此处同时兼容伤害类型 ID 与上游写法
                String registryId = reference.key().registry().toString();
                if (table.contains(damageTypeId) || table.contains(registryId)) {
                    return false;
                }
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean broadcastToPlayer(ServerPlayer player) {
        BroadcastDelegate delegate = serverBroadcastDelegate;
        if (delegate != null) {
            Boolean result = delegate.test(this, player);
            if (result != null) {
                return result;
            }
        }
        return super.broadcastToPlayer(player);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            this.setRemoved(RemovalReason.KILLED);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ACCESSOR, new CompoundTag());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_ACCESSOR.equals(accessor)) {
            this.refreshDimensions();
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("data", Tag.TAG_COMPOUND)) {
            this.setRenderData(tag.getCompound("data"));
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.put("data", this.getRenderData());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        EntityDelegate delegate = this.level().isClientSide ? clientRemoveDelegate : serverRemoveDelegate;
        if (delegate != null) {
            delegate.accept(this);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void tickDeath() {
        super.tickDeath();
        EntityDelegate delegate = this.level().isClientSide ? clientDeathDelegate : serverDeathDelegate;
        if (delegate != null) {
            delegate.accept(this);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public Iterable<ItemStack> getArmorSlots() {
        return Collections.emptyList();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isPushable() {
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean save(CompoundTag tag) {
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean saveAsPassenger(CompoundTag tag) {
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean displayFireAnimation() {
        return false;
    }

    /**
     * 返回当前实体类型注册引用；未注册时返回 null。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EntityType<CustomDisplayEntity> getEntityType() {
        try {
            return CustomDisplayEntities.CUSTOM_DISPLAY.get();
        } catch (RuntimeException error) {
            return null;
        }
    }
}
