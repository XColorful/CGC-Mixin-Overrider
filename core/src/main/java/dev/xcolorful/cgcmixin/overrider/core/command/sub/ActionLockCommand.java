package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 调试指令：/cgcmoverrider actionlock ...，用于验证 F15 服务端动作锁与客户端同步。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionLockCommand {

    private static final String DEFAULT_IDENTIFIER = "command";

    private ActionLockCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("actionlock")
                .then(Commands.literal("lock")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("action", StringArgumentType.word())
                                        .suggests(ActionLockCommand::suggestActions)
                                        .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                                                .executes(ctx -> lockTimed(ctx, DEFAULT_IDENTIFIER))
                                                .then(Commands.argument("identifier", StringArgumentType.word())
                                                        .executes(ctx -> lockTimed(ctx, StringArgumentType.getString(ctx, "identifier"))))))))
                .then(Commands.literal("statuslock")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("action", StringArgumentType.word())
                                        .suggests(ActionLockCommand::suggestActions)
                                        .then(Commands.argument("status", StringArgumentType.word())
                                                .then(Commands.argument("identifier", StringArgumentType.word())
                                                        .executes(ActionLockCommand::lockStatus))))))
                .then(Commands.literal("internal")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("action", StringArgumentType.word())
                                        .suggests(ActionLockCommand::suggestActions)
                                        .then(Commands.argument("identifier", StringArgumentType.word())
                                                .executes(ActionLockCommand::lockInternal)))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("action", StringArgumentType.word())
                                        .suggests(ActionLockCommand::suggestActions)
                                        .then(Commands.argument("identifier", StringArgumentType.word())
                                                .executes(ActionLockCommand::removeTimed)))))
                .then(Commands.literal("removestatus")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("action", StringArgumentType.word())
                                        .suggests(ActionLockCommand::suggestActions)
                                        .then(Commands.argument("status", StringArgumentType.word())
                                                .then(Commands.argument("identifier", StringArgumentType.word())
                                                        .executes(ActionLockCommand::removeStatus))))))
                .then(Commands.literal("removeinternal")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("action", StringArgumentType.word())
                                        .suggests(ActionLockCommand::suggestActions)
                                        .then(Commands.argument("identifier", StringArgumentType.word())
                                                .executes(ActionLockCommand::removeInternal)))))
                .then(Commands.literal("statusenter")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("status", StringArgumentType.word())
                                        .executes(ActionLockCommand::statusEnter))))
                .then(Commands.literal("statusleave")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("status", StringArgumentType.word())
                                        .executes(ActionLockCommand::statusLeave))))
                .then(Commands.literal("clear")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ActionLockCommand::clear)))
                .then(Commands.literal("disableitem")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                                        .executes(ActionLockCommand::disableItem))))
                .then(Commands.literal("get")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ActionLockCommand::getState)));
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestActions(
            CommandContext<CommandSourceStack> context,
            com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (ActionLockAction action : ActionLockAction.values()) {
            builder.suggest(action.name().toLowerCase(Locale.ROOT));
        }
        return builder.buildFuture();
    }

    private static int lockTimed(CommandContext<CommandSourceStack> context, String identifier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockAction action = parseAction(context);
        if (action == null) {
            return 0;
        }
        int ticks = IntegerArgumentType.getInteger(context, "ticks");
        ActionLockManager.cancelAction(player, action, ticks, identifier);
        log(context, "lock", player, action, "ticks=" + ticks + " id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.applied",
                player.getDisplayName(), action.name(), String.valueOf(ticks));
        return Command.SINGLE_SUCCESS;
    }

    private static int lockStatus(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockAction action = parseAction(context);
        if (action == null) {
            return 0;
        }
        String status = StringArgumentType.getString(context, "status");
        String identifier = StringArgumentType.getString(context, "identifier");
        ActionLockManager.cancelAction(player, action, status, identifier);
        log(context, "statuslock", player, action, "status=" + status + " id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.applied",
                player.getDisplayName(), action.name(), status);
        return Command.SINGLE_SUCCESS;
    }

    private static int lockInternal(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockAction action = parseAction(context);
        if (action == null) {
            return 0;
        }
        String identifier = StringArgumentType.getString(context, "identifier");
        ActionLockManager.cancelInternalAction(player, action, identifier);
        log(context, "internal", player, action, "id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.applied",
                player.getDisplayName(), action.name(), identifier);
        return Command.SINGLE_SUCCESS;
    }

    private static int removeTimed(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockAction action = parseAction(context);
        if (action == null) {
            return 0;
        }
        String identifier = StringArgumentType.getString(context, "identifier");
        ActionLockManager.removeCancel(player, action, identifier);
        log(context, "remove", player, action, "id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.removed",
                player.getDisplayName(), action.name());
        return Command.SINGLE_SUCCESS;
    }

    private static int removeStatus(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockAction action = parseAction(context);
        if (action == null) {
            return 0;
        }
        String status = StringArgumentType.getString(context, "status");
        String identifier = StringArgumentType.getString(context, "identifier");
        ActionLockManager.removeCancel(player, action, status, identifier);
        log(context, "removestatus", player, action, "status=" + status + " id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.removed",
                player.getDisplayName(), action.name());
        return Command.SINGLE_SUCCESS;
    }

    private static int removeInternal(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockAction action = parseAction(context);
        if (action == null) {
            return 0;
        }
        String identifier = StringArgumentType.getString(context, "identifier");
        ActionLockManager.removeInternalAction(player, action, identifier);
        log(context, "removeinternal", player, action, "id=" + identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.removed",
                player.getDisplayName(), action.name());
        return Command.SINGLE_SUCCESS;
    }

    private static int statusEnter(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String status = StringArgumentType.getString(context, "status");
        ActionLockManager.notifyStatusEntry(player, status);
        log(context, "statusenter", player, null, "status=" + status);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.status_entered",
                player.getDisplayName(), status);
        return Command.SINGLE_SUCCESS;
    }

    private static int statusLeave(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String status = StringArgumentType.getString(context, "status");
        ActionLockManager.notifyStatusLeave(player, status);
        log(context, "statusleave", player, null, "status=" + status);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.status_left",
                player.getDisplayName(), status);
        return Command.SINGLE_SUCCESS;
    }

    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        ActionLockManager.reinitialize(player);
        log(context, "clear", player, null, "");
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
        return Command.SINGLE_SUCCESS;
    }

    private static int disableItem(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        int ticks = IntegerArgumentType.getInteger(context, "ticks");
        ActionLockManager.disableMainHandItem(player, ticks);
        log(context, "disableitem", player, null, "ticks=" + ticks);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.item_disabled",
                player.getDisplayName(), String.valueOf(ticks));
        return Command.SINGLE_SUCCESS;
    }

    private static int getState(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        Set<ActionLockAction> actions = ActionLockManager.getLockedActions(player);
        String joined = actions.isEmpty() ? "none"
                : actions.stream().map(Enum::name).collect(Collectors.joining(","));
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.state",
                player.getDisplayName(), joined);
        return Command.SINGLE_SUCCESS;
    }

    private static ActionLockAction parseAction(CommandContext<CommandSourceStack> context) {
        String raw = StringArgumentType.getString(context, "action");
        ActionLockAction action = ActionLockAction.fromName(raw);
        if (action == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.actionlock.invalid_action", raw);
        }
        return action;
    }

    private static void log(CommandContext<CommandSourceStack> context, String operation, ServerPlayer player,
                            ActionLockAction action, String detail) {
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] actionlock op={} player={} action={} {}",
                operation, player.getGameProfile().getName(), action == null ? "-" : action.name(), detail);
    }
}
