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
import dev.xcolorful.cgcmixin.overrider.core.hook.HookManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

/**
 * 调试指令：/cgcmoverrider hook release &lt;player&gt;，释放指定玩家发出的全部钩爪连接。
 */
@NeedHumanReview
@PureAiGenerated
public final class HookCommand {

    private HookCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("hook")
                .then(Commands.literal("release")
                        .then(Commands.argument("player", CommandArgument._player())
                                .executes(HookCommand::release)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int release(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = CommandArgument.getPlayer(context, "player");
        int count = HookManager.release(player);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] hook release player={} count={}",
                player.getGameProfile().getName(), count);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.hook.released",
                player.getDisplayName(), count);
        return Command.SINGLE_SUCCESS;
    }
}
