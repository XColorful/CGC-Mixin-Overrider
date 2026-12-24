package dev.xcolorful.cgcmixin.overrider.core.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.network.message.hud._S2CMessageAddHUD;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudElement;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端新增/更新自定义 HUD 元素（对应上游 {@code S2CAddHUD}，网络 ID 1016）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageAddHUD(HudElement element) implements IMessage<S2CMessageAddHUD> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        this.element.encode(buffer);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageAddHUD decode(FriendlyByteBuf buffer) {
        return new S2CMessageAddHUD(HudElement.decode(buffer));
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageAddHUD message = this;
            handler.accept(() -> _S2CMessageAddHUD.apply(message));
        }
    }
}
