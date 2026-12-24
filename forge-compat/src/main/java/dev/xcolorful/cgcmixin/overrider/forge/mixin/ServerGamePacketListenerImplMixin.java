package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 服务端丢弃/背包/切枪拦截（对应上游 {@code MixinServerGamePacketListenerImpl}）。
 * <p>
 * 在 {@code resetLastActionTime()} 之后拦截丢弃与容器点击，并同步刷新客户端菜单；
 * {@code INVENTORY} 锁同时阻止快捷栏切换（{@code handleSetCarriedItem}）与副手交换。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "handlePlayerAction",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;resetLastActionTime()V",
                    shift = At.Shift.AFTER),
            cancellable = true)
    private void cgcmoverrider$blockLockedPlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        ServerboundPlayerActionPacket.Action action = packet.getAction();
        if ((action == ServerboundPlayerActionPacket.Action.DROP_ITEM
                || action == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS)
                && ActionLockManager.shouldCancel(player, ActionLockAction.DROP)) {
            player.inventoryMenu.sendAllDataToRemote();
            ci.cancel();
            return;
        }
        if (action == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND
                && ActionLockManager.shouldCancel(player, ActionLockAction.INVENTORY)) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "handleContainerClick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;resetLastActionTime()V",
                    shift = At.Shift.AFTER),
            cancellable = true)
    private void cgcmoverrider$blockLockedContainerClick(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (ActionLockManager.shouldCancel(player, ActionLockAction.INVENTORY)) {
            player.containerMenu.sendAllDataToRemote();
            ci.cancel();
            return;
        }
        if (!ActionLockManager.shouldCancel(player, ActionLockAction.DROP)) {
            return;
        }
        ClickType clickType = packet.getClickType();
        boolean dropsFromSlot = clickType == ClickType.THROW;
        boolean dropsCarriedItem = packet.getSlotNum() == -999
                && (clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE);
        if (dropsFromSlot || dropsCarriedItem) {
            player.containerMenu.sendAllDataToRemote();
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "handleSetCarriedItem", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$blockLockedHotbarSwitch(ServerboundSetCarriedItemPacket packet, CallbackInfo ci) {
        if (ActionLockManager.shouldCancel(player, ActionLockAction.INVENTORY)) {
            ci.cancel();
        }
    }
}
