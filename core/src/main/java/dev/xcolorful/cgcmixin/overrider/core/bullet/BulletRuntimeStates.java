package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 枪射物运行时状态表：以服务端枪射物实体对象为键（弱引用，随实体回收自动清理）。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletRuntimeStates {

    private static final Map<Entity, BulletRuntimeState> STATES = Collections.synchronizedMap(new WeakHashMap<>());

    private BulletRuntimeStates() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BulletRuntimeState getOrCreate(Entity gunProjectile, int penetration) {
        synchronized (STATES) {
            return STATES.computeIfAbsent(gunProjectile, key -> new BulletRuntimeState(penetration));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BulletRuntimeState get(Entity gunProjectile) {
        synchronized (STATES) {
            return STATES.get(gunProjectile);
        }
    }

    /**
     * 读取子弹当前剩余穿透值（F07 护盾判定使用），无运行时状态时回退到静态 {@code extras.penetration}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getRemainingPenetration(Entity gunProjectile, int fallback) {
        BulletRuntimeState state = get(gunProjectile);
        return state != null ? state.penetration : fallback;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void markSpawnEventFired(Entity gunProjectile, int penetration) {
        if (gunProjectile == null) {
            return;
        }
        getOrCreate(gunProjectile, penetration).spawnEventFired = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void remove(Entity gunProjectile) {
        synchronized (STATES) {
            STATES.remove(gunProjectile);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        synchronized (STATES) {
            STATES.clear();
        }
    }
}
