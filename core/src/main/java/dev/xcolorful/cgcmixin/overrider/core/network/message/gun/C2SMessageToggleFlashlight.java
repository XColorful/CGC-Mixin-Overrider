package dev.xcolorful.cgcmixin.overrider.core.network.message.gun;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.flashlight.FlashlightService;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求切换主手枪械手电筒（网络 ID 1028，对应上游 {@code C2SActionKey.Action.FLASHLIGHT}）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageToggleFlashlight() implements IMessage<C2SMessageToggleFlashlight> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageToggleFlashlight decode(FriendlyByteBuf buffer) {
        return new C2SMessageToggleFlashlight();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    FlashlightService.toggleFlashlight(player);
                }
            });
        }
    }
}
