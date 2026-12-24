package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderDebugCommand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeCommandRegistry {

    private ForgeCommandRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onServerCommandsRegister(RegisterCommandsEvent event) {
        OverriderDebugCommand.register(event.getDispatcher());
    }
}
