package dev.xcolorful.cgcmixin.overrider.core.network.message.hud;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.client.network.message.hud._S2CMessageRemoveHUD;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 服务端移除自定义 HUD 元素（对应上游 {@code S2CRemoveHUD}，网络 ID 1017）。
 * {@code identifier == null} 表示清空全部。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageRemoveHUD(@Nullable String identifier) implements IMessage<S2CMessageRemoveHUD> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.identifier != null);
        if (this.identifier != null) {
            NetworkUtils.writeUtf(buffer, this.identifier);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageRemoveHUD decode(FriendlyByteBuf buffer) {
        return new S2CMessageRemoveHUD(buffer.readBoolean() ? NetworkUtils.readUtf(buffer) : null);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageRemoveHUD message = this;
            handler.accept(() -> _S2CMessageRemoveHUD.apply(message));
        }
    }
}
