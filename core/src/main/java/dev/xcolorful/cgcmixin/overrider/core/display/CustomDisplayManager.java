package dev.xcolorful.cgcmixin.overrider.core.display;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * F18 服务端自定义展示实体管理器（对应上游 {@code server/skill/CustomDisplayManager}）。
 * <ul>
 *     <li>维护实体到实例的映射，并挂载实体 tick/移除/死亡/广播可见性委托；</li>
 *     <li>提供 spawn/update/remove 接口，供 F14 技能动作（{@code CustomDisplay}）、F08 弹道命中表现
 *     或调试指令调用；</li>
 *     <li>免疫表与最大生命由 {@link CustomDisplayEntity} 消费；</li>
 *     <li>Snowstorm 粒子通过 {@link CustomDisplayParticleHook} 预留（F19 阻塞）。</li>
 * </ul>
 * 服务端创建/更新/销毁与参数同步全部复用原版实体生成与 {@code SynchedEntityData}，
 * 不额外占用网络消息 ID。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayManager {

    private static final Map<CustomDisplayEntity, CustomDisplayInstance> INSTANCES = new LinkedHashMap<>();
    private static volatile @Nullable CustomDisplayParticleHook particleHook;

    private CustomDisplayManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        CustomDisplayEntity.setServerTickDelegate(CustomDisplayManager::tickEntity);
        CustomDisplayEntity.setServerRemoveDelegate(CustomDisplayManager::onRemoveEntity);
        CustomDisplayEntity.setServerDeathDelegate(CustomDisplayManager::onDeath);
        CustomDisplayEntity.setServerBroadcastDelegate(CustomDisplayManager::isBroadcastTo);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setParticleHook(@Nullable CustomDisplayParticleHook hook) {
        particleHook = hook;
    }

    /**
     * 在指定服务端世界生成展示实体。目标实体可为空（仅位置展示）。
     *
     * @return 成功生成的实体；实体类型未注册或创建失败时返回 null
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CustomDisplayEntity spawn(ServerLevel level, Vec3 position, float yaw, float pitch,
                                                     @Nullable Entity target, CustomDisplaySpec spec) {
        EntityType<CustomDisplayEntity> type = CustomDisplayEntity.getEntityType();
        if (type == null) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Custom display entity type is not registered");
            return null;
        }
        CustomDisplayEntity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.moveTo(position.x, position.y, position.z, yaw, pitch);
        applySpec(entity, spec);

        CustomDisplayInstance instance = new CustomDisplayInstance(entity, target, spec);
        if (spec.maxHealth() != null) {
            if (entity.getAttribute(Attributes.MAX_HEALTH) != null) {
                entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(spec.maxHealth());
            }
            entity.setHealth(spec.maxHealth().floatValue());
            entity.setInvulnerable(false);
        }
        if (spec.entityName() != null) {
            entity.setCustomName(net.minecraft.network.chat.Component.literal(spec.entityName()));
        }

        if (!level.addFreshEntity(entity)) {
            return null;
        }
        INSTANCES.put(entity, instance);
        CustomDisplayParticleHook hook = particleHook;
        if (hook != null) {
            hook.onServerSpawn(entity, spec);
        }
        return entity;
    }

    /**
     * 便捷重载：以目标实体当前位置/朝向生成展示实体。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CustomDisplayEntity spawnAt(Entity anchor, CustomDisplaySpec spec) {
        if (!(anchor.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        return spawn(serverLevel, anchor.position(), anchor.getYRot(), anchor.getXRot(), anchor, spec);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applySpec(CustomDisplayEntity entity, CustomDisplaySpec spec) {
        CompoundTag data = new CompoundTag();
        data.putString(CustomDisplayEntity.KEY_MODEL_ID, spec.modelId());
        data.putString(CustomDisplayEntity.KEY_TEXTURE_ID, spec.textureId());
        data.putString(CustomDisplayEntity.KEY_ANIMATION_ID, spec.animationId() == null ? "" : spec.animationId());
        data.putString(CustomDisplayEntity.KEY_ANIMATION_NAME, spec.animationName() == null ? "" : spec.animationName());
        data.putInt(CustomDisplayEntity.KEY_ANIMATION_DELAY, spec.animationDelay());
        if (spec.deathAnimationName() != null) {
            data.putString(CustomDisplayEntity.KEY_DEATH_ANIMATION_NAME, spec.deathAnimationName());
        }
        data.putBoolean(CustomDisplayEntity.KEY_VISIBLE, spec.visible());
        data.putFloat(CustomDisplayEntity.KEY_SCALE, spec.scale());
        if (spec.dimensionWidth() != null && spec.dimensionHeight() != null) {
            data.putFloat(CustomDisplayEntity.KEY_DIMENSION_WIDTH, spec.dimensionWidth());
            data.putFloat(CustomDisplayEntity.KEY_DIMENSION_HEIGHT, spec.dimensionHeight());
        }
        if (spec.maxHealth() != null) {
            data.putDouble(CustomDisplayEntity.KEY_MAX_HEALTH, spec.maxHealth());
        }
        entity.setRenderData(data);
        entity.setImmuneTable(spec.immuneTable(), spec.immuneExceptPlayer());
    }

    /**
     * 更新已存在实体的同步渲染数据（动画、可见性、缩放等参数）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean update(CustomDisplayEntity entity, UnaryOperator<CompoundTag> updater) {
        if (entity.isRemoved()) {
            return false;
        }
        entity.updateRenderData(updater);
        return true;
    }

    /**
     * 请求移除展示实体并清理实例映射。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean remove(CustomDisplayEntity entity) {
        if (entity == null) {
            return false;
        }
        boolean existed = INSTANCES.remove(entity) != null;
        entity.discard();
        if (existed) {
            CustomDisplayParticleHook hook = particleHook;
            if (hook != null) {
                hook.onRemove(entity);
            }
        }
        return existed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CustomDisplayInstance getInstance(CustomDisplayEntity entity) {
        return INSTANCES.get(entity);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<CustomDisplayEntity, CustomDisplayInstance> getInstances() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(INSTANCES));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isManaged(CustomDisplayEntity entity) {
        return INSTANCES.containsKey(entity);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void tickEntity(CustomDisplayEntity entity) {
        CustomDisplayInstance instance = INSTANCES.get(entity);
        if (instance == null) {
            entity.discard();
            return;
        }
        instance.tick();
        CustomDisplayParticleHook hook = particleHook;
        if (hook != null && !entity.isRemoved()) {
            hook.onServerTick(entity);
        }
        if (entity.isRemoved()) {
            INSTANCES.remove(entity);
            if (hook != null) {
                hook.onRemove(entity);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRemoveEntity(CustomDisplayEntity entity) {
        boolean removed = INSTANCES.remove(entity) != null;
        if (removed) {
            CustomDisplayParticleHook hook = particleHook;
            if (hook != null) {
                hook.onRemove(entity);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onDeath(CustomDisplayEntity entity) {
        CustomDisplayInstance instance = INSTANCES.get(entity);
        if (instance != null) {
            instance.onDeath();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Boolean isBroadcastTo(CustomDisplayEntity entity, Player player) {
        CustomDisplayInstance instance = INSTANCES.get(entity);
        if (instance == null || !(player instanceof ServerPlayer serverPlayer)) {
            return null;
        }
        return instance.isBroadcastTo(serverPlayer);
    }

    /**
     * 服务端停止时清理映射（实体随世界卸载）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        INSTANCES.clear();
    }

    /**
     * 预留：外部（F14/F08）可自定义消费的实例回调包装。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static CustomDisplaySpec withCallbacks(CustomDisplaySpec spec,
                                                 @Nullable Predicate<ServerPlayer> viewers,
                                                 @Nullable Consumer<CustomDisplayEntity> onDeath) {
        return new CustomDisplaySpec(spec.modelId(), spec.textureId(), spec.animationId(), spec.animationName(),
                spec.animationDelay(), spec.deathAnimationName(), spec.life(), spec.scale(), spec.visible(),
                spec.dimensionWidth(), spec.dimensionHeight(), spec.maxHealth(), spec.immuneTable(),
                spec.immuneExceptPlayer(), spec.entityName(), viewers, onDeath);
    }
}
