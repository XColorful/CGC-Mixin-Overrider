package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.sound.DynamicSoundService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/**
 * F25 调试指令：/cgcmoverrider sound play|stop ...
 * <ul>
 *     <li>{@code play <player> <group> <sound> [distance] [volume] [pitch] [mono]}；</li>
 *     <li>{@code stop <player> <group>}。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class DynamicSoundCommand {

    private static final int DEFAULT_DISTANCE = 128;
    private static final float DEFAULT_VOLUME = 1.0f;
    private static final float DEFAULT_PITCH = 1.0f;

    private DynamicSoundCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        var playMono = Commands.argument("mono", BoolArgumentType.bool()).executes(DynamicSoundCommand::play);
        var playPitch = Commands.argument("pitch", FloatArgumentType.floatArg(0.01f, 10.0f))
                .executes(DynamicSoundCommand::play);
        playPitch.then(playMono);
        var playVolume = Commands.argument("volume", FloatArgumentType.floatArg(0.0f, 100.0f))
                .executes(DynamicSoundCommand::play);
        playVolume.then(playPitch);
        var playDistance = Commands.argument("distance", IntegerArgumentType.integer(0, 1024))
                .executes(DynamicSoundCommand::play);
        playDistance.then(playVolume);
        var playSound = Commands.argument("sound", StringArgumentType.string()).then(playDistance);
        var playGroup = Commands.argument("group", StringArgumentType.word()).then(playSound);
        var playPlayer = Commands.argument("player", EntityArgument.player()).then(playGroup);
        var play = Commands.literal("play").then(playPlayer);

        var stopGroup = Commands.argument("group", StringArgumentType.word()).executes(DynamicSoundCommand::stop);
        var stopPlayer = Commands.argument("player", EntityArgument.player()).then(stopGroup);
        var stop = Commands.literal("stop").then(stopPlayer);

        return Commands.literal("sound").then(play).then(stop);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int play(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String group = StringArgumentType.getString(context, "group");
        String sound = StringArgumentType.getString(context, "sound");
        if (ResourceLocation.tryParse(sound) == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.sound.invalid_name", sound);
            return 0;
        }
        int distance = hasArgument(context, "distance")
                ? IntegerArgumentType.getInteger(context, "distance") : DEFAULT_DISTANCE;
        float volume = hasArgument(context, "volume")
                ? FloatArgumentType.getFloat(context, "volume") : DEFAULT_VOLUME;
        float pitch = hasArgument(context, "pitch")
                ? FloatArgumentType.getFloat(context, "pitch") : DEFAULT_PITCH;
        boolean mono = hasArgument(context, "mono") && BoolArgumentType.getBool(context, "mono");
        DynamicSoundService.play(player, group, sound, SoundSource.PLAYERS, distance,
                volume, pitch, mono, player.position(), null);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] sound play player={} group={} sound={} distance={} volume={} pitch={} mono={}",
                player.getGameProfile().getName(), group, sound, distance, volume, pitch, mono);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.sound.played",
                player.getDisplayName(), sound, group, distance, volume, pitch, mono);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int stop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String group = StringArgumentType.getString(context, "group");
        DynamicSoundService.stop(player, group);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] sound stop player={} group={}",
                player.getGameProfile().getName(), group);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.sound.stopped",
                player.getDisplayName(), group);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasArgument(CommandContext<CommandSourceStack> context, String name) {
        return context.getNodes().stream().anyMatch(node -> node.getNode().getName().equals(name));
    }
}
