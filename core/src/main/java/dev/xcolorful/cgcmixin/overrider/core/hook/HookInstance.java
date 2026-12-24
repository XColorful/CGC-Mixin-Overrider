package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookData;
import net.minecraft.world.phys.Vec3;

/**
 * 钩爪连接状态快照（对应上游 TaCZ Arcana {@code HookInstance}），用于服务端与客户端同步。
 * <p>
 * {@link Type#ATTACH_ENTITY} / {@link Type#DETACH_ENTITY} 使用 {@code toEntityId} 标识目标实体；
 * {@link Type#ATTACH_BLOCK} / {@link Type#DETACH_BLOCK} 使用 {@code toPos} 标识命中点；
 * 实体连接时 {@code toPos} 为 {@link Vec3#ZERO}。
 */
@NeedHumanReview
@PureAiGenerated
public record HookInstance(Type type, int fromEntityId, int toEntityId, Vec3 toPos, HookData data) {

    /**
     * 钩爪连接变化类型（对应上游 {@code HookInstance.Type}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public enum Type {
        ATTACH_ENTITY,
        DETACH_ENTITY,
        ATTACH_BLOCK,
        DETACH_BLOCK
    }
}
