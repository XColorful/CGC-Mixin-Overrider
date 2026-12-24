package dev.xcolorful.cgcmixin.overrider.client.display;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntity;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayParticleHook;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F18 客户端展示实体状态管理（对应上游 {@code client/entity/CustomDisplayManager}）。
 * <p>
 * 缓存每个实体 UUID 对应的模型/动画实例，随同步渲染数据中的模型/贴图/动画 ID 变化自动重建；
 * 通过实体类委托接入客户端 tick、移除与死亡回调。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayClientManager {

    private static final Map<UUID, CustomDisplayClientInstance> INSTANCES = new ConcurrentHashMap<>();
    private static volatile @Nullable CustomDisplayParticleHook particleHook;

    private CustomDisplayClientManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        CustomDisplayEntity.setClientTickDelegate(CustomDisplayClientManager::tickEntity);
        CustomDisplayEntity.setClientRemoveDelegate(CustomDisplayClientManager::onRemoveEntity);
        CustomDisplayEntity.setClientDeathDelegate(CustomDisplayClientManager::onDeath);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setParticleHook(@Nullable CustomDisplayParticleHook hook) {
        particleHook = hook;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CustomDisplayClientInstance getInstance(CustomDisplayEntity entity) {
        CustomDisplayClientInstance cached = INSTANCES.get(entity.getUUID());
        if (cached != null && cached.matches(entity.getRenderData())) {
            return cached;
        }
        CustomDisplayClientInstance created = CustomDisplayClientInstance.create(entity.getRenderData());
        if (created == null) {
            INSTANCES.remove(entity.getUUID());
            return null;
        }
        INSTANCES.put(entity.getUUID(), created);
        CustomDisplayParticleHook hook = particleHook;
        if (hook != null) {
            hook.onClientSpawn(entity);
        }
        return created;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        INSTANCES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void tickEntity(CustomDisplayEntity entity) {
        CustomDisplayClientInstance instance = getInstance(entity);
        if (instance != null) {
            instance.tick(entity);
        }
        CustomDisplayParticleHook hook = particleHook;
        if (hook != null) {
            hook.onClientTick(entity);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRemoveEntity(CustomDisplayEntity entity) {
        INSTANCES.remove(entity.getUUID());
        CustomDisplayParticleHook hook = particleHook;
        if (hook != null) {
            hook.onRemove(entity);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onDeath(CustomDisplayEntity entity) {
        CustomDisplayClientInstance instance = INSTANCES.get(entity.getUUID());
        if (instance != null) {
            instance.onDeath();
        }
    }
}
