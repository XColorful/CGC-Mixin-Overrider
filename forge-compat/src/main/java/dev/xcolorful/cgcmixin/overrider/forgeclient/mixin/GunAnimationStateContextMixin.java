package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.script.GunScriptApiCommon;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * F25 枪械动画状态上下文扩展（对应上游 {@code MixinGunAnimationStateContext}）：
 * 向 Lua 状态机脚本暴露玩家计分板/变量读取方法（{@code getPlayerScoreInt/Float/String}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunAnimStateContext.class, remap = false)
public abstract class GunAnimationStateContextMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getPlayerScoreInt(String scoreName) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? 0 : GunScriptApiCommon.getPlayerScoreInt(player, scoreName);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getPlayerScoreFloat(String scoreName) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? 0.0f : GunScriptApiCommon.getPlayerScoreFloat(player, scoreName);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getPlayerScoreString(String scoreName) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? "" : GunScriptApiCommon.getPlayerScoreString(player, scoreName);
    }
}
