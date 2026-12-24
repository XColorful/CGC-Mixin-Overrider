package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 服务端远程相机会话（对应上游 {@code RemoteCameraSession} 服务端状态与 {@code BindCamera} 生命周期）。
 * <p>
 * {@code expiresAtTick} 为 {@code -1} 表示持续到显式解绑；客户端通过原版相机实体包观察目标实体。
 */
@NeedHumanReview
@PureAiGenerated
public record RemoteCameraSession(int entityId, boolean allowMove, boolean allowRotate,
                                  long expiresAtTick, ResourceKey<Level> dimension) {

    @NeedHumanReview
    @PureAiGenerated
    public boolean isExpired(long serverTick) {
        return this.expiresAtTick >= 0L && serverTick >= this.expiresAtTick;
    }
}
