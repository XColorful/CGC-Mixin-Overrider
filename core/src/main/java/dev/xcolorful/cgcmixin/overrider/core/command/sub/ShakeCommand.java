package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.shake.OverriderShakeService;
import dev.xcolorful.cgcmixin.overrider.core.shake.ShakeSpec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * 调试指令：/cgcmoverrider shake trigger|stop ...，通过 S2C 抖动消息验证服务端触发镜头抖动链路。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShakeCommand {

    private static final float DEFAULT_FREQUENCY_HZ = 0.5f;
    private static final float DEFAULT_RANDOMNESS = 0.1f;

    private ShakeCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("shake")
                .then(Commands.literal("trigger")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amplitudeYRot", FloatArgumentType.floatArg())
                                        .then(Commands.argument("amplitudeXRot", FloatArgumentType.floatArg())
                                                .then(Commands.argument("durationMillis", LongArgumentType.longArg(1L))
                                                        .executes(ShakeCommand::triggerDefault)
                                                        .then(Commands.argument("frequencyHz", FloatArgumentType.floatArg(0.0f))
                                                                .executes(ShakeCommand::triggerFrequency)
                                                                .then(Commands.argument("randomness", FloatArgumentType.floatArg(0.0f))
                                                                        .executes(ShakeCommand::triggerFull))))))))
                .then(Commands.literal("stop")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ShakeCommand::stop)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int triggerDefault(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return trigger(context, DEFAULT_FREQUENCY_HZ, DEFAULT_RANDOMNESS);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int triggerFrequency(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return trigger(context, FloatArgumentType.getFloat(context, "frequencyHz"), DEFAULT_RANDOMNESS);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int triggerFull(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return trigger(context,
                FloatArgumentType.getFloat(context, "frequencyHz"),
                FloatArgumentType.getFloat(context, "randomness"));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int trigger(CommandContext<CommandSourceStack> context, float frequencyHz, float randomness)
            throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        float amplitudeYRot = FloatArgumentType.getFloat(context, "amplitudeYRot");
        float amplitudeXRot = FloatArgumentType.getFloat(context, "amplitudeXRot");
        long durationMillis = LongArgumentType.getLong(context, "durationMillis");
        OverriderShakeService.triggerShake(player, new ShakeSpec(
                amplitudeYRot,
                amplitudeXRot,
                durationMillis,
                frequencyHz,
                randomness,
                true,
                null,
                null
        ));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] shake trigger player={} amplitudeYRot={} amplitudeXRot={} durationMillis={} frequencyHz={} randomness={}",
                player.getGameProfile().getName(), amplitudeYRot, amplitudeXRot, durationMillis, frequencyHz, randomness);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.shake.triggered", player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int stop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        OverriderShakeService.stopShake(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] shake stop player={}", player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.shake.stopped", player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }
}
