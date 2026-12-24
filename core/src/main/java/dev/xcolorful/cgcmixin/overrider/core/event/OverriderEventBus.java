package dev.xcolorful.cgcmixin.overrider.core.event;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Overrider 自定义事件总线，按事件具体类型分发，供后续技能系统（F12/F14）订阅护盾触发等事件。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderEventBus {

    private static final ConcurrentHashMap<Class<?>, CopyOnWriteArrayList<Consumer<?>>> LISTENERS = new ConcurrentHashMap<>();

    private OverriderEventBus() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> void subscribe(Class<T> eventClass, Consumer<T> listener) {
        LISTENERS.computeIfAbsent(eventClass, key -> new CopyOnWriteArrayList<>()).add(listener);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> void unsubscribe(Class<T> eventClass, Consumer<T> listener) {
        CopyOnWriteArrayList<Consumer<?>> listeners = LISTENERS.get(eventClass);
        if (listeners != null) {
            listeners.remove(listener);
            if (listeners.isEmpty()) {
                LISTENERS.remove(eventClass, listeners);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static <T> T post(T event) {
        CopyOnWriteArrayList<Consumer<?>> listeners = LISTENERS.get(event.getClass());
        if (listeners != null) {
            for (Consumer<?> listener : listeners) {
                ((Consumer<T>) listener).accept(event);
            }
        }
        return event;
    }
}
