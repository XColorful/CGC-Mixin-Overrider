package dev.xcolorful.cgcmixin.overrider.core.shake;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.shake.S2CMessageShake;
import dev.xcolorful.cgcmixin.overrider.core.network.message.shake.S2CMessageStopShake;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.server.level.ServerPlayer;

/**
 * 服务端触发镜头抖动的入口，通过 CGC {@link SendUtils} 下发 S2C 抖动消息。
 * <p>
 * 供 F14 技能动作（上游 Shake 动作）及调试指令使用；瞄准抖动本身按上游语义由客户端根据
 * 已同步的枪械扩展数据与瞄准状态计算。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderShakeService {

    private OverriderShakeService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerShake(ServerPlayer player, ShakeSpec spec) {
        SendUtils.sendMessageToPlayer(player, new S2CMessageShake(
                spec.amplitudeYRot(),
                spec.amplitudeXRot(),
                spec.durationMillis(),
                spec.frequencyHz(),
                spec.randomness(),
                spec.dynamicPhaseOffset(),
                spec.phaseOffsetYRot(),
                spec.phaseOffsetXRot()
        ));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stopShake(ServerPlayer player) {
        SendUtils.sendMessageToPlayer(player, new S2CMessageStopShake());
    }
}
