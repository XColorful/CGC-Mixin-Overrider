package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.blind.BlindManager;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 调试指令：/cgcmoverrider blind &lt;entity&gt; &lt;ticks&gt;，为指定生物设置致盲时长（0 清除）。
 */
@NeedHumanReview
@PureAiGenerated
public final class BlindCommand {

    private BlindCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("blind")
                .then(Commands.argument("entity", EntityArgument.entity())
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                                .executes(BlindCommand::apply)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int apply(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "entity");
        if (!(target instanceof LivingEntity living)) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.target_not_living");
            return 0;
        }
        int ticks = IntegerArgumentType.getInteger(context, "ticks");
        BlindManager.setBlindTime(living, ticks);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] blind entity={} ticks={}",
                living.getName().getString(), ticks);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.blind.applied",
                living.getDisplayName(), ticks);
        return Command.SINGLE_SUCCESS;
    }
}
