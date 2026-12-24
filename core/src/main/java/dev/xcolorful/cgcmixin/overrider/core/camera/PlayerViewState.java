package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageViewState;
import org.jetbrains.annotations.Nullable;

/**
 * 服务端记录的玩家客户端视角状态（对应上游 {@code PlayerViewState}）。
 * <p>
 * 由 {@code C2SViewState} 更新，仅保留最近 {@code MAX_STATE_AGE_TICKS} tick 内的有效状态。
 */
@NeedHumanReview
@PureAiGenerated
public record PlayerViewState(float yaw, float pitch, C2SMessageViewState.Source source,
                              @Nullable Integer cameraEntityId,
                              @Nullable Long cameraPathSessionId,
                              long clientSequence, long lastServerTick) {
}
