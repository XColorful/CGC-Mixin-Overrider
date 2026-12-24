package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataStorage;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataType;
import dev.xcolorful.cgcmixin.overrider.core.storage.ScoreData;
import dev.xcolorful.cgcmixin.overrider.core.util.OverriderVersion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 调试导出指令：将当前信号与计分板数据写入服务端工作目录的 cgcmoverrider_dump.txt。
 * <p>
 * 上游 dump 导出技能触发器/内置变量/可修改变量目录（F12/F13），这些定义尚未实现；
 * 当前导出 F30 已实现的数据存储与信号状态，后续技能系统接入后再补充定义目录。
 */
@NeedHumanReview
@PureAiGenerated
public final class DumpCommand {

    private static final String DUMP_FILE = "cgcmoverrider_dump.txt";

    private DumpCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("dump").executes(DumpCommand::execute);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int execute(CommandContext<CommandSourceStack> context) {
        Path file = Path.of(DUMP_FILE);
        try {
            Files.writeString(file, buildDump(context.getSource().getServer()), StandardCharsets.UTF_8);
            String absolutePath = file.toAbsolutePath().toString();
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] dump written to {}", absolutePath);
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.dump.written", absolutePath);
            return Command.SINGLE_SUCCESS;
        } catch (IOException e) {
            CgcmOverrider.LOGGER.error("Failed to write Overrider dump", e);
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.failed");
            return 0;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String buildDump(MinecraftServer server) {
        StringBuilder sb = new StringBuilder();
        sb.append("CGC Mixin Overrider dump").append('\n');
        sb.append("version=").append(OverriderVersion.getDisplayVersion()).append('\n');
        sb.append("signals:\n");
        Map<String, Integer> signals = SignalManager.snapshotSignalLife();
        if (signals.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            signals.forEach((name, remaining) -> sb.append("  ")
                    .append(name)
                    .append(" remainingTicks=")
                    .append(remaining)
                    .append('\n'));
        }
        DataStorage storage = DataStorage.get(server);
        appendCategory(sb, "floatScores", storage, DataType.FLOAT);
        appendCategory(sb, "stringScores", storage, DataType.STRING);
        appendCategory(sb, "compoundTagScores", storage, DataType.COMPOUND_TAG);
        return sb.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T, S extends ScoreData<T>> void appendCategory(StringBuilder sb, String label,
                                                                   DataStorage storage, DataType<T, S> type) {
        Map<String, S> category = storage.getCategory(type);
        sb.append(label).append(": ").append(category.size()).append('\n');
        for (S score : category.values()) {
            sb.append("  - ").append(score.getName())
                    .append(" entries=").append(score.size())
                    .append(" data=").append(score.save().getCompound("data"))
                    .append('\n');
        }
    }
}
