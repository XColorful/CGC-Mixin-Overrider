package dev.xcolorful.cgcmixin.overrider.core.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEntityInteractEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.core.api.event.IRightClickBlockEvent;
import dev.xcolorful.customgun.core.api.event.IRightClickItemEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * F15 交互拦截：
 * <ul>
 *     <li>{@link ActionLockAction#INVENTORY} 锁定期间阻止右键物品/方块/实体交互；</li>
 *     <li>被 {@link ActionLockManager#disableItem} 设置为冷却中的物品禁止使用/交互。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionLockInteractionEventHandlers implements IEventHandler {

    private static final ActionLockInteractionEventHandlers INSTANCE = new ActionLockInteractionEventHandlers();

    private ActionLockInteractionEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.RIGHT_CLICK_ITEM_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, EventType.RIGHT_CLICK_BLOCK_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, EventType.ENTITY_INTERACT_EVENT, EventPriority.HIGHEST, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-action-lock-interact";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        Player player;
        ItemStack stack;
        if (event instanceof IRightClickItemEvent itemEvent) {
            player = itemEvent.getEntity();
            stack = itemEvent.getItemStack();
        } else if (event instanceof IRightClickBlockEvent blockEvent) {
            player = blockEvent.getEntity();
            stack = blockEvent.getItemStack();
        } else if (event instanceof IEntityInteractEvent entityEvent) {
            player = entityEvent.getEntity();
            stack = entityEvent.getItemStack();
        } else {
            onReceiveWrongEvent(eventType);
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (ActionLockManager.shouldCancel(serverPlayer, ActionLockAction.INVENTORY)
                || ActionLockManager.isItemDisabled(player, stack)) {
            event.setCanceled(true);
        }
    }
}
