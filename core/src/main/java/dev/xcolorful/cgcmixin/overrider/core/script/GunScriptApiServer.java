package dev.xcolorful.cgcmixin.overrider.core.script;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.Actions;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataStorage;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataType;
import dev.xcolorful.cgcmixin.overrider.core.storage.FloatScoreData;
import dev.xcolorful.cgcmixin.overrider.core.storage.StringScoreData;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.jetbrains.annotations.Nullable;

/**
 * F11 枪械脚本 API 服务端实现（对应上游 {@code GunScriptAPIServer}）。
 * <p>
 * 计分板变量：
 * <ul>
 *     <li>{@code Var_<name>} 读写原版计分板目标 {@code tacz_<name>}</li>
 *     <li>{@code VarFloat_<name>} 读写 F30 {@link DataStorage} 的 FLOAT 分类</li>
 *     <li>{@code VarString_<name>} 读写 F30 {@link DataStorage} 的 STRING 分类</li>
 * </ul>
 * 表达式求值已接入 F13 {@link ExpressionHelper}；{@code storeLockingTarget} 接入 F09 脚本锁定目标存储；
 * {@code modify} 由 F12/F14 动作参数入口实现。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunScriptApiServer {

    private static final String VAR_INT_PREFIX = "Var_";
    private static final String VAR_FLOAT_PREFIX = "VarFloat_";
    private static final String VAR_STRING_PREFIX = "VarString_";
    private static final String OBJECTIVE_PREFIX = "tacz_";

    private GunScriptApiServer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        GunScriptApiCommon.setServerDelegate(new Delegate());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class Delegate implements GunScriptApiCommon.ServerDelegate {

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getPlayerScoreInt(LivingEntity player, String name) {
            if (!(player instanceof ServerPlayer)) {
                return 0;
            }
            if (name.startsWith(VAR_FLOAT_PREFIX)) {
                Float value = getStoredFloat(player, name.substring(VAR_FLOAT_PREFIX.length()));
                return value == null ? 0 : value.intValue();
            }
            if (name.startsWith(VAR_STRING_PREFIX)) {
                String value = getStoredString(player, name.substring(VAR_STRING_PREFIX.length()));
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
            Integer scoreboard = getScoreboardScore(player, stripVarPrefix(name));
            if (scoreboard != null) {
                return scoreboard;
            }
            Float stored = getStoredFloat(player, name);
            return stored == null ? 0 : stored.intValue();
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public float getPlayerScoreFloat(LivingEntity player, String name) {
            if (!(player instanceof ServerPlayer)) {
                return 0.0f;
            }
            if (name.startsWith(VAR_INT_PREFIX)) {
                Integer score = getScoreboardScore(player, name.substring(VAR_INT_PREFIX.length()));
                return score == null ? 0.0f : score.floatValue();
            }
            Float stored = getStoredFloat(player, stripVarPrefix(name, VAR_FLOAT_PREFIX));
            if (stored != null) {
                return stored;
            }
            try {
                return Float.parseFloat(getPlayerScoreString(player, name));
            } catch (NumberFormatException ignored) {
                return 0.0f;
            }
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public String getPlayerScoreString(LivingEntity player, String name) {
            if (!(player instanceof ServerPlayer)) {
                return "";
            }
            if (name.startsWith(VAR_STRING_PREFIX)) {
                return getStoredString(player, name.substring(VAR_STRING_PREFIX.length()));
            }
            if (name.startsWith(VAR_FLOAT_PREFIX)) {
                Float value = getStoredFloat(player, name.substring(VAR_FLOAT_PREFIX.length()));
                return value == null ? "" : String.valueOf(value);
            }
            if (name.startsWith(VAR_INT_PREFIX)) {
                Integer score = getScoreboardScore(player, name.substring(VAR_INT_PREFIX.length()));
                return score == null ? "" : String.valueOf(score);
            }
            String stored = getStoredString(player, name);
            if (!stored.isEmpty()) {
                return stored;
            }
            Float storedFloat = getStoredFloat(player, name);
            if (storedFloat != null) {
                return String.valueOf(storedFloat);
            }
            Integer score = getScoreboardScore(player, name);
            return score == null ? "" : String.valueOf(score);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean setPlayerScoreInt(LivingEntity player, String name, int value) {
            if (!(player instanceof ServerPlayer serverPlayer) || !name.startsWith(VAR_INT_PREFIX)) {
                return false;
            }
            MinecraftServer server = CustomGun.getMinecraftServer();
            if (server == null) {
                return false;
            }
            Scoreboard scoreboard = server.getScoreboard();
            String objectiveName = OBJECTIVE_PREFIX + name.substring(VAR_INT_PREFIX.length());
            Objective objective = scoreboard.getObjective(objectiveName);
            if (objective == null) {
                objective = scoreboard.addObjective(objectiveName, ObjectiveCriteria.DUMMY,
                        Component.literal(objectiveName), ObjectiveCriteria.DUMMY.getDefaultRenderType());
            }
            if (objective == null) {
                return false;
            }
            Score score = scoreboard.getOrCreatePlayerScore(serverPlayer.getScoreboardName(), objective);
            score.setScore(value);
            return true;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean setPlayerScoreFloat(LivingEntity player, String name, float value) {
            if (!(player instanceof ServerPlayer serverPlayer) || !name.startsWith(VAR_FLOAT_PREFIX)) {
                return false;
            }
            try {
                FloatScoreData score = DataStorage.get().getOrCreateScore(DataType.FLOAT,
                        name.substring(VAR_FLOAT_PREFIX.length()));
                if (score == null) {
                    return false;
                }
                score.setValue(serverPlayer, value);
                return true;
            } catch (IllegalStateException serverUnavailable) {
                return false;
            }
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean setPlayerScoreString(LivingEntity player, String name, String value) {
            if (!(player instanceof ServerPlayer serverPlayer) || !name.startsWith(VAR_STRING_PREFIX)) {
                return false;
            }
            try {
                StringScoreData score = DataStorage.get().getOrCreateScore(DataType.STRING,
                        name.substring(VAR_STRING_PREFIX.length()));
                if (score == null) {
                    return false;
                }
                score.setValue(serverPlayer, value);
                return true;
            } catch (IllegalStateException serverUnavailable) {
                return false;
            }
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean dispatchSignal(LivingEntity player, String signal, int duration) {
            if (!(player instanceof ServerPlayer)) {
                return false;
            }
            SignalManager.dispatchSignal(signal, duration);
            return true;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public @Nullable String parseExpression(LivingEntity player, String expression) {
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return null;
            }
            try {
                SkillContext context = new SkillContext(serverPlayer);
                return ExpressionHelper.evaluate(expression, context, serverPlayer, serverPlayer, java.util.Map.of()).asString();
            } catch (RuntimeException exception) {
                CustomGun.LOGGER.warn("[cgcmoverrider] Failed to evaluate script expression '{}' for {}", expression,
                        serverPlayer.getGameProfile().getName(), exception);
                return "";
            }
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void modify(LivingEntity player, String name, String action, String expression) {
            if (!(player instanceof ServerPlayer serverPlayer) || !"set".equalsIgnoreCase(action)) {
                return;
            }
            try {
                double value = ExpressionHelper.evaluate(expression, new SkillContext(serverPlayer),
                        serverPlayer, serverPlayer, java.util.Map.of()).asDouble();
                Actions.applyModifyParameter(serverPlayer, name, value, null);
            } catch (RuntimeException exception) {
                CustomGun.LOGGER.warn("[cgcmoverrider] Failed to apply script modify '{}' ({})", name, expression, exception);
            }
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void storeLockingTarget(LivingEntity player) {
            if (player instanceof ServerPlayer serverPlayer) {
                MissileManager.storeScriptLockingTarget(serverPlayer, MissileManager.getLockingTarget(serverPlayer));
            }
        }

        private static @Nullable Integer getScoreboardScore(LivingEntity player, String name) {
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return null;
            }
            MinecraftServer server = CustomGun.getMinecraftServer();
            if (server == null) {
                return null;
            }
            Objective objective = server.getScoreboard().getObjective(OBJECTIVE_PREFIX + name);
            if (objective == null && !name.startsWith(OBJECTIVE_PREFIX)) {
                objective = server.getScoreboard().getObjective(name);
            }
            if (objective == null) {
                return null;
            }
            Score score = server.getScoreboard().getOrCreatePlayerScore(serverPlayer.getScoreboardName(), objective);
            return score.getScore();
        }

        private static @Nullable Float getStoredFloat(LivingEntity player, String name) {
            try {
                FloatScoreData score = DataStorage.get().getScore(DataType.FLOAT, name);
                return score == null ? null : score.getValue(player);
            } catch (IllegalStateException serverUnavailable) {
                return null;
            }
        }

        private static String getStoredString(LivingEntity player, String name) {
            try {
                StringScoreData score = DataStorage.get().getScore(DataType.STRING, name);
                return score == null ? "" : score.getValue(player);
            } catch (IllegalStateException serverUnavailable) {
                return "";
            }
        }

        private static String stripVarPrefix(String name) {
            return stripVarPrefix(name, VAR_INT_PREFIX);
        }

        private static String stripVarPrefix(String name, String prefix) {
            return name.startsWith(prefix) ? name.substring(prefix.length()) : name;
        }
    }
}
