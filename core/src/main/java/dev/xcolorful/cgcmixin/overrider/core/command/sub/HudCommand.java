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
import dev.xcolorful.cgcmixin.overrider.core.hud.HudElement;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * F24 调试指令：/cgcmoverrider hud add|remove|clear|flash|frostbite|tv|tvstop ...
 * 通过服务端消息验证自定义 HUD、闪光、冻伤与 TV 覆盖层链路。
 */
@NeedHumanReview
@PureAiGenerated
public final class HudCommand {

    private HudCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        var imageHeight = Commands.argument("imageHeight", CommandArgument._int(1, 4096))
                .executes(HudCommand::add);
        var imageWidth = Commands.argument("imageWidth", CommandArgument._int(1, 4096))
                .executes(HudCommand::add);
        imageWidth.then(imageHeight);
        var imagePath = Commands.argument("imagePath", CommandArgument._string())
                .executes(HudCommand::add);
        imagePath.then(imageWidth);
        var text = Commands.argument("text", CommandArgument._string()).executes(HudCommand::add);
        text.then(imagePath);
        var scale = Commands.argument("scale", CommandArgument._float(0.01f, 100.0f));
        scale.then(text);
        var z = Commands.argument("z", CommandArgument._double());
        z.then(scale);
        var y = Commands.argument("y", CommandArgument._double());
        y.then(z);
        var x = Commands.argument("x", CommandArgument._double());
        x.then(y);
        var anchor = Commands.argument("anchor", CommandArgument._word());
        anchor.then(x);
        var alignment = Commands.argument("alignment", CommandArgument._word());
        alignment.then(anchor);
        var renderSpace = Commands.argument("renderSpace", CommandArgument._word());
        renderSpace.then(alignment);
        var identifier = Commands.argument("identifier", CommandArgument._word());
        identifier.then(renderSpace);
        var addPlayer = Commands.argument("player", CommandArgument._player());
        addPlayer.then(identifier);
        var add = Commands.literal("add").then(addPlayer);

        var removeIdentifier = Commands.argument("identifier", CommandArgument._word());
        var removePlayer = Commands.argument("player", CommandArgument._player());
        removePlayer.then(removeIdentifier.executes(HudCommand::remove));
        var remove = Commands.literal("remove").then(removePlayer);

        var clearPlayer = Commands.argument("player", CommandArgument._player()).executes(HudCommand::clear);
        var clear = Commands.literal("clear").then(clearPlayer);

        var flashPlayer = Commands.argument("player", CommandArgument._player());
        var flashStrength = Commands.argument("strength", CommandArgument._int(1, 100));
        var flashFadeOut = Commands.argument("fadeOutMillis", CommandArgument._long(0L));
        var flashFadeIn = Commands.argument("fadeInMillis", CommandArgument._long(0L));
        var flashDuration = Commands.argument("durationMillis", CommandArgument._long(0L));
        flashDuration.then(flashFadeIn.then(flashFadeOut.then(flashStrength.executes(HudCommand::flash))));
        flashPlayer.then(flashDuration);
        var flash = Commands.literal("flash").then(flashPlayer);

        var frostbitePlayer = Commands.argument("player", CommandArgument._player());
        var frostbiteTicks = Commands.argument("ticks", CommandArgument._int(0));
        frostbitePlayer.then(frostbiteTicks.executes(HudCommand::frostbite));
        var frostbite = Commands.literal("frostbite").then(frostbitePlayer);

        var tvPlayer = Commands.argument("player", CommandArgument._player());
        var tvTexture = Commands.argument("texture", CommandArgument._string()).executes(HudCommand::tv);
        var tvHeight = Commands.argument("relativeHeight", CommandArgument._float());
        tvHeight.then(tvTexture);
        var tvMaxSpeed = Commands.argument("maxSpeed", CommandArgument._float(0.0f));
        tvMaxSpeed.then(tvHeight);
        var tvSpeed = Commands.argument("speed", CommandArgument._float(0.0f));
        tvSpeed.then(tvMaxSpeed);
        var tvYaw = Commands.argument("yaw", CommandArgument._float());
        tvYaw.then(tvSpeed);
        tvPlayer.then(tvYaw);
        var tv = Commands.literal("tv").then(tvPlayer);

        var tvStopPlayer = Commands.argument("player", CommandArgument._player()).executes(HudCommand::tvStop);
        var tvStop = Commands.literal("tvstop").then(tvStopPlayer);

        return Commands.literal("hud")
                .then(add)
                .then(remove)
                .then(clear)
                .then(flash)
                .then(frostbite)
                .then(tv)
                .then(tvStop);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int add(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String identifier = CommandArgument.getString(context, "identifier");
        String renderSpaceRaw = CommandArgument.getString(context, "renderSpace");
        String alignmentRaw = CommandArgument.getString(context, "alignment");
        String anchorRaw = CommandArgument.getString(context, "anchor");
        HudElement.RenderSpace renderSpace = parseEnum(HudElement.RenderSpace.class, renderSpaceRaw);
        HudElement.Alignment alignment = parseEnum(HudElement.Alignment.class, alignmentRaw);
        HudElement.Anchor anchor = parseEnum(HudElement.Anchor.class, anchorRaw);
        if (renderSpace == null || alignment == null || anchor == null) {
            String invalid = renderSpace == null ? renderSpaceRaw : alignment == null ? alignmentRaw : anchorRaw;
            context.getSource().sendFailure(
                    Component.translatable("message.cgcmoverrider.hud.invalid_argument", invalid));
            return 0;
        }
        double x = CommandArgument.getDouble(context, "x");
        double y = CommandArgument.getDouble(context, "y");
        double z = CommandArgument.getDouble(context, "z");
        float scale = CommandArgument.getFloat(context, "scale");
        String text = CommandArgument.getString(context, "text");
        String imagePath = hasArgument(context, "imagePath")
                ? CommandArgument.getString(context, "imagePath") : null;
        int imageWidth = hasArgument(context, "imageWidth")
                ? CommandArgument.getInteger(context, "imageWidth") : 256;
        int imageHeight = hasArgument(context, "imageHeight")
                ? CommandArgument.getInteger(context, "imageHeight") : 256;
        HudElement element = new HudElement(identifier, renderSpace, alignment, anchor,
                x, y, z, scale, text, imagePath, imageWidth, imageHeight, null, null);
        HudManager.add(player, element);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] hud add player={} identifier={} space={} alignment={} anchor={} x={} y={} z={} scale={} text={} image={}",
                player.getGameProfile().getName(), identifier, renderSpace, alignment, anchor,
                x, y, z, scale, text, imagePath);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.added",
                player.getDisplayName(), identifier);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        String identifier = CommandArgument.getString(context, "identifier");
        HudManager.remove(player, identifier);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] hud remove player={} identifier={}",
                player.getGameProfile().getName(), identifier);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.removed",
                player.getDisplayName(), identifier);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        HudManager.clearPlayer(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] hud clear player={}",
                player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.cleared",
                player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int flash(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        long durationMillis = CommandArgument.getLong(context, "durationMillis");
        long fadeInMillis = CommandArgument.getLong(context, "fadeInMillis");
        long fadeOutMillis = CommandArgument.getLong(context, "fadeOutMillis");
        int strength = CommandArgument.getInteger(context, "strength");
        HudManager.sendFlash(player, durationMillis, fadeInMillis, fadeOutMillis, strength);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] hud flash player={} durationMillis={} fadeInMillis={} fadeOutMillis={} strength={}",
                player.getGameProfile().getName(), durationMillis, fadeInMillis, fadeOutMillis, strength);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.flash",
                player.getDisplayName(), durationMillis, strength);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int frostbite(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        int ticks = CommandArgument.getInteger(context, "ticks");
        HudManager.sendFrostbite(player, ticks);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] hud frostbite player={} ticks={}",
                player.getGameProfile().getName(), ticks);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.frostbite",
                player.getDisplayName(), ticks);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int tv(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        float yaw = CommandArgument.getFloat(context, "yaw");
        float speed = CommandArgument.getFloat(context, "speed");
        float maxSpeed = CommandArgument.getFloat(context, "maxSpeed");
        float relativeHeight = CommandArgument.getFloat(context, "relativeHeight");
        String texture = hasArgument(context, "texture")
                ? CommandArgument.getString(context, "texture") : null;
        HudManager.sendTvOverlay(player, true, yaw, speed, maxSpeed, relativeHeight, texture);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] hud tv player={} yaw={} speed={} maxSpeed={} relativeHeight={} texture={}",
                player.getGameProfile().getName(), yaw, speed, maxSpeed, relativeHeight, texture);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.tv_started",
                player.getDisplayName(), yaw);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int tvStop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        HudManager.sendTvOverlay(player, false, 0.0f, 0.0f, 0.0f, 0.0f, null);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] hud tvstop player={}",
                player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hud.tv_stopped",
                player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasArgument(CommandContext<CommandSourceStack> context, String name) {
        for (var node : context.getNodes()) {
            if (name.equals(node.getNode().getName())) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <E extends Enum<E>> E parseEnum(Class<E> enumType, String raw) {
        if (raw == null) {
            return null;
        }
        for (E value : enumType.getEnumConstants()) {
            if (value.name().equalsIgnoreCase(raw)) {
                return value;
            }
        }
        return null;
    }
}
