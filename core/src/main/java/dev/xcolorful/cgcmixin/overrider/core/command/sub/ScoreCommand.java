package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataStorage;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataType;
import dev.xcolorful.cgcmixin.overrider.core.storage.FloatScoreData;
import dev.xcolorful.cgcmixin.overrider.core.storage.ScoreData;
import dev.xcolorful.cgcmixin.overrider.core.storage.StringScoreData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Function;

/**
 * 计分板指令族：/cgcmoverrider score string|float create|remove|set|get|unset。
 * 数据保存在 {@link DataStorage} 中。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScoreCommand {

    private ScoreCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("score")
                .then(Commands.literal("string")
                        .then(createNode(DataType.STRING))
                        .then(removeNode(DataType.STRING))
                        .then(Commands.literal("set")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .then(Commands.argument("value", StringArgumentType.string())
                                                        .executes(ScoreCommand::setString)))))
                        .then(getNode(DataType.STRING, Function.identity()))
                        .then(unsetNode(DataType.STRING)))
                .then(Commands.literal("float")
                        .then(createNode(DataType.FLOAT))
                        .then(removeNode(DataType.FLOAT))
                        .then(Commands.literal("set")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .then(Commands.argument("value", FloatArgumentType.floatArg())
                                                        .executes(ScoreCommand::setFloat)))))
                        .then(getNode(DataType.FLOAT, String::valueOf))
                        .then(unsetNode(DataType.FLOAT)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T, S extends ScoreData<T>> LiteralArgumentBuilder<CommandSourceStack> createNode(DataType<T, S> type) {
        return Commands.literal("create")
                .then(Commands.argument("name", StringArgumentType.string())
                        .executes(context -> {
                            String name = StringArgumentType.getString(context, "name");
                            DataStorage storage = DataStorage.get(context.getSource().getServer());
                            if (storage.addScore(type, name) == null) {
                                OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.existed", name);
                                return 0;
                            }
                            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.created", name);
                            return Command.SINGLE_SUCCESS;
                        }));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T, S extends ScoreData<T>> LiteralArgumentBuilder<CommandSourceStack> removeNode(DataType<T, S> type) {
        return Commands.literal("remove")
                .then(Commands.argument("name", StringArgumentType.string())
                        .executes(context -> {
                            String name = StringArgumentType.getString(context, "name");
                            DataStorage storage = DataStorage.get(context.getSource().getServer());
                            if (!storage.removeScore(type, name)) {
                                OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.not_existed", name);
                                return 0;
                            }
                            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.removed", name);
                            return Command.SINGLE_SUCCESS;
                        }));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T, S extends ScoreData<T>> LiteralArgumentBuilder<CommandSourceStack> getNode(
            DataType<T, S> type, Function<T, String> formatter) {
        return Commands.literal("get")
                .then(Commands.argument("name", StringArgumentType.string())
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    DataStorage storage = DataStorage.get(context.getSource().getServer());
                                    S score = storage.getScore(type, name);
                                    if (score == null) {
                                        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.not_existed", name);
                                        return 0;
                                    }
                                    OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.value",
                                            name, player.getDisplayName(), formatter.apply(score.getValue(player)));
                                    return Command.SINGLE_SUCCESS;
                                })));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T, S extends ScoreData<T>> LiteralArgumentBuilder<CommandSourceStack> unsetNode(DataType<T, S> type) {
        return Commands.literal("unset")
                .then(Commands.argument("name", StringArgumentType.string())
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    DataStorage storage = DataStorage.get(context.getSource().getServer());
                                    S score = storage.getScore(type, name);
                                    if (score == null) {
                                        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.not_existed", name);
                                        return 0;
                                    }
                                    score.removeValue(player);
                                    OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
                                    return Command.SINGLE_SUCCESS;
                                })));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int setString(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String value = StringArgumentType.getString(context, "value");
        DataStorage storage = DataStorage.get(context.getSource().getServer());
        StringScoreData score = storage.getScore(DataType.STRING, name);
        if (score == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.not_existed", name);
            return 0;
        }
        score.setValue(player, value);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int setFloat(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        float value = FloatArgumentType.getFloat(context, "value");
        DataStorage storage = DataStorage.get(context.getSource().getServer());
        FloatScoreData score = storage.getScore(DataType.FLOAT, name);
        if (score == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.score.not_existed", name);
            return 0;
        }
        score.setValue(player, value);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
        return Command.SINGLE_SUCCESS;
    }
}
