package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F14 Hurt 动作按目标与 cooldownGroup 记录上次伤害 tick（对应上游 {@code IAccessorEntity#hurtCooldownGroups}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class HurtCooldownManager {

    private static final Map<Entity, Map<String, Integer>> GROUPS = Collections.synchronizedMap(new WeakHashMap<>());

    private HurtCooldownManager() {
    }

    /**
     * @return true 表示本次可以造成伤害（已更新记录）；false 表示仍在冷却中
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean tryAcquire(Entity target, String group, int cooldown) {
        if (target == null || group == null) {
            return true;
        }
        synchronized (GROUPS) {
            Map<String, Integer> groups = GROUPS.computeIfAbsent(target, ignored -> new HashMap<>());
            int last = groups.getOrDefault(group, 0);
            int current = target.tickCount;
            if (current - last < cooldown) {
                return false;
            }
            groups.put(group, current);
            return true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear(Entity target) {
        if (target != null) {
            synchronized (GROUPS) {
                GROUPS.remove(target);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearAll() {
        synchronized (GROUPS) {
            GROUPS.clear();
        }
    }
}
