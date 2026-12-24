package dev.xcolorful.cgcmixin.overrider.client.command;

import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceEngine;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceFeed;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceResources;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * F21 客户端调试指令：{@code /cgcmoverrider_surface reload|stats|clear}。
 * <p>
 * 对应上游 {@code SurfaceCommand}（上游名 {@code /arcana_surfaces}）；注册由平台层在
 * 客户端指令事件中调用 {@link #register(CommandDispatcher)}，避免 core 依赖 Forge 事件。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：客户端调试指令 reload/stats/clear"})
public final class SurfaceCommand {

    private SurfaceCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cgcmoverrider_surface")
                .then(Commands.literal("reload").executes(context -> {
                    SurfaceResources.reload();
                    context.getSource().sendSuccess(
                            () -> Component.translatable("message.cgcmoverrider.surface.reloaded"), false);
                    return 1;
                }))
                .then(Commands.literal("stats").executes(context -> {
                    for (SurfaceFeed feed : SurfaceEngine.feeds()) {
                        context.getSource().sendSuccess(() -> statistics(feed), false);
                    }
                    return 1;
                }))
                .then(Commands.literal("clear").executes(context -> {
                    SurfaceEngine.leaveWorld();
                    context.getSource().sendSuccess(
                            () -> Component.translatable("message.cgcmoverrider.surface.cleared"), false);
                    return 1;
                })));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Component statistics(SurfaceFeed feed) {
        double averageMs = feed.updates() == 0 ? 0.0 : feed.renderNanos() / 1e6 / feed.updates();
        String summary = String.format(Locale.ROOT, "%s: %d updates, CPU submission avg %.2f ms",
                feed.id(), feed.updates(), averageMs);
        String text = feed.cameraFailure() == null
                ? summary : summary + "; camera unavailable: " + feed.cameraFailure();
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=stats {}", text);
        return Component.literal(text);
    }
}
