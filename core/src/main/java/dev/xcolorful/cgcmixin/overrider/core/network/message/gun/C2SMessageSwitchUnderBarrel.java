package dev.xcolorful.cgcmixin.overrider.core.network.message.gun;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelService;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求在主枪与下挂枪之间切换（对应上游 {@code C2SActionKey.Action.SWITCH_UNDERBARREL}）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageSwitchUnderBarrel() implements IMessage<C2SMessageSwitchUnderBarrel> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageSwitchUnderBarrel decode(FriendlyByteBuf buffer) {
        return new C2SMessageSwitchUnderBarrel();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    GunUnderBarrelService.switchUnderBarrel(player);
                }
            });
        }
    }
}
