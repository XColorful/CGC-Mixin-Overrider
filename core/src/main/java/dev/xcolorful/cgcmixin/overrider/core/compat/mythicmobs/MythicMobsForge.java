package dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * MythicMobs 5.x 技能调用桥接（对应上游 MythicMobsForge）。
 * 反射实现位于平台侧 {@link IMythicMobsBackend}，core 只保留门面。
 */
@NeedHumanReview
@PureAiGenerated
public final class MythicMobsForge {

    private static volatile IMythicMobsBackend backend;

    private MythicMobsForge() {
    }

    public static void setBackend(@Nullable IMythicMobsBackend newBackend) {
        backend = newBackend;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsable() {
        IMythicMobsBackend current = backend;
        return current != null && current.isUsable();
    }

    /**
     * 通过 MythicMobs API 触发指定技能；触发成功返回 true，插件不可用、技能不存在或调用失败返回 false。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean callSkill(@Nullable String skillName, @Nullable Entity caster, @Nullable Entity trigger,
                                    @Nullable Map<String, String> parameters) {
        IMythicMobsBackend current = backend;
        if (current == null || skillName == null || skillName.isEmpty() || caster == null || trigger == null) {
            return false;
        }
        return current.callSkill(skillName, caster, trigger, parameters);
    }
}
