package dev.xcolorful.cgcmixin.overrider.forge.init;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockInteractionEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.breakprogress.BreakProgressEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.durability.GunDurabilityEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.init.CommonSetup;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintServerEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.shield.ShieldEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillEventHandlers;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillConfigDirectory;
import dev.xcolorful.cgcmixin.overrider.core.util.OverriderVersion;
import dev.xcolorful.customgun.CustomGun;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * 模组加载阶段的平台初始化：版本信息、CGC 网络消息注册与 CGC 事件处理器注册。
 * 放在 CommonSetup 确保所有模组构造阶段（含 CGC）已完成。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeCommonSetup {

    private ForgeCommonSetup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            String version = ModList.get().getModContainerById(CgcmOverrider.MOD_ID)
                    .map(container -> container.getModInfo().getVersion().toString())
                    .orElse("Unknown");
            OverriderVersion.init(version);
            SkillConfigDirectory.setConfigDirectory(FMLPaths.CONFIGDIR.get().resolve(CgcmOverrider.MOD_ID));
            CommonSetup.get().onCommonSetup();
            OverriderEventHandlers.registerAll(CustomGun.getEventRegister());
            ShieldEventHandlers.registerAll(CustomGun.getEventRegister());
            GunDurabilityEventHandlers.registerAll(CustomGun.getEventRegister());
            BreakProgressEventHandlers.registerAll(CustomGun.getEventRegister());
            BulletEventHandlers.registerAll(CustomGun.getEventRegister());
            HookEventHandlers.registerAll(CustomGun.getEventRegister());
            DashEventHandlers.registerAll(CustomGun.getEventRegister());
            ActionLockEventHandlers.registerAll(CustomGun.getEventRegister());
            ActionLockInteractionEventHandlers.registerAll(CustomGun.getEventRegister());
            RotationEventHandlers.registerAll(CustomGun.getEventRegister());
            CameraEventHandlers.registerAll(CustomGun.getEventRegister());
            MissileEventHandlers.registerAll(CustomGun.getEventRegister());
            PaintServerEventHandlers.registerAll(CustomGun.getEventRegister());
            SkillEventHandlers.registerAll(CustomGun.getEventRegister());
        });
    }
}
