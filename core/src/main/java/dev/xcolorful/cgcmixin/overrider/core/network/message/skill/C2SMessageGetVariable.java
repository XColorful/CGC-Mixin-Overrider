package dev.xcolorful.cgcmixin.overrider.core.network.message.skill;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.hud.VariableService;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端向服务端查询 HUD 变量（对应上游 {@code C2SGetVariable}，网络 ID 1018）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageGetVariable(String variable) implements IMessage<C2SMessageGetVariable> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        NetworkUtils.writeUtf(buffer, this.variable);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageGetVariable decode(FriendlyByteBuf buffer) {
        return new C2SMessageGetVariable(NetworkUtils.readUtf(buffer));
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            C2SMessageGetVariable message = this;
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    String result = VariableService.resolve(player, message.variable());
                    SendUtils.sendMessageToPlayer(player,
                            new S2CMessageSendVariable(S2CMessageSendVariable.Type.VARIABLE,
                                    message.variable(), result));
                }
            });
        }
    }
}
