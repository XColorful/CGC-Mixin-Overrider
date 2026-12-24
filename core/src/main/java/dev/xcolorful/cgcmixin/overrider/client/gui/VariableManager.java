package dev.xcolorful.cgcmixin.overrider.client.gui;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.C2SMessageGetVariable;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * F24 客户端 HUD 变量缓存（对应上游 {@code VariableManager}）。
 * <p>
 * 解析 {@code %VarXxx%}、{@code %VarXxx$2%}（小数位数）与 {@code %VarXxx$2$(默认值)%}；
 * 缓存 5 秒过期后重新请求，获取中/未知时使用默认值或 {@code 获取中}/{@code 未知}。
 * 网络请求在客户端 tick 统一发送，避免渲染线程直接发包。
 */
@NeedHumanReview
@PureAiGenerated
public final class VariableManager {

    private static final Pattern VARIABLE_PATTERN =
            Pattern.compile("%(Var[a-zA-Z0-9_]+)(?:\\$([0-9]+))?(?:\\$\\((.*?)\\))?%");
    private static final long CACHE_TTL_MILLIS = 5000L;
    private static final String LOADING = "获取中";
    private static final String UNKNOWN = "未知";

    private record Entry(String value, long lastUpdated) {
    }

    private static final Map<String, Entry> CACHE = new ConcurrentHashMap<>();
    private static final Set<String> FETCHING = ConcurrentHashMap.newKeySet();
    private static final ConcurrentLinkedQueue<String> PENDING_REQUESTS = new ConcurrentLinkedQueue<>();

    private VariableManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void add(String variable, String value) {
        if (variable == null) {
            return;
        }
        FETCHING.remove(variable);
        CACHE.put(variable, new Entry(value == null ? "" : value, System.currentTimeMillis()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        CACHE.clear();
        FETCHING.clear();
        PENDING_REQUESTS.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void request(String variable) {
        if (variable != null && FETCHING.add(variable)) {
            PENDING_REQUESTS.offer(variable);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        if (PENDING_REQUESTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.getConnection() == null) {
            return;
        }
        String variable;
        while ((variable = PENDING_REQUESTS.poll()) != null) {
            SendUtils.sendMessageToServer(new C2SMessageGetVariable(variable));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String get(String variable) {
        if (variable == null) {
            return UNKNOWN;
        }
        Entry entry = CACHE.get(variable);
        if (entry == null) {
            request(variable);
            return LOADING;
        }
        long now = System.currentTimeMillis();
        if (now - entry.lastUpdated() > CACHE_TTL_MILLIS) {
            request(variable);
        }
        return entry.value();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void invalidate(@Nullable String variable) {
        if (variable == null) {
            return;
        }
        if (CACHE.containsKey(variable)) {
            request(variable);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void invalidateAll() {
        for (String variable : CACHE.keySet()) {
            request(variable);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String processString(@Nullable String input) {
        if (input == null || input.isEmpty() || !input.contains("%")) {
            return input;
        }
        Matcher matcher = VARIABLE_PATTERN.matcher(input);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            String variable = matcher.group(1);
            String decimalPlaces = matcher.group(2);
            String defaultValue = matcher.group(3);
            String replacement = replace(variable, decimalPlaces, defaultValue);
            matcher.appendReplacement(builder, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String replace(String variable, @Nullable String decimalPlaces, @Nullable String defaultValue) {
        String value = get(variable);
        if (LOADING.equals(value) || UNKNOWN.equals(value)) {
            return defaultValue == null || defaultValue.isEmpty() ? value : defaultValue;
        }
        if (decimalPlaces == null || decimalPlaces.isEmpty()) {
            return value;
        }
        try {
            double number = Double.parseDouble(value);
            return String.format(Locale.ROOT, "%." + decimalPlaces + "f", number);
        } catch (NumberFormatException ignored) {
            return value;
        } catch (IllegalArgumentException error) {
            return defaultValue == null || defaultValue.isEmpty() ? "错误" : defaultValue;
        }
    }
}
