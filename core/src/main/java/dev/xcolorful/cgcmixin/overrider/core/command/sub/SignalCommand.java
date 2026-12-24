package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import dev.xcolorful.customgun.core.api.minecraft.command.CommandArgument;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

@NeedHumanReview
@PureAiGenerated
public final class SignalCommand {

    private SignalCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("signal")
                .then(Commands.argument("name", CommandArgument._string())
                        .then(Commands.argument("duration", CommandArgument._int())
                                .executes(context -> {
                                    String name = CommandArgument.getString(context, "name");
                                    int duration = CommandArgument.getInteger(context, "duration");
                                    SignalManager.dispatchSignal(name, duration);
                                    OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
                                    return Command.SINGLE_SUCCESS;
                                })));
    }
}
