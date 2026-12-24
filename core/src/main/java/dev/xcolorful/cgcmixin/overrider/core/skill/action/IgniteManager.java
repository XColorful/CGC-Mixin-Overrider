package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F14 Ignite 动作的额外燃烧伤害记录表（对应上游 {@code MixinEntity#taczexpands$igniteExtraDamage}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class IgniteManager {

    private static final Map<Entity, Float> EXTRA_DAMAGE = Collections.synchronizedMap(new WeakHashMap<>());

    private IgniteManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setExtraDamage(Entity entity, float damage) {
        if (entity == null) {
            return;
        }
        synchronized (EXTRA_DAMAGE) {
            if (damage > 0.0f) {
                EXTRA_DAMAGE.put(entity, damage);
            } else {
                EXTRA_DAMAGE.remove(entity);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getExtraDamage(Entity entity) {
        if (entity == null) {
            return 0.0f;
        }
        synchronized (EXTRA_DAMAGE) {
            return EXTRA_DAMAGE.getOrDefault(entity, 0.0f);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear(Entity entity) {
        if (entity == null) {
            return;
        }
        synchronized (EXTRA_DAMAGE) {
            EXTRA_DAMAGE.remove(entity);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearAll() {
        synchronized (EXTRA_DAMAGE) {
            EXTRA_DAMAGE.clear();
        }
    }
}
