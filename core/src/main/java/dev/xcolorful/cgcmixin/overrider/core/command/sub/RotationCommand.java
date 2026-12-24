package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import dev.xcolorful.customgun.core.api.minecraft.command.CommandArgument;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.rotation.ForceRotationSpec;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationLimit;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationManager;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationSpec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 调试指令：/cgcmoverrider rotation ...，用于验证 F16 旋转限制、状态限制与强制转向。
 */
@NeedHumanReview
@PureAiGenerated
public final class RotationCommand {

    private static final String DEFAULT_IDENTIFIER = "command";

    private RotationCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("rotation")
                .then(Commands.literal("limit")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("ticks", CommandArgument._int(0))
                                        .then(Commands.argument("yawMin", CommandArgument._double(-180.0, 180.0))
                                                .then(Commands.argument("yawMax", CommandArgument._double(-180.0, 180.0))
                                                        .then(Commands.argument("pitchMin", CommandArgument._double(-180.0, 180.0))
                                                                .then(Commands.argument("pitchMax", CommandArgument._double(-180.0, 180.0))
                                                                        .executes(ctx -> limit(ctx, DEFAULT_IDENTIFIER))
                                                                        .then(Commands.argument("identifier", CommandArgument._word())
                                                                                .executes(ctx -> limit(ctx,
                                                                                        CommandArgument.getString(ctx, "identifier")))))))))))
                .then(Commands.literal("statuslock")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("status", CommandArgument._word())
                                        .then(Commands.argument("yawMin", CommandArgument._double(-180.0, 180.0))
                                                .then(Commands.argument("yawMax", CommandArgument._double(-180.0, 180.0))
                                                        .then(Commands.argument("pitchMin", CommandArgument._double(-180.0, 180.0))
                                                                .then(Commands.argument("pitchMax", CommandArgument._double(-180.0, 180.0))
                                                                        .executes(ctx -> statusLimit(ctx, DEFAULT_IDENTIFIER))
                                                                        .then(Commands.argument("identifier", CommandArgument._word())
                                                                                .executes(ctx -> statusLimit(ctx,
                                                                                        CommandArgument.getString(ctx, "identifier")))))))))))
                .then(Commands.literal("unlock")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("identifier", CommandArgument._word())
                                        .executes(RotationCommand::unlock))))
                .then(Commands.literal("unlockstatus")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("status", CommandArgument._word())
                                        .then(Commands.argument("identifier", CommandArgument._word())
                                                .executes(RotationCommand::unlockStatus)))))
                .then(Commands.literal("statusenter")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("status", CommandArgument._word())
                                        .executes(RotationCommand::statusEnter))))
                .then(Commands.literal("statusleave")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("status", CommandArgument._word())
                                        .executes(RotationCommand::statusLeave))))
                .then(Commands.literal("force")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("yaw", CommandArgument._float())
                                        .then(Commands.argument("pitch", CommandArgument._float())
                                                .executes(ctx -> force(ctx, false, 0))
                                                .then(Commands.argument("relative", CommandArgument._bool())
                                                        .executes(ctx -> force(ctx,
                                                                CommandArgument.getBool(ctx, "relative"), 0))
                                                        .then(Commands.argument("ticks", CommandArgument._int(0))
                                                                .executes(ctx -> force(ctx,
                                                                        CommandArgument.getBool(ctx, "relative"),
                                                                        CommandArgument.getInteger(ctx, "ticks")))))))))
                .then(Commands.literal("stopforce")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(RotationCommand::stopForce)))
                .then(Commands.literal("clear")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(RotationCommand::clear)))
                .then(Commands.literal("get")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(RotationCommand::getState)));
    }

    private static int limit(CommandContext<CommandSourceStack> context, String identifier) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        int ticks = CommandArgument.getInteger(context, "ticks");
        RotationSpec spec = parseSpec(context);
        if (spec == null) {
            return 0;
        }
        RotationManager.applyLimit(player, spec, ticks, identifier);
        log("limit", player, "ticks=" + ticks + " id=" + identifier + " yaw=[" + spec.yawMin() + "," + spec.yawMax()
                + "] pitch=[" + spec.pitchMin() + "," + spec.pitchMax() + "]");
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.rotation.limit_applied",
                player.getDisplayName(), String.valueOf(ticks), identifier);
        return Command.SINGLE_SUCCESS;
    }

    private static int statusLimit(CommandContext<CommandSourceStack> context, String identifier) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String status = CommandArgument.getString(context, "status");
        RotationSpec spec = parseSpec(context);
        if (spec == null) {
            return 0;
        }
        RotationManager.applyStatusLimit(player, spec, status, identifier);
        log("statuslimit", player, "status=" + status + " id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.rotation.limit_applied",
                player.getDisplayName(), status, identifier);
        return Command.SINGLE_SUCCESS;
    }

    private static RotationSpec parseSpec(CommandContext<CommandSourceStack> context) {
        double yawMin = CommandArgument.getDouble(context, "yawMin");
        double yawMax = CommandArgument.getDouble(context, "yawMax");
        double pitchMin = CommandArgument.getDouble(context, "pitchMin");
        double pitchMax = CommandArgument.getDouble(context, "pitchMax");
        try {
            return RotationSpec.centered(yawMin, yawMax, pitchMin, pitchMax);
        } catch (IllegalArgumentException e) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return null;
        }
    }

    private static int unlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String identifier = CommandArgument.getString(context, "identifier");
        RotationManager.removeLimit(player, identifier);
        log("unlock", player, "id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.rotation.removed",
                player.getDisplayName(), identifier);
        return Command.SINGLE_SUCCESS;
    }

    private static int unlockStatus(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String status = CommandArgument.getString(context, "status");
        String identifier = CommandArgument.getString(context, "identifier");
        RotationManager.removeStatusLimit(player, status, identifier);
        log("unlockstatus", player, "status=" + status + " id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.rotation.removed",
                player.getDisplayName(), identifier);
        return Command.SINGLE_SUCCESS;
    }

    private static int statusEnter(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String status = CommandArgument.getString(context, "status");
        ActionLockManager.notifyStatusEntry(player, status);
        log("statusenter", player, "status=" + status);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.status_entered",
                player.getDisplayName(), status);
        return Command.SINGLE_SUCCESS;
    }

    private static int statusLeave(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String status = CommandArgument.getString(context, "status");
        ActionLockManager.notifyStatusLeave(player, status);
        RotationManager.leaveStatus(player, status);
        log("statusleave", player, "status=" + status);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.status_left",
                player.getDisplayName(), status);
        return Command.SINGLE_SUCCESS;
    }

    private static int force(CommandContext<CommandSourceStack> context, boolean relative, int ticks)
            throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        float yaw = CommandArgument.getFloat(context, "yaw");
        float pitch = CommandArgument.getFloat(context, "pitch");
        boolean started;
        try {
            started = RotationManager.forceRotation(player, new ForceRotationSpec(yaw, pitch, relative, ticks));
        } catch (IllegalArgumentException e) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return 0;
        }
        log("force", player, "yaw=" + yaw + " pitch=" + pitch + " relative=" + relative
                + " ticks=" + ticks + " started=" + started);
        OverriderCommands.reply(context.getSource(),
                started ? "message.cgcmoverrider.rotation.force_applied" : "message.cgcmoverrider.failed",
                player.getDisplayName(), yaw, pitch, ticks);
        return started ? Command.SINGLE_SUCCESS : 0;
    }

    private static int stopForce(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        RotationManager.stopForceRotation(player);
        log("stopforce", player, "");
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
        return Command.SINGLE_SUCCESS;
    }

    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        RotationManager.clear(player);
        log("clear", player, "");
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
        return Command.SINGLE_SUCCESS;
    }

    private static int getState(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        List<RotationLimit> limits = RotationManager.getLimits(player);
        String joined = limits.isEmpty() ? "none" : limits.stream()
                .map(limit -> String.format("[center=%.1f yaw=%.1f..%.1f pitch=%.1f..%.1f]",
                        limit.yawCenter(), limit.yawMin(), limit.yawMax(), limit.pitchMin(), limit.pitchMax()))
                .collect(Collectors.joining(","));
        boolean forcing = RotationManager.isForcingRotation(player);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.rotation.state",
                player.getDisplayName(), joined, forcing);
        log("get", player, "limits=" + joined + " forcing=" + forcing);
        return Command.SINGLE_SUCCESS;
    }

    private static void log(String operation, ServerPlayer player, String detail) {
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] rotation op={} player={} {}",
                operation, player.getGameProfile().getName(), detail);
    }
}
