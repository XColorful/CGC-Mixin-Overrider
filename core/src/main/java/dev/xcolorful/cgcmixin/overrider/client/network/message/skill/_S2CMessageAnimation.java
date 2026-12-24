package dev.xcolorful.cgcmixin.overrider.client.network.message.skill;

import dev.xcolorful.cgcmixin.overrider.client.animation.statemachine.AnimationStateContextAccess;
import dev.xcolorful.cgcmixin.overrider.client.gui.GunContextManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageAnimation;
import dev.xcolorful.customgun.client.animation.controller.AnimController;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageAnimation {

    private _S2CMessageAnimation() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageAnimation message) {
        if (message.track() < 0) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (message.action() == S2CMessageAnimation.Action.ADD_REDIRECT) {
            GunContextManager.addRedirect(message.name(), message.to());
            return;
        }
        if (message.action() == S2CMessageAnimation.Action.REMOVE_REDIRECT) {
            GunContextManager.removeRedirect(message.name());
            return;
        }
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(player.getMainHandItem());
        if (display == null) {
            return;
        }
        var stateMachine = display.getAnimStateMachine();
        if (stateMachine == null) {
            return;
        }
        GunAnimStateContext context = stateMachine.getContext();
        if (context == null) {
            return;
        }
        AnimationStateContextAccess access = (AnimationStateContextAccess) (Object) context;
        ArrayList<Integer> extraTracks = access.cgcmoverrider$getExtraTracks();
        if (message.action() == S2CMessageAnimation.Action.PLAY) {
            AnimController controller = stateMachine.getAnimationController();
            if (!controller.containPrototype(message.name())) {
                return;
            }
            for (int i = extraTracks.size(); i <= message.track(); i++) {
                extraTracks.add(context.assignNewTrack(0));
            }
            int track = extraTracks.get(message.track());
            context.runAnimation(message.name(), track, message.blending(), message.playMode(),
                    message.transitionTime());
        } else if (message.action() == S2CMessageAnimation.Action.STOP) {
            if (message.track() < extraTracks.size()) {
                context.stopAnimation(extraTracks.get(message.track()));
            }
        }
    }
}
