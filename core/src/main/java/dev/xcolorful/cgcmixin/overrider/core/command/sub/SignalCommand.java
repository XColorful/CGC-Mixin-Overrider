package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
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
                .then(Commands.argument("name", StringArgumentType.string())
                        .then(Commands.argument("duration", IntegerArgumentType.integer())
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    int duration = IntegerArgumentType.getInteger(context, "duration");
                                    SignalManager.dispatchSignal(name, duration);
                                    OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.succeeded");
                                    return Command.SINGLE_SUCCESS;
                                })));
    }
}
