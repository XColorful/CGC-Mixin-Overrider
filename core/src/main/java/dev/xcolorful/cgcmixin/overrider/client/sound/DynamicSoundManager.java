package dev.xcolorful.cgcmixin.overrider.client.sound;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.sound.ResourceSoundInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F25 分组动态音效管理（对应上游 {@code DynamicSoundManager}）。
 * <p>
 * 每组最多保留 {@value #MAX_ACTIVE_PER_GROUP} 个活跃实例，超出时停止最旧实例；
 * 每 {@value #CLEANUP_INTERVAL_TICKS} tick 清理已结束实例，离开世界时停止全部实例。
 */
@NeedHumanReview
@PureAiGenerated
public final class DynamicSoundManager {

    private static final int CLEANUP_INTERVAL_TICKS = 5;
    private static final int MAX_ACTIVE_PER_GROUP = 8;
    private static final String DEFAULT_GROUP = "default";

    private static final Map<String, ArrayDeque<DynamicSoundInstance>> ACTIVE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Boolean> RESOURCE_EXISTS_CACHE = new ConcurrentHashMap<>();
    private static final Set<ResourceLocation> MISSING_SOUND_WARNED = ConcurrentHashMap.newKeySet();
    private static int tickCount = 0;

    private DynamicSoundManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void play(String group, DynamicSoundInstance instance) {
        Minecraft minecraft = Minecraft.getInstance();
        if (instance == null || !hasSoundResource(minecraft, instance.getSoundName())) {
            return;
        }
        String key = normalizeGroup(group);
        ArrayDeque<DynamicSoundInstance> sounds = ACTIVE.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (sounds) {
            cleanupInactive(minecraft, sounds);
            limitGroupSize(sounds);
            minecraft.getSoundManager().play(instance);
            sounds.addLast(instance);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stop(String group) {
        String key = normalizeGroup(group);
        ArrayDeque<DynamicSoundInstance> sounds = ACTIVE.remove(key);
        if (sounds == null) {
            return;
        }
        synchronized (sounds) {
            for (DynamicSoundInstance sound : sounds) {
                sound.setStop();
            }
            sounds.clear();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stopAll() {
        for (String group : ACTIVE.keySet().toArray(new String[0])) {
            stop(group);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        tickCount++;
        if (tickCount < CLEANUP_INTERVAL_TICKS) {
            return;
        }
        tickCount = 0;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            stopAll();
            return;
        }
        for (Map.Entry<String, ArrayDeque<DynamicSoundInstance>> entry : ACTIVE.entrySet()) {
            ArrayDeque<DynamicSoundInstance> sounds = entry.getValue();
            synchronized (sounds) {
                cleanupInactive(minecraft, sounds);
                if (sounds.isEmpty()) {
                    ACTIVE.remove(entry.getKey(), sounds);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearSoundResourceCache() {
        RESOURCE_EXISTS_CACHE.clear();
        MISSING_SOUND_WARNED.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        stopAll();
        tickCount = 0;
        clearSoundResourceCache();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getActiveGroupCount() {
        return ACTIVE.size();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasSoundResource(Minecraft minecraft, ResourceLocation soundLocation) {
        boolean exists = RESOURCE_EXISTS_CACHE.computeIfAbsent(soundLocation,
                id -> ResourceSoundInstance.getPathLocation(id) != null);
        if (!exists && MISSING_SOUND_WARNED.add(soundLocation)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-sound] Missing CGC sound resource, skipped. sound={}", soundLocation);
        }
        return exists;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void limitGroupSize(ArrayDeque<DynamicSoundInstance> sounds) {
        while (sounds.size() >= MAX_ACTIVE_PER_GROUP) {
            DynamicSoundInstance oldest = sounds.pollFirst();
            if (oldest == null) {
                return;
            }
            oldest.setStop();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void cleanupInactive(Minecraft minecraft, ArrayDeque<DynamicSoundInstance> sounds) {
        Iterator<DynamicSoundInstance> iterator = sounds.iterator();
        while (iterator.hasNext()) {
            DynamicSoundInstance sound = iterator.next();
            if (!minecraft.getSoundManager().isActive(sound) || sound.isStopped()) {
                iterator.remove();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String normalizeGroup(String group) {
        return group == null || group.isBlank() ? DEFAULT_GROUP : group;
    }
}
