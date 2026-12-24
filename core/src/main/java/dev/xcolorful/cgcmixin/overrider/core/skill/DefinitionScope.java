package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 技能/条件/动作定义加载作用域（对应上游 {@code DefinitionScope}），用于解析链式定义引用与去重作用域。
 */
@NeedHumanReview
@PureAiGenerated
public final class DefinitionScope {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private DefinitionScope() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getCurrent() {
        return CURRENT.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setCurrent(@Nullable String scope) {
        if (scope == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(scope);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T with(String scope, Supplier<T> block) {
        String previous = CURRENT.get();
        CURRENT.set(scope);
        try {
            return block.get();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void with(String scope, Runnable block) {
        with(scope, () -> {
            block.run();
            return null;
        });
    }
}
