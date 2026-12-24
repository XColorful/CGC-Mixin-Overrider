package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraPath;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraPathSession;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraRaycastService;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraTraceResult;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraView;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraViewStateManager;
import dev.xcolorful.cgcmixin.overrider.core.camera.CoordinateType;
import dev.xcolorful.cgcmixin.overrider.core.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageCameraPath;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * 调试指令：/cgcmoverrider camera ...，用于验证 F17 镜头路径、远程相机与视角状态链路。
 * <ul>
 *     <li>{@code path <player> <type> <durationMillis> <x> <y> <z> <yaw> <pitch> <roll> <allowMove> <allowRotate>}；</li>
 *     <li>{@code remote <player> <entity> <durationTicks> [allowMove] [allowRotate]}；</li>
 *     <li>{@code stop <player>} / {@code state <player>} / {@code trace <player>}。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraCommand {

    private CameraCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("camera")
                .then(Commands.literal("path")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .then(Commands.argument("durationMillis", LongArgumentType.longArg(1L))
                                                .then(Commands.argument("x", DoubleArgumentType.doubleArg())
                                                        .then(Commands.argument("y", DoubleArgumentType.doubleArg())
                                                                .then(Commands.argument("z", DoubleArgumentType.doubleArg())
                                                                        .then(Commands.argument("yaw", FloatArgumentType.floatArg())
                                                                                .then(Commands.argument("pitch", FloatArgumentType.floatArg())
                                                                                        .then(Commands.argument("roll", FloatArgumentType.floatArg())
                                                                                                .then(Commands.argument("allowMove", BoolArgumentType.bool())
                                                                                                        .then(Commands.argument("allowRotate", BoolArgumentType.bool())
                                                                                                                .executes(CameraCommand::startPath)))))))))))))
                .then(Commands.literal("remote")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("entity", EntityArgument.entity())
                                        .then(Commands.argument("durationTicks", IntegerArgumentType.integer(0))
                                                .executes(ctx -> startRemote(ctx, false, false))
                                                .then(Commands.argument("allowMove", BoolArgumentType.bool())
                                                        .executes(ctx -> startRemote(ctx,
                                                                BoolArgumentType.getBool(ctx, "allowMove"), false))
                                                        .then(Commands.argument("allowRotate", BoolArgumentType.bool())
                                                                .executes(ctx -> startRemote(ctx,
                                                                        BoolArgumentType.getBool(ctx, "allowMove"),
                                                                        BoolArgumentType.getBool(ctx, "allowRotate")))))))))
                .then(Commands.literal("stop")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(CameraCommand::stop)))
                .then(Commands.literal("state")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(CameraCommand::state)))
                .then(Commands.literal("trace")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(CameraCommand::trace)));
    }

    private static int startPath(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        CoordinateType coordinateType = parseCoordinateType(StringArgumentType.getString(context, "type"));
        if (coordinateType == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return 0;
        }
        long durationMillis = LongArgumentType.getLong(context, "durationMillis");
        double x = DoubleArgumentType.getDouble(context, "x");
        double y = DoubleArgumentType.getDouble(context, "y");
        double z = DoubleArgumentType.getDouble(context, "z");
        float yaw = FloatArgumentType.getFloat(context, "yaw");
        float pitch = FloatArgumentType.getFloat(context, "pitch");
        float roll = FloatArgumentType.getFloat(context, "roll");
        boolean allowMove = BoolArgumentType.getBool(context, "allowMove");
        boolean allowRotate = BoolArgumentType.getBool(context, "allowRotate");

        Vec3 eye = player.getEyePosition();
        CameraPath start = new CameraPath(eye.x, eye.y, eye.z,
                player.getYRot(), player.getXRot(), 0.0f, 0L, CoordinateType.WORLD_SPACE);
        CameraPath target;
        try {
            target = new CameraPath(x, y, z, yaw, pitch, roll, durationMillis, coordinateType);
        } catch (IllegalArgumentException e) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return 0;
        }
        List<CameraPath> paths = List.of(start, target);
        CameraPathSession session = CameraViewStateManager.startCameraPath(player, paths);
        if (session == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return 0;
        }
        SendUtils.sendMessageToPlayer(player, new S2CMessageCameraPath(
                allowMove, allowRotate, paths, session.getId()));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] camera op=path player={} session={} type={} durationMillis={} pos=({},{},{}) yaw={} pitch={} roll={} allowMove={} allowRotate={}",
                player.getGameProfile().getName(), session.getId(), coordinateType, durationMillis,
                x, y, z, yaw, pitch, roll, allowMove, allowRotate);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.camera.path_started",
                player.getDisplayName(), session.getId(), durationMillis);
        return Command.SINGLE_SUCCESS;
    }

    private static int startRemote(CommandContext<CommandSourceStack> context, boolean allowMove, boolean allowRotate)
            throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        Entity entity = EntityArgument.getEntity(context, "entity");
        int durationTicks = IntegerArgumentType.getInteger(context, "durationTicks");
        boolean started = CameraViewStateManager.startRemoteCamera(
                player, entity.getId(), allowMove, allowRotate, durationTicks);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] camera op=remote player={} entity={} entityId={} durationTicks={} allowMove={} allowRotate={} started={}",
                player.getGameProfile().getName(), entity.getName().getString(), entity.getId(),
                durationTicks, allowMove, allowRotate, started);
        OverriderCommands.reply(context.getSource(),
                started ? "message.cgcmoverrider.camera.remote_started" : "message.cgcmoverrider.failed",
                player.getDisplayName(), entity.getId(), durationTicks);
        return started ? Command.SINGLE_SUCCESS : 0;
    }

    private static int stop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        boolean remoteStopped = CameraViewStateManager.stopRemoteCamera(player, true);
        CameraViewStateManager.clearCameraPath(player);
        SendUtils.sendMessageToPlayer(player, new S2CMessageCameraPath(true, true, List.of(), 0L));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] camera op=stop player={} remoteStopped={}",
                player.getGameProfile().getName(), remoteStopped);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.camera.stopped", player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    private static int state(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        CameraPathSession session = CameraViewStateManager.getCameraPathSession(player);
        RemoteCameraSession remote = CameraViewStateManager.getRemoteCameraSession(player);
        CameraView view = CameraViewStateManager.resolve(player);
        String pathSession = session == null ? "none" : String.valueOf(session.getId());
        String remoteEntity = remote == null ? "none" : String.valueOf(remote.entityId());
        String viewInfo = String.format("origin=(%.2f,%.2f,%.2f) dir=(%.2f,%.2f,%.2f)",
                view.origin().x, view.origin().y, view.origin().z,
                view.direction().x, view.direction().y, view.direction().z);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] camera op=state player={} pathSession={} remoteEntity={} view={}",
                player.getGameProfile().getName(), pathSession, remoteEntity, viewInfo);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.camera.state",
                player.getDisplayName(), pathSession, remoteEntity, viewInfo);
        return Command.SINGLE_SUCCESS;
    }

    private static int trace(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        CameraTraceResult result = CameraRaycastService.trace(player);
        String entityName = result.entity() == null ? "none" : result.entity().getName().getString();
        String blockPos = result.blockPos() == null ? "none" : result.blockPos().toShortString();
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] camera op=trace player={} type={} distance={} entity={} block={} location={}",
                player.getGameProfile().getName(), result.type(), result.distance(),
                entityName, blockPos, result.location());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.camera.trace",
                player.getDisplayName(), result.type(), result.distance(), entityName, blockPos);
        return Command.SINGLE_SUCCESS;
    }

    private static @Nullable CoordinateType parseCoordinateType(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return CoordinateType.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
