package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import dev.xcolorful.customgun.core.api.minecraft.command.CommandArgument;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraService;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraUpdate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Map;

/**
 * F21 服务端调试指令：/cgcmoverrider surface camera ...
 * <ul>
 *     <li>{@code set world <player> <identifier> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>};</li>
 *     <li>{@code set player <player> <identifier> ...}；</li>
 *     <li>{@code set entity <player> <identifier> <anchor> ...}；</li>
 *     <li>{@code set bone <player> <identifier> <bone> ...}；</li>
 *     <li>{@code remove <player> <identifier>} / {@code clear <player>} / {@code state <player>}。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：服务端 /cgcmoverrider surface 相机覆盖调试指令"})
public final class SurfaceCommand {

    private SurfaceCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("surface")
                .then(Commands.literal("camera")
                        .then(Commands.literal("set")
                                .then(worldBranch())
                                .then(playerBranch())
                                .then(entityBranch())
                                .then(boneBranch()))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("player", CommandArgument._player())
                                        .then(Commands.argument("identifier", CommandArgument._string())
                                                .executes(SurfaceCommand::remove))))
                        .then(Commands.literal("clear")
                                .then(Commands.argument("player", CommandArgument._player())
                                        .executes(SurfaceCommand::clear)))
                        .then(Commands.literal("state")
                                .then(Commands.argument("player", CommandArgument._player())
                                        .executes(SurfaceCommand::state))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> worldBranch() {
        return Commands.literal("world")
                .then(Commands.argument("player", CommandArgument._player())
                        .then(Commands.argument("identifier", CommandArgument._string())
                                .then(coordinates(ctx -> set(ctx, "world", null, null)))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> playerBranch() {
        return Commands.literal("player")
                .then(Commands.argument("player", CommandArgument._player())
                        .then(Commands.argument("identifier", CommandArgument._string())
                                .then(coordinates(ctx -> set(ctx, "player", null, null)))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> entityBranch() {
        return Commands.literal("entity")
                .then(Commands.argument("player", CommandArgument._player())
                        .then(Commands.argument("identifier", CommandArgument._string())
                                .then(Commands.argument("anchor", CommandArgument._entity())
                                        .then(coordinates(ctx -> {
                                            Entity anchor = CommandArgument.getEntity(ctx, "anchor");
                                            return set(ctx, "entity", anchor.getId(), null);
                                        })))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> boneBranch() {
        return Commands.literal("bone")
                .then(Commands.argument("player", CommandArgument._player())
                        .then(Commands.argument("identifier", CommandArgument._string())
                                .then(Commands.argument("bone", CommandArgument._word())
                                        .then(coordinates(ctx -> set(ctx, "bone", null,
                                                CommandArgument.getString(ctx, "bone")))))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private interface SetExecutor {
        int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Double> coordinates(
            SetExecutor terminal) {
        return Commands.argument("x", CommandArgument._double())
                .then(Commands.argument("y", CommandArgument._double())
                        .then(Commands.argument("z", CommandArgument._double())
                                .then(Commands.argument("yaw", CommandArgument._float())
                                        .then(Commands.argument("pitch", CommandArgument._float())
                                                .then(Commands.argument("roll", CommandArgument._float())
                                                        .then(Commands.argument("fov", CommandArgument._float())
                                                                .then(Commands.argument("distance", CommandArgument._float())
                                                                        .then(Commands.argument("vision", CommandArgument._word())
                                                                                .then(Commands.argument("durationMillis", CommandArgument._long(0L))
                                                                                        .executes(terminal::execute))))))))));
    }


    @NeedHumanReview
    @PureAiGenerated
    private static int set(CommandContext<CommandSourceStack> context, String space, Integer anchor, String bone)
            throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String identifier = CommandArgument.getString(context, "identifier");
        SurfaceCameraUpdate update;
        try {
            update = new SurfaceCameraUpdate(
                    space,
                    anchor,
                    CommandArgument.getDouble(context, "x"),
                    CommandArgument.getDouble(context, "y"),
                    CommandArgument.getDouble(context, "z"),
                    CommandArgument.getFloat(context, "yaw"),
                    CommandArgument.getFloat(context, "pitch"),
                    CommandArgument.getFloat(context, "roll"),
                    CommandArgument.getLong(context, "durationMillis"),
                    CommandArgument.getFloat(context, "fov"),
                    CommandArgument.getFloat(context, "distance"),
                    CommandArgument.getString(context, "vision"),
                    null,
                    bone);
        } catch (IllegalArgumentException error) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] surface op=command_rejected player={} id={} reason={}",
                    player.getGameProfile().getName(), identifier, error.getMessage());
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.failed");
            return 0;
        }
        if (!SurfaceCameraService.apply(player, identifier, update)) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.failed");
            return 0;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.set",
                identifier, player.getDisplayName(), space);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String identifier = CommandArgument.getString(context, "identifier");
        if (!SurfaceCameraService.validateIdentifier(identifier)) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.failed");
            return 0;
        }
        SurfaceCameraService.remove(player, identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.removed",
                identifier, player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        SurfaceCameraService.remove(player, null);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.cleared",
                player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int state(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        Map<String, SurfaceCameraUpdate> overrides = SurfaceCameraService.snapshot(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=state player={} count={}",
                player.getGameProfile().getName(), overrides.size());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.state",
                player.getDisplayName(), overrides.size());
        return Command.SINGLE_SUCCESS;
    }
}
