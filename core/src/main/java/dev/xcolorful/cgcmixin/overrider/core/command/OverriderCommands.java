package dev.xcolorful.cgcmixin.overrider.core.command;

import dev.xcolorful.customgun.core.api.minecraft.command.CommandLevel;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.ActionLockCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.BlindCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.CameraCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.CustomDisplayCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.DashCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.DumpCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.DynamicSoundCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.GunCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.HookCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.HudCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.MissileCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.RotationCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.ScoreCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.ShakeCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.SkillCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.SignalCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.SurfaceCommand;
import dev.xcolorful.cgcmixin.overrider.core.command.sub.VersionCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 本模组服务端指令根节点（/cgcmoverrider）。
 * <p>
 * 上游根指令为 /taczexpands；这里适配为与现有 /cgcmoverrider 调试指令一致的根名称，
 * 并将 F34 的 debug 节点与 F30 的 version / dump / signal / score 节点统一挂载。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderCommands {

    public static final String ROOT = "cgcmoverrider";

    private OverriderCommands() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(build());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal(ROOT)
                .requires(CommandLevel.hasPermission(2))
                .then(OverriderDebugCommand.debug())
                .then(VersionCommand.get())
                .then(DumpCommand.get())
                .then(SignalCommand.get())
                .then(ScoreCommand.get())
                .then(ShakeCommand.get())
                .then(HookCommand.get())
                .then(DashCommand.get())
                .then(BlindCommand.get())
                .then(ActionLockCommand.get())
                .then(GunCommand.get())
                .then(RotationCommand.get())
                .then(CameraCommand.get())
                .then(CustomDisplayCommand.get())
                .then(HudCommand.get())
                .then(MissileCommand.get())
                .then(DynamicSoundCommand.get())
                .then(SkillCommand.get())
                .then(SurfaceCommand.get());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reply(CommandSourceStack source, String translationKey, Object... args) {
        source.sendSuccess(() -> Component.translatable("message.cgcmoverrider.prefix")
                .append(Component.translatable(translationKey, args)), false);
    }
}
