package dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public interface IMythicMobsBackend {

    boolean isUsable();

    boolean callSkill(@Nullable String skillName, @Nullable Entity caster, @Nullable Entity trigger,
                      @Nullable Map<String, String> parameters);
}
