package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.FlightProfileType;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.MissileData;
import dev.xcolorful.cgcmixin.overrider.core.missile.LockingTargetResolver;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileJammingRules;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * F09 调试指令：/cgcmoverrider missile info|lock|clear|camera|unbind|enforcing|profile|skilltarget|skillpos。
 * 用于检查导弹配置、锁定目标、干扰规则，以及设置测试用 NBT/技能锁定目标。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileCommand {

    private MissileCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("missile")
                .then(Commands.literal("info").executes(MissileCommand::info))
                .then(Commands.literal("lock").executes(MissileCommand::lock))
                .then(Commands.literal("clear").executes(MissileCommand::clear))
                .then(Commands.literal("camera").executes(MissileCommand::camera))
                .then(Commands.literal("unbind").executes(MissileCommand::unbind))
                .then(Commands.literal("enforcing")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(MissileCommand::enforcing)))
                .then(Commands.literal("profile")
                        .then(Commands.argument("index", IntegerArgumentType.integer(-1, 3))
                                .executes(MissileCommand::profile)))
                .then(Commands.literal("skilltarget")
                        .then(Commands.literal("clear").executes(MissileCommand::clearSkillTarget))
                        .then(Commands.argument("entity", EntityArgument.entity())
                                .executes(MissileCommand::skillTarget)))
                .then(Commands.literal("skillpos")
                        .then(Commands.literal("clear").executes(MissileCommand::clearSkillPos))
                        .then(Commands.argument("x", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("y", DoubleArgumentType.doubleArg())
                                        .then(Commands.argument("z", DoubleArgumentType.doubleArg())
                                                .executes(MissileCommand::skillPos)))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack mainHand = player.getMainHandItem();
        BulletExtraHolder extras = MissileManager.getGunBulletExtras(mainHand);
        String info;
        if (extras == null || !extras.missileData().isMissile()) {
            info = "mainHandMissile=false";
        } else {
            MissileData data = extras.missileData();
            info = String.format(
                    "missile=true guidance=%s simpleLocking=%s mustLocking=%s lockingTime=%d maxSpeed=%.2f thrust=%.2f fuel=%d delay=%d profile=%s jammableAngle=%d maxJammingDistance=%.1f jammingRules=%d",
                    data.guidanceType(), data.isSimpleLocking(), data.mustLocking(), data.lockingTime(),
                    data.maxSpeedPerTick(), data.thrustPerTick(), data.fuel(), data.guidanceDelay(),
                    data.flightProfileType(), data.jammableAngle(), data.maxJammableDistance(),
                    MissileJammingRules.getGlobalRules().size());
        }
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile info player={} {} extrasNbt={}",
                player.getGameProfile().getName(), info,
                String.format("enforcingSimpleLocking=%s flightProfile=%s",
                        GunExtrasNbt.getEnforcingSimpleLocking(mainHand),
                        GunExtrasNbt.getMissileFlightProfileType(mainHand)));
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.info", info);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int lock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Entity raw = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.RAW, false);
        Entity simple = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.SIMPLE, false);
        Entity effective = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.EFFECTIVE, false);
        Entity skill = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.SKILL, false);
        String info = String.format("raw=%s simple=%s effective=%s skill=%s lockingTime=%d",
                describeEntity(raw), describeEntity(simple), describeEntity(effective),
                describeEntity(skill), MissileManager.getLockingTime(player));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile lock player={} {}",
                player.getGameProfile().getName(), info);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.lock", info);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        MissileManager.clearLocking(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile clear player={}",
                player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.cleared",
                player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int camera(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String camera = MissileManager.describeCamera(player);
        String info = camera == null ? "none" : camera;
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile camera player={} camera={}",
                player.getGameProfile().getName(), info);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.camera", info);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int unbind(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        MissileManager.unbindCamera(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile unbind player={}",
                player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.unbound",
                player.getDisplayName());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int enforcing(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean value = BoolArgumentType.getBool(context, "value");
        GunExtrasNbt.setEnforcingSimpleLocking(player.getMainHandItem(), value);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile enforcing player={} value={}",
                player.getGameProfile().getName(), value);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.enforcing",
                value);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int profile(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int index = IntegerArgumentType.getInteger(context, "index");
        GunExtrasNbt.setMissileFlightProfileType(player.getMainHandItem(), index);
        String name = index >= 0 && index < FlightProfileType.values().length
                ? FlightProfileType.values()[index].name() : "none";
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile profile player={} index={} name={}",
                player.getGameProfile().getName(), index, name);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.profile",
                index, name);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int skillTarget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Entity entity = EntityArgument.getEntity(context, "entity");
        MissileManager.setSkillLockingTarget(player, entity);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile skilltarget player={} entity={} entityId={}",
                player.getGameProfile().getName(), entity.getName().getString(), entity.getId());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.skill_target",
                entity.getName(), entity.getId());
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clearSkillTarget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        MissileManager.setSkillLockingTarget(player, null);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile skilltarget clear player={}",
                player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.skill_cleared");
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int skillPos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Vec3 pos = new Vec3(DoubleArgumentType.getDouble(context, "x"),
                DoubleArgumentType.getDouble(context, "y"),
                DoubleArgumentType.getDouble(context, "z"));
        MissileManager.setSkillLockingPosition(player, pos);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile skillpos player={} pos=({},{},{})",
                player.getGameProfile().getName(), pos.x, pos.y, pos.z);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.skill_pos",
                pos.x, pos.y, pos.z);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clearSkillPos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        MissileManager.setSkillLockingPosition(player, null);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] missile skillpos clear player={}",
                player.getGameProfile().getName());
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.missile.skill_cleared");
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String describeEntity(Entity entity) {
        return entity == null ? "none" : entity.getName().getString() + "#" + entity.getId();
    }
}
