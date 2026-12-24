package dev.xcolorful.cgcmixin.overrider.client.script;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.script.GunScriptApiCommon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;

/**
 * F11 枪械脚本 API 客户端实现（对应上游 {@code GunScriptAPIClient}）。
 * <p>
 * 客户端计分板 getter 目前读取原版同步的 {@code tacz_<name>} 整数目标；
 * {@code VarFloat_}/{@code VarString_} 客户端变量缓存依赖 F13，暂返回默认值。
 * 窗口尺寸与 GUI 缩放读取自 {@link Minecraft#getWindow()}。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunScriptApiClient {

    private static final String VAR_INT_PREFIX = "Var_";
    private static final String OBJECTIVE_PREFIX = "tacz_";

    private GunScriptApiClient() {
    }

    public static void init() {
        GunScriptApiCommon.setClientDelegate(new Delegate());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class Delegate implements GunScriptApiCommon.ClientDelegate {

        @Override
        public int getPlayerScoreInt(LivingEntity player, String name) {
            if (player != Minecraft.getInstance().player) {
                return 0;
            }
            Integer score = getClientScoreboardScore(name.startsWith(VAR_INT_PREFIX)
                    ? name.substring(VAR_INT_PREFIX.length()) : name);
            return score == null ? 0 : score;
        }

        @Override
        public float getPlayerScoreFloat(LivingEntity player, String name) {
            return getPlayerScoreInt(player, name);
        }

        @Override
        public String getPlayerScoreString(LivingEntity player, String name) {
            if (player != Minecraft.getInstance().player) {
                return "";
            }
            Integer score = getClientScoreboardScore(name.startsWith(VAR_INT_PREFIX)
                    ? name.substring(VAR_INT_PREFIX.length()) : name);
            return score == null ? "" : String.valueOf(score);
        }

        @Override
        public void refreshVariable(LivingEntity player, String variable) {
            // F13 客户端变量缓存刷新入口
        }

        @Override
        public void refreshAllVariable(LivingEntity player) {
            // F13 客户端变量缓存刷新入口
        }

        @Override
        public int getWindowWidth() {
            return Minecraft.getInstance().getWindow().getWidth();
        }

        @Override
        public int getWindowHeight() {
            return Minecraft.getInstance().getWindow().getHeight();
        }

        @Override
        public int getGuiScaledWidth() {
            return Minecraft.getInstance().getWindow().getGuiScaledWidth();
        }

        @Override
        public int getGuiScaledHeight() {
            return Minecraft.getInstance().getWindow().getGuiScaledHeight();
        }

        @Override
        public double getGuiScale() {
            return Minecraft.getInstance().getWindow().getGuiScale();
        }

        private static Integer getClientScoreboardScore(String name) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return null;
            }
            Scoreboard scoreboard = level.getScoreboard();
            Objective objective = scoreboard.getObjective(OBJECTIVE_PREFIX + name);
            if (objective == null) {
                objective = scoreboard.getObjective(name);
            }
            if (objective == null) {
                return null;
            }
            Score score = scoreboard.getOrCreatePlayerScore(Minecraft.getInstance().player.getScoreboardName(), objective);
            return score.getScore();
        }
    }
}
