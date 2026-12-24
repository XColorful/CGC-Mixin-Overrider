package dev.xcolorful.cgcmixin.overrider.core.network.message.hud;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.client.network.message.hud._S2CMessageTVOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 服务端下发导弹 TV 视角覆盖层状态（网络 ID 1022）。
 * 供 F09 导弹/弹药逻辑与调试指令驱动；{@code speed}/{@code maxSpeed} 为显示用速度值（单位由调用方约定），
 * {@code relativeHeight} 为相对地面高度。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageTVOverlay(boolean active, float yaw, float speed, float maxSpeed,
                                  float relativeHeight, @Nullable String texture)
        implements IMessage<S2CMessageTVOverlay> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.active);
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.speed);
        buffer.writeFloat(this.maxSpeed);
        buffer.writeFloat(this.relativeHeight);
        buffer.writeBoolean(this.texture != null);
        if (this.texture != null) {
            NetworkUtils.writeUtf(buffer, this.texture);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageTVOverlay decode(FriendlyByteBuf buffer) {
        boolean active = buffer.readBoolean();
        float yaw = buffer.readFloat();
        float speed = buffer.readFloat();
        float maxSpeed = buffer.readFloat();
        float relativeHeight = buffer.readFloat();
        String texture = buffer.readBoolean() ? NetworkUtils.readUtf(buffer) : null;
        return new S2CMessageTVOverlay(active, yaw, speed, maxSpeed, relativeHeight, texture);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageTVOverlay message = this;
            handler.accept(() -> _S2CMessageTVOverlay.apply(message));
        }
    }
}
