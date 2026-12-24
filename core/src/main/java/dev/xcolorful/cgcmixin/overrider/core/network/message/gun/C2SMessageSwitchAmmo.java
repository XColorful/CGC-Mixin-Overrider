package dev.xcolorful.cgcmixin.overrider.core.network.message.gun;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.core.ammo.GunAmmoSwitchService;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求临时切换当前弹种（对应上游 {@code C2SSwitchAmmo}）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageSwitchAmmo(ResourceLocation ammoLocation) implements IMessage<C2SMessageSwitchAmmo> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        NetworkUtils.writeResourceLocation(buffer, this.ammoLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageSwitchAmmo decode(FriendlyByteBuf buffer) {
        return new C2SMessageSwitchAmmo(NetworkUtils.readResourceLocation(buffer));
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            C2SMessageSwitchAmmo message = this;
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    GunAmmoSwitchService.switchAmmo(player, message.ammoLocation);
                }
            });
        }
    }
}
