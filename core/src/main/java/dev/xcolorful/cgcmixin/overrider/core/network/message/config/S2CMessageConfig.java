package dev.xcolorful.cgcmixin.overrider.core.network.message.config;

import dev.xcolorful.cgcmixin.overrider.client.network.message.config._S2CMessageConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端配置下发（对应上游 S2CConfig），当前携带 defaultBlockAimWhileReloading。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageConfig(boolean defaultBlockAimWhileReloading, boolean enablePaintSystem, boolean enableSurfaceSystem) implements IMessage<S2CMessageConfig> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.defaultBlockAimWhileReloading);
        buffer.writeBoolean(this.enablePaintSystem);
        buffer.writeBoolean(this.enableSurfaceSystem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageConfig decode(FriendlyByteBuf buffer) {
        return new S2CMessageConfig(buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageConfig message = this;
            handler.accept(() -> _S2CMessageConfig.apply(message));
        }
    }
}
