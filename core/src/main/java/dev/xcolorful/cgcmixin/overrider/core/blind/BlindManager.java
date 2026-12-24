package dev.xcolorful.cgcmixin.overrider.core.blind;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;

import java.util.WeakHashMap;

/**
 * 实体致盲状态管理（对应上游 TaCZ Arcana 在 LivingEntity 上通过 Accessor 维护的致盲计时）。
 * <p>
 * 未同步到客户端；仅服务端 AI 目标选择与视线判定读取，上游的粒子视野阻挡（F19）尚未迁移。
 */
@NeedHumanReview
@PureAiGenerated
public final class BlindManager {

    private static final WeakHashMap<LivingEntity, Long> BLIND_UNTIL = new WeakHashMap<>();

    private BlindManager() {
    }

    /**
     * 使实体在接下来的 {@code ticks} tick 内处于致盲状态；{@code ticks <= 0} 清除致盲。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setBlindTime(LivingEntity entity, int ticks) {
        if (ticks <= 0) {
            BLIND_UNTIL.remove(entity);
            return;
        }
        BLIND_UNTIL.put(entity, entity.tickCount + (long) ticks);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isBlind(LivingEntity entity) {
        Long until = BLIND_UNTIL.get(entity);
        if (until == null) {
            return false;
        }
        if (until > entity.tickCount) {
            return true;
        }
        BLIND_UNTIL.remove(entity);
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        BLIND_UNTIL.clear();
    }
}
