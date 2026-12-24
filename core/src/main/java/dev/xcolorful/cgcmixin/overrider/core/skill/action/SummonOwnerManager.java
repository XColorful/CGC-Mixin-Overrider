package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F14 Summon 动作的可选 owner 记录（对应上游 {@code MixinEntity#taczexpands$owner}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class SummonOwnerManager {

    private static final Map<Entity, Entity> OWNERS = Collections.synchronizedMap(new WeakHashMap<>());

    private SummonOwnerManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOwner(Entity summoned, @Nullable Entity owner) {
        if (summoned == null) {
            return;
        }
        synchronized (OWNERS) {
            if (owner == null) {
                OWNERS.remove(summoned);
            } else {
                OWNERS.put(summoned, owner);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity getOwner(Entity summoned) {
        if (summoned == null) {
            return null;
        }
        synchronized (OWNERS) {
            return OWNERS.get(summoned);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isOwner(Entity summoned, Entity candidate) {
        Entity owner = getOwner(summoned);
        return owner != null && owner == candidate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear(Entity summoned) {
        if (summoned != null) {
            synchronized (OWNERS) {
                OWNERS.remove(summoned);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearAll() {
        synchronized (OWNERS) {
            OWNERS.clear();
        }
    }
}
