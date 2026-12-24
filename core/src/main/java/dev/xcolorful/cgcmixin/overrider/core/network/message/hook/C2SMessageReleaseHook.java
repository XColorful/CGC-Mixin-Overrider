package dev.xcolorful.cgcmixin.overrider.core.network.message.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookManager;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求释放自己发出的所有钩爪（对应上游 {@code C2SActionKey.Action.RELEASE_HOOK}）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageReleaseHook() implements IMessage<C2SMessageReleaseHook> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageReleaseHook decode(FriendlyByteBuf buffer) {
        return new C2SMessageReleaseHook();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    HookManager.release(player);
                }
            });
        }
    }
}
