package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

/**
 * 技能延时/周期任务调度器（对应上游 {@code schedule}/{@code ScheduledTask}）。
 * <p>
 * 不依赖平台调度器，由服务端 tick 事件推动；任务到期时执行回调，回调可重设 {@link Task#time}
 * 以重复执行。玩家登出或技能被取消时由 {@link SkillManager} 清理/提前执行。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillScheduler {

    private static final List<Task> TASKS = new ArrayList<>();

    private SkillScheduler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Task {
        private final Skill skill;
        private final @Nullable ServerPlayer player;
        private int time;
        private boolean cancelled;
        private final Runnable action;
        private final @Nullable Consumer<Task> tickAction;

        Task(Skill skill, @Nullable ServerPlayer player, int time, Runnable action, @Nullable Consumer<Task> tickAction) {
            this.skill = skill;
            this.player = player;
            this.time = Math.max(0, time);
            this.action = action;
            this.tickAction = tickAction;
        }

        @NeedHumanReview
        @PureAiGenerated
        public Skill getSkill() {
            return this.skill;
        }

        @NeedHumanReview
        @PureAiGenerated
        public @Nullable ServerPlayer getPlayer() {
            return this.player;
        }

        @NeedHumanReview
        @PureAiGenerated
        public int getTime() {
            return this.time;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void setTime(int time) {
            this.time = Math.max(0, time);
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean isCancelled() {
            return this.cancelled;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void cancel() {
            this.cancelled = true;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void runNow() {
            this.action.run();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Task schedule(Skill skill, @Nullable ServerPlayer player, int delay, Runnable action) {
        return schedule(skill, player, delay, action, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Task schedule(Skill skill, @Nullable ServerPlayer player, int delay, Runnable action,
                                @Nullable Consumer<Task> tickAction) {
        Task task = new Task(skill, player, delay, action, tickAction);
        TASKS.add(task);
        return task;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        List<Task> snapshot = new ArrayList<>(TASKS);
        for (Task task : snapshot) {
            if (task.cancelled || !task.skill.isActive()) {
                TASKS.remove(task);
                continue;
            }
            if (task.player != null && (!task.player.isAlive() || task.player.isRemoved())) {
                task.cancel();
                TASKS.remove(task);
                continue;
            }
            if (task.tickAction != null) {
                try {
                    task.tickAction.accept(task);
                } catch (RuntimeException exception) {
                    task.skill.reportExecutionError(exception);
                    task.cancel();
                }
            }
            if (task.cancelled) {
                TASKS.remove(task);
                continue;
            }
            if (task.time > 0) {
                task.time--;
                continue;
            }
            TASKS.remove(task);
            try {
                task.action.run();
            } catch (RuntimeException exception) {
                task.skill.reportExecutionError(exception);
            }
        }
        Iterator<Task> iterator = TASKS.iterator();
        while (iterator.hasNext()) {
            Task task = iterator.next();
            if (task.cancelled || !task.skill.isActive()) {
                iterator.remove();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void cancelForSkill(String skillName) {
        for (Task task : TASKS) {
            if (task.skill.getConfig().getName().equals(skillName)) {
                task.cancel();
            }
        }
        TASKS.removeIf(task -> task.cancelled);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void cancelForPlayer(ServerPlayer player, @Nullable String skillName, boolean runRemaining) {
        List<Task> snapshot = new ArrayList<>(TASKS);
        for (Task task : snapshot) {
            if (task.cancelled || task.player != player) {
                continue;
            }
            if (skillName != null && !task.skill.getConfig().getName().equals(skillName)) {
                continue;
            }
            task.cancel();
            TASKS.remove(task);
            if (runRemaining) {
                try {
                    task.action.run();
                } catch (RuntimeException exception) {
                    task.skill.reportExecutionError(exception);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        TASKS.forEach(Task::cancel);
        TASKS.clear();
    }
}
