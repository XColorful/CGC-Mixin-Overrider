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
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntity;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayManager;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplaySpec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Map;

/**
 * F18 调试指令：/cgcmoverrider display spawn|update|remove|list。
 * <p>
 * 用于在无 F14 技能动作的情况下验证展示实体创建/参数更新/销毁与客户端渲染；
 * 所有操作写入 {@code [cgcmoverrider-debug]} 日志。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayCommand {

    private CustomDisplayCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("display")
                .then(Commands.literal("spawn")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("modelId", StringArgumentType.string())
                                        .then(Commands.argument("textureId", StringArgumentType.string())
                                                .executes(context -> spawn(context, 40, null, null, 1.0f, true))
                                                .then(Commands.argument("life", IntegerArgumentType.integer(-1))
                                                        .executes(context -> spawn(context,
                                                                IntegerArgumentType.getInteger(context, "life"),
                                                                null, null, 1.0f, true))
                                                        .then(Commands.argument("animationId", StringArgumentType.string())
                                                                .then(Commands.argument("animationName", StringArgumentType.string())
                                                                        .executes(context -> spawn(context,
                                                                                IntegerArgumentType.getInteger(context, "life"),
                                                                                StringArgumentType.getString(context, "animationId"),
                                                                                StringArgumentType.getString(context, "animationName"),
                                                                                1.0f, true))
                                                                        .then(Commands.argument("scale", FloatArgumentType.floatArg(0.01f))
                                                                                .executes(context -> spawn(context,
                                                                                        IntegerArgumentType.getInteger(context, "life"),
                                                                                        StringArgumentType.getString(context, "animationId"),
                                                                                        StringArgumentType.getString(context, "animationName"),
                                                                                        FloatArgumentType.getFloat(context, "scale"), true))
                                                                                .then(Commands.argument("visible", BoolArgumentType.bool())
                                                                                        .executes(context -> spawn(context,
                                                                                                IntegerArgumentType.getInteger(context, "life"),
                                                                                                StringArgumentType.getString(context, "animationId"),
                                                                                                StringArgumentType.getString(context, "animationName"),
                                                                                                FloatArgumentType.getFloat(context, "scale"),
                                                                                                BoolArgumentType.getBool(context, "visible"))))))))))))
                .then(Commands.literal("update")
                        .then(Commands.argument("entity", EntityArgument.entity())
                                .then(Commands.literal("visible")
                                        .then(Commands.argument("value", BoolArgumentType.bool())
                                                .executes(CustomDisplayCommand::updateVisible)))
                                .then(Commands.literal("scale")
                                        .then(Commands.argument("value", FloatArgumentType.floatArg(0.01f))
                                                .executes(CustomDisplayCommand::updateScale)))
                                .then(Commands.literal("animation")
                                        .then(Commands.argument("name", StringArgumentType.string())
                                                .executes(CustomDisplayCommand::updateAnimation)))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("entity", EntityArgument.entity())
                                .executes(CustomDisplayCommand::remove)))
                .then(Commands.literal("list").executes(CustomDisplayCommand::list));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int spawn(CommandContext<CommandSourceStack> context, int life,
                             String animationId, String animationName, float scale, boolean visible)
            throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        String modelId = StringArgumentType.getString(context, "modelId");
        String textureId = StringArgumentType.getString(context, "textureId");
        CustomDisplaySpec spec = CustomDisplaySpec.basic(modelId, textureId, life)
                .withAnimation(animationId, animationName, 0, null)
                .withVisibility(visible, scale);
        CustomDisplayEntity entity = CustomDisplayManager.spawnAt(player, spec);
        if (entity == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.spawn_failed");
            return 0;
        }
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] display spawn player={} entityId={} model={} texture={} life={} scale={} visible={}",
                player.getGameProfile().getName(), entity.getId(), modelId, textureId, life, scale, visible);
        context.getSource().sendSuccess(() -> Component.translatable("message.cgcmoverrider.prefix")
                .append(Component.translatable("message.cgcmoverrider.display.spawned", entity.getId())), false);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static CustomDisplayEntity requireDisplay(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(context, "entity");
        return entity instanceof CustomDisplayEntity display ? display : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int updateVisible(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CustomDisplayEntity entity = requireDisplay(context);
        if (entity == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.not_display");
            return 0;
        }
        boolean value = BoolArgumentType.getBool(context, "value");
        CustomDisplayManager.update(entity, data -> {
            data.putBoolean(CustomDisplayEntity.KEY_VISIBLE, value);
            return data;
        });
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] display update entityId={} visible={}", entity.getId(), value);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.updated", entity.getId());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int updateScale(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CustomDisplayEntity entity = requireDisplay(context);
        if (entity == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.not_display");
            return 0;
        }
        float value = FloatArgumentType.getFloat(context, "value");
        CustomDisplayManager.update(entity, data -> {
            data.putFloat(CustomDisplayEntity.KEY_SCALE, value);
            return data;
        });
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] display update entityId={} scale={}", entity.getId(), value);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.updated", entity.getId());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int updateAnimation(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CustomDisplayEntity entity = requireDisplay(context);
        if (entity == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.not_display");
            return 0;
        }
        String name = StringArgumentType.getString(context, "name");
        CustomDisplayManager.update(entity, data -> {
            data.putString(CustomDisplayEntity.KEY_ANIMATION_NAME, name);
            return data;
        });
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] display update entityId={} animation={}", entity.getId(), name);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.updated", entity.getId());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(context, "entity");
        if (!(entity instanceof CustomDisplayEntity display)) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.not_display");
            return 0;
        }
        int id = display.getId();
        CustomDisplayManager.remove(display);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] display remove entityId={}", id);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.display.removed", id);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int list(CommandContext<CommandSourceStack> context) {
        Map<CustomDisplayEntity, ?> instances = CustomDisplayManager.getInstances();
        StringBuilder builder = new StringBuilder();
        for (CustomDisplayEntity entity : instances.keySet()) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(entity.getId()).append('@')
                    .append(String.format("%.1f,%.1f,%.1f", entity.getX(), entity.getY(), entity.getZ()));
        }
        String summary = builder.toString();
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] display list count={} entries=[{}]", instances.size(), summary);
        context.getSource().sendSuccess(() -> Component.translatable("message.cgcmoverrider.prefix")
                .append(Component.translatable("message.cgcmoverrider.display.list", instances.size(), summary)), false);
        return Command.SINGLE_SUCCESS;
    }
}
