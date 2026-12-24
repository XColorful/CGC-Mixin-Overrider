package dev.xcolorful.cgcmixin.overrider.forgeclient.init;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayEntityRenderer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * F18 客户端实体渲染器注册：把 {@link CustomDisplayEntityRenderer} 绑定到
 * {@code cgcmoverrider:custom_display}。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgeClientCustomDisplayRenderer {

    private ForgeClientCustomDisplayRenderer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CustomDisplayEntities.CUSTOM_DISPLAY.get(), CustomDisplayEntityRenderer::new);
    }
}
