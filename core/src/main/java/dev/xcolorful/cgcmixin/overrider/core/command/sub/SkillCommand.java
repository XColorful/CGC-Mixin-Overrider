package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.TriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.ActionManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillReloadCoordinator;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillReloadResult;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;

/**
 * 技能系统调试/重载指令（{@code /cgcmoverrider skill ...}）。
 * <p>
 * 提供重载、列表、手动触发/反向触发、取消、表达式求值与定义列表，供游戏内验证与排查使用。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillCommand {

    private SkillCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("skill")
                .then(Commands.literal("reload")
                        .executes(context -> {
                            SkillReloadResult result = SkillReloadCoordinator.reloadNow();
                            if (result.isSuccess()) {
                                OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.skill.reload_success",
                                        result.getServerSkills(), result.getPackSkills());
                            } else {
                                OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.skill.reload_failed");
                            }
                            return result.isSuccess() ? Command.SINGLE_SUCCESS : 0;
                        }))
                .then(Commands.literal("list")
                        .executes(context -> {
                            int total = SkillManager.snapshotSkills().values().stream().mapToInt(List::size).sum();
                            String summary = SkillManager.snapshotSkills().entrySet().stream()
                                    .filter(entry -> !entry.getValue().isEmpty())
                                    .map(entry -> entry.getKey().name() + "=" + entry.getValue().size())
                                    .reduce((a, b) -> a + ", " + b).orElse("none");
                            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.skill.list",
                                    total, summary, SkillManager.conditionNames().size(), SkillManager.actionNames().size());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("trigger")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("trigger", StringArgumentType.word())
                                        .executes(context -> trigger(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "trigger"), -1, false))
                                        .then(Commands.argument("magicNum", IntegerArgumentType.integer(-1))
                                                .executes(context -> trigger(context.getSource(),
                                                        EntityArgument.getPlayer(context, "player"),
                                                        StringArgumentType.getString(context, "trigger"),
                                                        IntegerArgumentType.getInteger(context, "magicNum"), false))))))
                .then(Commands.literal("reverse")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("trigger", StringArgumentType.word())
                                        .executes(context -> trigger(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "trigger"), -1, true))
                                        .then(Commands.argument("magicNum", IntegerArgumentType.integer(-1))
                                                .executes(context -> trigger(context.getSource(),
                                                        EntityArgument.getPlayer(context, "player"),
                                                        StringArgumentType.getString(context, "trigger"),
                                                        IntegerArgumentType.getInteger(context, "magicNum"), true))))))
                .then(Commands.literal("cancel")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("skill", StringArgumentType.word())
                                        .executes(context -> cancel(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "skill"), 0, false))
                                        .then(Commands.argument("duration", IntegerArgumentType.integer(0))
                                                .executes(context -> cancel(context.getSource(),
                                                        EntityArgument.getPlayer(context, "player"),
                                                        StringArgumentType.getString(context, "skill"),
                                                        IntegerArgumentType.getInteger(context, "duration"), false))
                                                .then(Commands.argument("runRemaining", BoolArgumentType.bool())
                                                        .executes(context -> cancel(context.getSource(),
                                                                EntityArgument.getPlayer(context, "player"),
                                                                StringArgumentType.getString(context, "skill"),
                                                                IntegerArgumentType.getInteger(context, "duration"),
                                                                BoolArgumentType.getBool(context, "runRemaining"))))))))
                .then(Commands.literal("eval")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("expression", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                            String expression = StringArgumentType.getString(context, "expression");
                                            String value = ExpressionHelper.evaluate(expression, new SkillContext(player),
                                                    player, player, Map.of()).asString();
                                            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.skill.eval", value);
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("conditions")
                        .executes(context -> {
                            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.skill.conditions",
                                    String.join(", ", SkillManager.conditionNames()));
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("actions")
                        .executes(context -> {
                            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.skill.actions",
                                    String.join(", ", ActionManager.registeredNames()));
                            return Command.SINGLE_SUCCESS;
                        }));
    }

    private static int trigger(CommandSourceStack source, ServerPlayer player, String triggerName,
                               int magicNum, boolean reverse) {
        TriggerType type = TriggerType.fromString(triggerName);
        if (type == null) {
            OverriderCommands.reply(source, "message.cgcmoverrider.skill.unknown_trigger", triggerName);
            return 0;
        }
        SkillContext context = new SkillContext(player);
        if (reverse) {
            SkillManager.triggerReverse(type, context, magicNum);
        } else {
            SkillManager.trigger(type, context, magicNum);
        }
        OverriderCommands.reply(source, "message.cgcmoverrider.skill.triggered",
                reverse ? "reverse" : "trigger", type.name(), player.getGameProfile().getName(), magicNum);
        CustomGun.LOGGER.info("[cgcmoverrider-debug] skill {} {} for {} magicNum={}",
                reverse ? "reverse" : "trigger", type.name(), player.getGameProfile().getName(), magicNum);
        return Command.SINGLE_SUCCESS;
    }

    private static int cancel(CommandSourceStack source, ServerPlayer player, String skillName,
                              int duration, boolean runRemaining) {
        SkillManager.cancelSkill(player, skillName, duration, runRemaining);
        OverriderCommands.reply(source, "message.cgcmoverrider.skill.cancelled",
                skillName, player.getGameProfile().getName(), duration);
        return Command.SINGLE_SUCCESS;
    }
}
