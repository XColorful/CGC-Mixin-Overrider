package dev.xcolorful.cgcmixin.overrider.client.network.message;

import dev.xcolorful.cgcmixin.overrider.client.sound.DynamicSoundInstance;
import dev.xcolorful.cgcmixin.overrider.client.sound.DynamicSoundManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageDynamicSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F25 动态音效同步消息的客户端处理（对应上游 {@code S2CSoundImpl}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageDynamicSound {

    private _S2CMessageDynamicSound() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageDynamicSound message) {
        switch (message.action()) {
            case PLAY -> play(message);
            case STOP -> DynamicSoundManager.stop(message.group());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void play(S2CMessageDynamicSound message) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || message.soundName() == null) {
            return;
        }
        ResourceLocation soundName = ResourceLocation.tryParse(message.soundName());
        if (soundName == null) {
            return;
        }
        SoundSource[] sources = SoundSource.values();
        SoundSource source = message.sourceType() >= 0 && message.sourceType() < sources.length
                ? sources[message.sourceType()] : SoundSource.PLAYERS;
        Entity entity = resolveEntity(player, message.sourceEntityId());
        DynamicSoundInstance instance = new DynamicSoundInstance(
                source, message.volume(), message.pitch(), message.distance(),
                soundName, message.mono(),
                new Vec3(message.sourceX(), message.sourceY(), message.sourceZ()),
                entity);
        DynamicSoundManager.play(message.group(), instance);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Entity resolveEntity(LocalPlayer player, int sourceEntityId) {
        if (sourceEntityId < 0 || player.level() == null) {
            return null;
        }
        return player.level().getEntity(sourceEntityId);
    }
}
