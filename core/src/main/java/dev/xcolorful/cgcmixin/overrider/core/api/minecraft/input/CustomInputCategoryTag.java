package dev.xcolorful.cgcmixin.overrider.core.api.minecraft.input;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class CustomInputCategoryTag {

    // 1.21.10+会强行加上"key.category"前缀，并跟上RL的namespace
    public static final String PREFIX = "key.category." + CgcmOverrider.MOD_ID + ".";

    public static final String PLAYER = "player";

    private CustomInputCategoryTag() {
    }
}
