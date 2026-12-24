package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageFlashlightState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F22 客户端手电筒状态缓存（接收 {@link S2CMessageFlashlightState}）。
 * <p>
 * 物品 NBT 已含 {@code Extras.Flashlight} 时以 NBT 为准；仅当 NBT 未写入显式键
 * （如使用服务端默认状态）时回退到 S2C 下发的最新权威状态。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightClientState {

    private static final Map<Integer, Boolean> SERVER_STATES = new ConcurrentHashMap<>();

    private FlashlightClientState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageFlashlightState message) {
        if (message == null) {
            return;
        }
        SERVER_STATES.put(message.entityId(), message.enabled());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Boolean getServerState(int entityId) {
        return SERVER_STATES.get(entityId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnabled(ItemStack gunItem) {
        if (gunItem == null || gunItem.isEmpty()) {
            return false;
        }
        if (!GunExtrasNbt.hasFlashlightKey(gunItem)) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null
                    && ItemStack.isSameItemSameTags(minecraft.player.getMainHandItem(), gunItem)) {
                Boolean state = SERVER_STATES.get(minecraft.player.getId());
                if (state != null) {
                    return state;
                }
            }
        }
        return GunExtrasNbt.getFlashlight(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        SERVER_STATES.clear();
    }
}
