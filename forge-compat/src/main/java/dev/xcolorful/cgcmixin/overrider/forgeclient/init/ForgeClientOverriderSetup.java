package dev.xcolorful.cgcmixin.overrider.forgeclient.init;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.event.ActionLockClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.CameraClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.ClientOverriderEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.ClientResourceReloadHooks;
import dev.xcolorful.cgcmixin.overrider.client.event.FlashlightClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.GunExtrasClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.GunSwitchClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.HudClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.event.RotationClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintClient;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceResources;
import dev.xcolorful.cgcmixin.overrider.client.event.ScopeClientEventHandlers;
import dev.xcolorful.cgcmixin.overrider.client.compat.iris.IrisClientCompat;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * 客户端加载阶段注册 CGC 客户端事件处理器（相机角度、客户端 tick）。
 * 单独放在仅客户端加载的 {@code Dist.CLIENT} 订阅器中，避免专用服务端加载客户端类。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgeClientOverriderSetup {

    private ForgeClientOverriderSetup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            SurfaceResources.setConfigDirectory(FMLPaths.CONFIGDIR.get());
            IrisClientCompat.init();
            ClientOverriderEventHandlers.registerAll(CustomGun.getEventRegister());
            GunExtrasClientEventHandlers.registerAll(CustomGun.getEventRegister());
            ActionLockClientEventHandlers.registerAll(CustomGun.getEventRegister());
            GunSwitchClientEventHandlers.registerAll(CustomGun.getEventRegister());
            RotationClientEventHandlers.registerAll(CustomGun.getEventRegister());
            CameraClientEventHandlers.registerAll(CustomGun.getEventRegister());
            HudClientEventHandlers.registerAll(CustomGun.getEventRegister());
            FlashlightClientEventHandlers.registerAll(CustomGun.getEventRegister());
            ScopeClientEventHandlers.registerAll(CustomGun.getEventRegister());
            PaintClient.registerAll(CustomGun.getEventRegister());
        });
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(ClientResourceReloadHooks.INSTANCE);
    }
}
