package dev.xcolorful.cgcmixin.overrider.forge.init;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntities;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * F18 平台属性注册：为 {@code cgcmoverrider:custom_display} 注册 LivingEntity 基础属性。
 * 放在 forge 适配层，避免 core 引用 Forge 事件。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeCustomDisplayEvents {

    private ForgeCustomDisplayEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(CustomDisplayEntities.CUSTOM_DISPLAY.get(), CustomDisplayEntity.createAttributes().build());
    }
}
