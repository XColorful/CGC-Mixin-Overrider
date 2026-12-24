package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import dev.xcolorful.customgun.core.api.minecraft.command.CommandArgument;
import com.mojang.brigadier.Command;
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
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageCameraPath;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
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
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("type", CommandArgument._word())
                                        .then(Commands.argument("durationMillis", CommandArgument._long(1L))
                                                .then(Commands.argument("x", CommandArgument._double())
                                                        .then(Commands.argument("y", CommandArgument._double())
                                                                .then(Commands.argument("z", CommandArgument._double())
                                                                        .then(Commands.argument("yaw", CommandArgument._float())
                                                                                .then(Commands.argument("pitch", CommandArgument._float())
                                                                                        .then(Commands.argument("roll", CommandArgument._float())
                                                                                                .then(Commands.argument("allowMove", CommandArgument._bool())
                                                                                                        .then(Commands.argument("allowRotate", CommandArgument._bool())
                                                                                                                .executes(CameraCommand::startPath)))))))))))))
                .then(Commands.literal("remote")
                        .then(Commands.argument("player", CommandArgument._player())
                                .then(Commands.argument("entity", CommandArgument._entity())
                                        .then(Commands.argument("durationTicks", CommandArgument._int(0))
                                                .executes(ctx -> startRemote(ctx, false, false))
                                                .then(Commands.argument("allowMove", CommandArgument._bool())
                                                        .executes(ctx -> startRemote(ctx,
                                                                CommandArgument.getBool(ctx, "allowMove"), false))
                                                        .then(Commands.argument("allowRotate", CommandArgument._bool())
                                                                .executes(ctx -> startRemote(ctx,
                                                                        CommandArgument.getBool(ctx, "allowMove"),
                                                                        CommandArgument.getBool(ctx, "allowRotate")))))))))
                .then(Commands.literal("stop")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(CameraCommand::stop)))
                .then(Commands.literal("state")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(CameraCommand::state)))
                .then(Commands.literal("trace")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(CameraCommand::trace)));
    }

    private static int startPath(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        CoordinateType coordinateType = parseCoordinateType(CommandArgument.getString(context, "type"));
        if (coordinateType == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return 0;
        }
        long durationMillis = CommandArgument.getLong(context, "durationMillis");
        double x = CommandArgument.getDouble(context, "x");
        double y = CommandArgument.getDouble(context, "y");
        double z = CommandArgument.getDouble(context, "z");
        float yaw = CommandArgument.getFloat(context, "yaw");
        float pitch = CommandArgument.getFloat(context, "pitch");
        float roll = CommandArgument.getFloat(context, "roll");
        boolean allowMove = CommandArgument.getBool(context, "allowMove");
        boolean allowRotate = CommandArgument.getBool(context, "allowRotate");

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
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        Entity entity = CommandArgument.getEntity(context, "entity");
        int durationTicks = CommandArgument.getInteger(context, "durationTicks");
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
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        boolean remoteStopped = CameraViewStateManager.stopRemoteCamera(player, true);
        CameraViewStateManager.clearCameraPath(player);
        SendUtils.sendMessageToPlayer(player, new S2CMessageCameraPath(true, true, List.of(), 0L));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] camera op=stop player={} remoteStopped={}",
                player.getGameProfile().getName(), remoteStopped);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.camera.stopped", player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    private static int state(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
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
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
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
