package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.PlainSkillDefinitionManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillReloadCoordinator;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IAddServerReloadListenerEvent;
import dev.xcolorful.customgun.core.api.event.IEntityTravelDimensionEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.ILivingAttackEvent;
import dev.xcolorful.customgun.core.api.event.ILivingDeathEvent;
import dev.xcolorful.customgun.core.api.event.ILivingHurtEvent;
import dev.xcolorful.customgun.core.api.event.IPlayerRespawnEvent;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * 技能系统通用事件处理器：服务端/玩家 tick、受伤与死亡、重生/维度切换，以及资源重载监听器注册。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillEventHandler implements IEventHandler {

    static final SkillEventHandler INSTANCE = new SkillEventHandler();

    private SkillEventHandler() {
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-skill";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_TICK_EVENT -> {
                SkillReloadCoordinator.onServerTick();
                SkillManager.onServerTick();
            }
            case SERVER_PLAYER_TICK_EVENT -> {
                if (event instanceof IServerPlayerTickEvent tickEvent
                        && tickEvent.getPlayer() instanceof ServerPlayer player) {
                    SkillPlayerTracker.onPlayerTick(player);
                }
            }
            case PLAYER_RESPAWN_EVENT -> {
                if (event instanceof IPlayerRespawnEvent respawnEvent
                        && respawnEvent.getEntity() instanceof ServerPlayer player) {
                    SkillPlayerTracker.resetPlayer(player);
                }
            }
            case ENTITY_TRAVEL_DIMENSION_EVENT -> {
                if (event instanceof IEntityTravelDimensionEvent travelEvent
                        && travelEvent.getEntity() instanceof ServerPlayer player) {
                    SkillPlayerTracker.resetPlayer(player);
                }
            }
            case LIVING_HURT_EVENT -> {
                if (event instanceof ILivingHurtEvent hurt && hurt.getEntity() instanceof ServerPlayer player) {
                    SkillContext context = new SkillContext(player)
                            .setDamageSource(hurt.getSource())
                            .setDamageAmount(hurt.getDamageAmount());
                    SkillManager.trigger(TriggerType.ON_HURT, context);
                    hurt.setDamageAmount(context.getDamageAmount());
                }
            }
            case LIVING_DEATH_EVENT -> {
                if (event instanceof ILivingDeathEvent death && death.getEntity() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_DEATH, new SkillContext(player)
                            .setDamageSource(death.getSource()));
                }
            }
            case LIVING_ATTACK_EVENT -> {
                // ON_SHIELD_BLOCK_VANILLA 由护盾模块的 ShieldEvent 统一触发，避免重复。
            }
            case ADD_SERVER_RELOAD_LISTENER_EVENT -> {
                if (event instanceof IAddServerReloadListenerEvent reloadEvent) {
                    reloadEvent.addListener(PlainSkillDefinitionManager.listenerLocation(), PlainSkillDefinitionManager.get());
                    reloadEvent.addListener(PackSkillsManager.listenerLocation(), PackSkillsManager.get());
                    reloadEvent.addListener(PackValuesManager.listenerLocation(), PackValuesManager.get());
                }
            }
            default -> {
            }
        }
    }
}
