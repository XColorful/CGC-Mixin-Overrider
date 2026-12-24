package dev.xcolorful.cgcmixin.overrider.core.network.message.gun;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.client.network.message.gun._S2CMessageGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端下发的枪械切换状态（F03 切弹与 F04 下挂切换共用）。
 * <p>
 * 携带当前是否使用下挂、当前弹种 ID 与动画锁定时间（秒），客户端据此刷新显示缓冲与输入锁。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageGunSwitchState(int entityId, boolean usingUnderBarrel, String ammoId,
                                      float animationLockTime) implements IMessage<S2CMessageGunSwitchState> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeBoolean(this.usingUnderBarrel);
        NetworkUtils.writeUtf(buffer, this.ammoId == null ? "" : this.ammoId);
        buffer.writeFloat(this.animationLockTime);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageGunSwitchState decode(FriendlyByteBuf buffer) {
        return new S2CMessageGunSwitchState(
                buffer.readVarInt(),
                buffer.readBoolean(),
                NetworkUtils.readUtf(buffer),
                buffer.readFloat());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageGunSwitchState message = this;
            handler.accept(() -> _S2CMessageGunSwitchState.apply(message));
        }
    }
}
