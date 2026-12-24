package dev.xcolorful.cgcmixin.overrider.client.network.message.player;

import dev.xcolorful.cgcmixin.overrider.client.storage.PlayerExtrasClient;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.player.S2CMessageSyncPlayerStorage;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import net.minecraft.client.Minecraft;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageSyncPlayerStorage {

    private _S2CMessageSyncPlayerStorage() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageSyncPlayerStorage message) {
        PlayerExtrasClient.setData(message.data());
        if (Minecraft.getInstance().player != null) {
            ShooterGunModifierManager.postChangeEvent(Minecraft.getInstance().player);
        }
    }
}
