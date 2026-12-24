package dev.xcolorful.cgcmixin.overrider.core.skill.reload;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 技能重载协调器（对应上游 {@code SkillReloadCoordinator}）：合并资源包重载请求，
 * 由服务端 tick 驱动实际事务重载，避免在资源重载回调线程内直接修改技能集合。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillReloadCoordinator {

    private static boolean serverStarted = false;
    private static long resourceGeneration = 0L;
    private static long loadedResourceGeneration = -1L;
    private static boolean reloadScheduled = false;

    private SkillReloadCoordinator() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void requestResourceReload() {
        resourceGeneration++;
        if (!serverStarted || reloadScheduled) {
            return;
        }
        reloadScheduled = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillReloadResult onServerStarted() {
        long generation;
        synchronized (SkillReloadCoordinator.class) {
            serverStarted = true;
            generation = resourceGeneration;
        }
        SkillReloadResult result = PlainSkillDefinitionManager.reloadNow();
        synchronized (SkillReloadCoordinator.class) {
            loadedResourceGeneration = generation;
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillReloadResult reloadNow() {
        long generation;
        synchronized (SkillReloadCoordinator.class) {
            generation = resourceGeneration;
        }
        SkillReloadResult result = PlainSkillDefinitionManager.reloadNow();
        synchronized (SkillReloadCoordinator.class) {
            loadedResourceGeneration = generation;
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        boolean run;
        long generation;
        synchronized (SkillReloadCoordinator.class) {
            run = serverStarted && reloadScheduled && resourceGeneration != loadedResourceGeneration;
            reloadScheduled = false;
            generation = resourceGeneration;
        }
        if (!run) {
            return;
        }
        SkillReloadResult result = PlainSkillDefinitionManager.reloadNow();
        synchronized (SkillReloadCoordinator.class) {
            loadedResourceGeneration = generation;
            if (serverStarted && resourceGeneration != loadedResourceGeneration) {
                reloadScheduled = true;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void onServerStopping() {
        serverStarted = false;
        reloadScheduled = false;
        loadedResourceGeneration = -1L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized boolean isReloadScheduled() {
        return reloadScheduled;
    }
}
