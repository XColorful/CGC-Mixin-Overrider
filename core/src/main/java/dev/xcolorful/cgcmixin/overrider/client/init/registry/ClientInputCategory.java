package dev.xcolorful.cgcmixin.overrider.client.init.registry;

import dev.xcolorful.cgcmixin.overrider.client.api.minecraft.input.CustomInputCategory;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class ClientInputCategory {

    public static final String PLAYER = CustomInputCategory.PLAYER.getRegistryLocation().getPath();

    private ClientInputCategory() {
    }
}
