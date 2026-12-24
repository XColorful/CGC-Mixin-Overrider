package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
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
import net.minecraft.commands.arguments.EntityArgument;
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
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("identifier", StringArgumentType.string())
                                                .executes(SurfaceCommand::remove))))
                        .then(Commands.literal("clear")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(SurfaceCommand::clear)))
                        .then(Commands.literal("state")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(SurfaceCommand::state))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> worldBranch() {
        return Commands.literal("world")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("identifier", StringArgumentType.string())
                                .then(coordinates(ctx -> set(ctx, "world", null, null)))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> playerBranch() {
        return Commands.literal("player")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("identifier", StringArgumentType.string())
                                .then(coordinates(ctx -> set(ctx, "player", null, null)))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> entityBranch() {
        return Commands.literal("entity")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("identifier", StringArgumentType.string())
                                .then(Commands.argument("anchor", EntityArgument.entity())
                                        .then(coordinates(ctx -> {
                                            Entity anchor = EntityArgument.getEntity(ctx, "anchor");
                                            return set(ctx, "entity", anchor.getId(), null);
                                        })))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LiteralArgumentBuilder<CommandSourceStack> boneBranch() {
        return Commands.literal("bone")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("identifier", StringArgumentType.string())
                                .then(Commands.argument("bone", StringArgumentType.word())
                                        .then(coordinates(ctx -> set(ctx, "bone", null,
                                                StringArgumentType.getString(ctx, "bone")))))));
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
        return Commands.argument("x", DoubleArgumentType.doubleArg())
                .then(Commands.argument("y", DoubleArgumentType.doubleArg())
                        .then(Commands.argument("z", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("yaw", FloatArgumentType.floatArg())
                                        .then(Commands.argument("pitch", FloatArgumentType.floatArg())
                                                .then(Commands.argument("roll", FloatArgumentType.floatArg())
                                                        .then(Commands.argument("fov", FloatArgumentType.floatArg())
                                                                .then(Commands.argument("distance", FloatArgumentType.floatArg())
                                                                        .then(Commands.argument("vision", StringArgumentType.word())
                                                                                .then(Commands.argument("durationMillis", LongArgumentType.longArg(0L))
                                                                                        .executes(terminal::execute))))))))));
    }


    @NeedHumanReview
    @PureAiGenerated
    private static int set(CommandContext<CommandSourceStack> context, String space, Integer anchor, String bone)
            throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String identifier = StringArgumentType.getString(context, "identifier");
        SurfaceCameraUpdate update;
        try {
            update = new SurfaceCameraUpdate(
                    space,
                    anchor,
                    DoubleArgumentType.getDouble(context, "x"),
                    DoubleArgumentType.getDouble(context, "y"),
                    DoubleArgumentType.getDouble(context, "z"),
                    FloatArgumentType.getFloat(context, "yaw"),
                    FloatArgumentType.getFloat(context, "pitch"),
                    FloatArgumentType.getFloat(context, "roll"),
                    LongArgumentType.getLong(context, "durationMillis"),
                    FloatArgumentType.getFloat(context, "fov"),
                    FloatArgumentType.getFloat(context, "distance"),
                    StringArgumentType.getString(context, "vision"),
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
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String identifier = StringArgumentType.getString(context, "identifier");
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
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        SurfaceCameraService.remove(player, null);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.cleared",
                player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int state(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        Map<String, SurfaceCameraUpdate> overrides = SurfaceCameraService.snapshot(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=state player={} count={}",
                player.getGameProfile().getName(), overrides.size());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.surface.camera.state",
                player.getDisplayName(), overrides.size());
        return Command.SINGLE_SUCCESS;
    }
}
