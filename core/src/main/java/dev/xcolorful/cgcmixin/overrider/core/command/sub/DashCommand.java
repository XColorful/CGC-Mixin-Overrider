package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashManager;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashMode;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashSpec;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 调试指令：/cgcmoverrider dash &lt;mode&gt; &lt;entity&gt; &lt;yaw&gt; &lt;pitch&gt; &lt;speed&gt; &lt;durationTicks&gt;
 * [cooldownTicks] [drag] [impactDamage] [selfImpactDamage]。
 * <p>
 * 通过服务端 {@link DashManager} 直接触发一次冲刺，便于在缺少 F14 技能动作时验证各模式、持续时间与冷却。
 * 伤害类型固定为 {@code minecraft:in_wall}（与上游 Dash 配置示例一致）。
 */
@NeedHumanReview
@PureAiGenerated
public final class DashCommand {

    private static final double DEFAULT_DRAG = 0.95;
    private static final String DEFAULT_DAMAGE_TYPE_ID = "minecraft:in_wall";

    private DashCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("dash")
                .then(Commands.literal("omni_directional")
                        .then(args(DashMode.OMNI_DIRECTIONAL)))
                .then(Commands.literal("ground_follow")
                        .then(args(DashMode.GROUND_FOLLOW)))
                .then(Commands.literal("blink")
                        .then(args(DashMode.BLINK)));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> args(DashMode mode) {
        ArgumentBuilder<CommandSourceStack, ?> builder = required("selfImpactDamage", FloatArgumentType.floatArg(0.0f), null, mode);
        builder = required("impactDamage", FloatArgumentType.floatArg(0.0f), builder, mode);
        builder = required("drag", DoubleArgumentType.doubleArg(0.0, 1.0), builder, mode);
        builder = required("cooldownTicks", IntegerArgumentType.integer(0), builder, mode);
        builder = required("durationTicks", IntegerArgumentType.integer(0), builder, mode);
        builder = required("speed", DoubleArgumentType.doubleArg(0.01), builder, mode);
        builder = required("pitch", FloatArgumentType.floatArg(), builder, mode);
        builder = required("yaw", FloatArgumentType.floatArg(), builder, mode);
        return required("entity", EntityArgument.entity(), builder, mode);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> required(String name, ArgumentType<?> type,
                                                                   ArgumentBuilder<CommandSourceStack, ?> child,
                                                                   DashMode mode) {
        var argument = Commands.argument(name, type);
        argument.executes(context -> execute(context, mode));
        if (child != null) {
            argument.then(child);
        }
        return argument;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int execute(CommandContext<CommandSourceStack> context, DashMode mode) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "entity");
        if (!(target instanceof LivingEntity living)) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.target_not_living");
            return 0;
        }
        float yaw = FloatArgumentType.getFloat(context, "yaw");
        float pitch = FloatArgumentType.getFloat(context, "pitch");
        double speed = DoubleArgumentType.getDouble(context, "speed");
        int durationTicks = IntegerArgumentType.getInteger(context, "durationTicks");
        int cooldownTicks = getOptionalInt(context, "cooldownTicks", 0);
        double drag = getOptionalDouble(context, "drag", DEFAULT_DRAG);
        float impactDamage = getOptionalFloat(context, "impactDamage", 0.0f);
        float selfImpactDamage = getOptionalFloat(context, "selfImpactDamage", 0.0f);

        Vec3 direction = DashManager.getDashDirection(mode, yaw, pitch);
        ResourceLocation damageType = CustomGun.getMcRegistry().createResourceLocation(DEFAULT_DAMAGE_TYPE_ID);
        boolean started = DashManager.startDash(living, new DashSpec(
                mode,
                direction,
                speed,
                drag,
                durationTicks,
                cooldownTicks,
                false,
                damageType,
                impactDamage,
                selfImpactDamage
        ));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] dash entity={} mode={} yaw={} pitch={} speed={} durationTicks={} cooldownTicks={} drag={} impactDamage={} selfImpactDamage={} started={}",
                living.getName().getString(), mode, yaw, pitch, speed, durationTicks, cooldownTicks, drag,
                impactDamage, selfImpactDamage, started);
        OverriderCommands.reply(context.getSource(),
                started ? "message.cgcmoverrider.dash.started" : "message.cgcmoverrider.dash.rejected",
                living.getDisplayName(), mode.name(), speed, durationTicks);
        return Command.SINGLE_SUCCESS;
    }

    private static int getOptionalInt(CommandContext<CommandSourceStack> context, String name, int defaultValue) {
        try {
            return IntegerArgumentType.getInteger(context, name);
        } catch (IllegalArgumentException ignored) {
            return defaultValue;
        }
    }

    private static double getOptionalDouble(CommandContext<CommandSourceStack> context, String name, double defaultValue) {
        try {
            return DoubleArgumentType.getDouble(context, name);
        } catch (IllegalArgumentException ignored) {
            return defaultValue;
        }
    }

    private static float getOptionalFloat(CommandContext<CommandSourceStack> context, String name, float defaultValue) {
        try {
            return FloatArgumentType.getFloat(context, name);
        } catch (IllegalArgumentException ignored) {
            return defaultValue;
        }
    }
}
