package dev.xcolorful.cgcmixin.overrider.client.network.message.skill;

import dev.xcolorful.cgcmixin.overrider.client.gui.GunContextManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.VariableManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSendVariable;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageSendVariable {

    private _S2CMessageSendVariable() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageSendVariable message) {
        switch (message.type()) {
            case VARIABLE -> VariableManager.add(message.variable(), message.value());
            case INVALIDATE_VARIABLE -> VariableManager.invalidate(message.variable());
            case INVALIDATE_ALL_VARIABLE -> VariableManager.invalidateAll();
            case UTIL_API -> GunContextManager.setScopeElementRenderState(
                    message.variable(), "true".equals(message.value()));
            case VOLATILE -> {
                boolean value = "true".equals(message.value());
                switch (message.variable()) {
                    case "render_util" -> GunContextManager.scopeElementVolatile = value;
                    case "animation_redirect" -> GunContextManager.animationRedirectVolatile = value;
                    default -> {
                    }
                }
            }
        }
    }
}
